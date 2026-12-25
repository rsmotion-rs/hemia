package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantRepository
import com.example.data.HealthRepository
import com.example.local.LocalEncryptedRepository
import com.example.model.AssistantType
import com.example.model.BottomTab
import com.example.model.ChatMessage
import com.example.model.ChatStreamState
import com.example.model.FontScaleOption
import com.example.model.HemiaScreen
import com.example.model.HemiaUiState
import com.example.model.MealInstruction
import com.example.model.MedicineItem
import com.example.model.MessageRole
import com.example.model.SyncState
import com.example.model.ThemeMode
import com.example.notifications.MedicineReminderScheduler
import com.example.voice.HemiaVoiceManager
import com.example.voice.VoiceUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "HemiaViewModel"

class HemiaViewModel(
    private val appContext: Context,
    private val healthRepo: HealthRepository?,
    private val localRepo: LocalEncryptedRepository,
    private val voiceManager: HemiaVoiceManager,
    private val aiRepo: AiAssistantRepository = AiAssistantRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HemiaUiState())
    val uiState: StateFlow<HemiaUiState> = _uiState.asStateFlow()

    val voiceState: StateFlow<VoiceUiState> = voiceManager.state

    val isGuestMode: Boolean = healthRepo == null

    val todayKey: String = healthRepo?.todayDateKey()
        ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    init {
        observeLocalCache()
        if (healthRepo != null) {
            observeCloudProfile()
            observeCloudMedicines()
            observeCloudTodayLogs()
            observeCloudChats()
        } else {
            _uiState.update { it.copy(syncState = SyncState.Ready) }
        }
    }

    private fun unwrapFirestoreMessage(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return firestoreError?.localizedMessage ?: error.localizedMessage ?: fallback
    }

    private fun isPureCancellation(error: Throwable): Boolean {
        val hasFirestoreCause = generateSequence(error) { it.cause }
            .any { it is FirebaseFirestoreException }
        return !hasFirestoreCause && error is CancellationException
    }

    // --- Offline-First Encrypted Room Observers ---

    private fun observeLocalCache() {
        viewModelScope.launch {
            delay(3_000L)
            _uiState.update { state ->
                if (!state.profileLoaded) state.copy(profileLoaded = true) else state
            }
        }
        viewModelScope.launch {
            localRepo.observeProfile()
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Local profile read unavailable: ${error.message}")
                    _uiState.update { it.copy(profileLoaded = true) }
                }
                .collect { pair ->
                    if (pair != null) {
                        val (cachedProfile, autoSpeak) = pair
                        _uiState.update { state ->
                            state.copy(
                                profile = cachedProfile,
                                profileLoaded = true,
                                autoSpeakReplies = autoSpeak,
                                syncState = SyncState.Ready,
                            )
                        }
                    } else if (healthRepo == null) {
                        // In guest mode there is no cloud profile to wait for; show onboarding immediately.
                        _uiState.update { it.copy(profileLoaded = true, syncState = SyncState.Ready) }
                    }
                }
        }
        viewModelScope.launch {
            localRepo.observeMedicines()
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Local medicines read unavailable: ${error.message}")
                }
                .collect { cachedMeds ->
                    _uiState.update { it.copy(medicines = cachedMeds) }
                    withContext(Dispatchers.IO) {
                        MedicineReminderScheduler.syncAllReminders(appContext, cachedMeds)
                    }
                }
        }
        viewModelScope.launch {
            localRepo.observePendingMedicineCount().collect { count ->
                _uiState.update { it.copy(offlinePendingCount = count) }
            }
        }
        viewModelScope.launch {
            localRepo.observeTakenIdsForDate(todayKey).collect { ids ->
                _uiState.update { it.copy(takenMedicineIdsToday = ids) }
            }
        }
        viewModelScope.launch {
            localRepo.observeChatMessages().collect { messages ->
                _uiState.update { it.copy(allChatMessages = messages) }
            }
        }
    }

    // --- Cloud Firestore Sync Listeners (mirror into encrypted Room) ---

    private fun observeCloudProfile() {
        val repo = healthRepo ?: return
        viewModelScope.launch {
            repo.observeUserProfile()
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Cloud profile sync unavailable: ${error.message}")
                    _uiState.update {
                        it.copy(
                            profileLoaded = true,
                            syncState = SyncState.Error(
                                unwrapFirestoreMessage(error, "Showing encrypted offline data.")
                            ),
                        )
                    }
                }
                .collect { profile ->
                    if (profile != null) {
                        localRepo.cacheProfile(profile)
                    }
                    _uiState.update {
                        it.copy(
                            profile = profile ?: it.profile,
                            profileLoaded = true,
                            syncState = SyncState.Ready,
                        )
                    }
                }
        }
    }

    private fun observeCloudMedicines() {
        val repo = healthRepo ?: return
        viewModelScope.launch {
            repo.observeMedicines()
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Cloud medicines sync unavailable: ${error.message}")
                }
                .collect { medicines ->
                    localRepo.syncMedicinesFromCloud(medicines)
                }
        }
    }

    private fun observeCloudTodayLogs() {
        val repo = healthRepo ?: return
        viewModelScope.launch {
            repo.observeDoseLogsForDate(todayKey)
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Cloud dose logs sync unavailable: ${error.message}")
                }
                .collect { logs ->
                    localRepo.syncDoseLogsFromCloud(todayKey, logs.map { it.medicineId }.toSet())
                }
        }
    }

    private fun observeCloudChats() {
        val repo = healthRepo ?: return
        viewModelScope.launch {
            repo.observeAllChatMessages()
                .catch { error ->
                    if (isPureCancellation(error)) throw error
                    Log.w(TAG, "Cloud chat sync unavailable: ${error.message}")
                }
                .collect { messages ->
                    localRepo.syncChatMessagesFromCloud(messages)
                }
        }
    }

    // --- Navigation ---

    fun selectTab(tab: BottomTab) {
        voiceManager.stopSpeaking()
        voiceManager.cancelListening()
        if (tab == BottomTab.Assistants) {
            _uiState.update { it.copy(currentScreen = HemiaScreen.AssistantChat(AssistantType.UNIFIED)) }
        } else {
            _uiState.update { it.copy(currentScreen = HemiaScreen.Tab(tab)) }
        }
    }

    fun openAssistant(type: AssistantType = AssistantType.UNIFIED) {
        voiceManager.stopSpeaking()
        voiceManager.cancelListening()
        _uiState.update { it.copy(currentScreen = HemiaScreen.AssistantChat(AssistantType.UNIFIED)) }
    }

    fun navigateBackToAssistantsOrHome() {
        voiceManager.stopSpeaking()
        voiceManager.cancelListening()
        val current = _uiState.value.currentScreen
        if (current is HemiaScreen.AssistantChat || (current is HemiaScreen.Tab && current.tab != BottomTab.Home)) {
            _uiState.update { it.copy(currentScreen = HemiaScreen.Tab(BottomTab.Home)) }
        }
    }

    // --- Onboarding & Preferences ---

    fun completeOnboarding(displayName: String) {
        val cleanName = displayName.trim().take(60).ifBlank { "Friend" }
        viewModelScope.launch {
            val localSaved = runCatching {
                localRepo.saveLocalProfile(
                    displayName = cleanName,
                    onboardingCompleted = true,
                    themeMode = ThemeMode.SYSTEM,
                    fontScale = FontScaleOption.NORMAL,
                    reducedMotion = false,
                )
            }
            if (localSaved.isFailure) {
                Log.e(TAG, "Local encrypted profile save failed", localSaved.exceptionOrNull())
                _uiState.update {
                    it.copy(
                        errorMessage = "Could not save securely on device. Please try again.",
                    )
                }
                return@launch
            }
            val repo = healthRepo
            if (repo != null) {
                repo.saveInitialProfile(displayName = cleanName)
                    .onFailure { e ->
                        Log.w(TAG, "Onboarding saved locally; cloud sync pending: ${e.message}")
                        _uiState.update {
                            it.copy(statusMessage = "Saved securely offline. Will sync when online.")
                        }
                    }
            }
        }
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim().take(60)
        if (clean.isEmpty()) return
        val current = _uiState.value.profile
        viewModelScope.launch {
            localRepo.saveLocalProfile(
                displayName = clean,
                onboardingCompleted = true,
                themeMode = current?.resolvedThemeMode ?: ThemeMode.SYSTEM,
                fontScale = current?.resolvedFontScale ?: FontScaleOption.NORMAL,
                reducedMotion = current?.reducedMotion ?: false,
            )
            val repo = healthRepo
            if (repo == null) {
                _uiState.update { it.copy(statusMessage = "Name updated") }
            } else {
                repo.updateProfilePreferences(displayName = clean)
                    .onSuccess {
                        _uiState.update { it.copy(statusMessage = "Name updated") }
                    }
                    .onFailure {
                        _uiState.update { it.copy(statusMessage = "Updated locally (offline)") }
                    }
            }
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        val current = _uiState.value.profile
        viewModelScope.launch {
            localRepo.saveLocalProfile(
                displayName = current?.displayName ?: "Friend",
                onboardingCompleted = true,
                themeMode = mode,
                fontScale = current?.resolvedFontScale ?: FontScaleOption.NORMAL,
                reducedMotion = current?.reducedMotion ?: false,
            )
            healthRepo?.updateProfilePreferences(themeMode = mode)
        }
    }

    fun updateFontScale(scale: FontScaleOption) {
        val current = _uiState.value.profile
        viewModelScope.launch {
            localRepo.saveLocalProfile(
                displayName = current?.displayName ?: "Friend",
                onboardingCompleted = true,
                themeMode = current?.resolvedThemeMode ?: ThemeMode.SYSTEM,
                fontScale = scale,
                reducedMotion = current?.reducedMotion ?: false,
            )
            healthRepo?.updateProfilePreferences(fontScale = scale)
        }
    }

    fun updateReducedMotion(enabled: Boolean) {
        val current = _uiState.value.profile
        viewModelScope.launch {
            localRepo.saveLocalProfile(
                displayName = current?.displayName ?: "Friend",
                onboardingCompleted = true,
                themeMode = current?.resolvedThemeMode ?: ThemeMode.SYSTEM,
                fontScale = current?.resolvedFontScale ?: FontScaleOption.NORMAL,
                reducedMotion = enabled,
            )
            healthRepo?.updateProfilePreferences(reducedMotion = enabled)
        }
    }

    fun setAutoSpeakReplies(enabled: Boolean) {
        if (!enabled) voiceManager.stopSpeaking()
        viewModelScope.launch {
            localRepo.setAutoSpeakReplies(enabled)
        }
    }

    // --- Medicines (Local Encrypted Room + Cloud Sync) ---

    fun openAddMedicineSheet() {
        _uiState.update { it.copy(editingMedicine = null, isMedicineSheetVisible = true) }
    }

    fun openEditMedicineSheet(medicine: MedicineItem) {
        _uiState.update { it.copy(editingMedicine = medicine, isMedicineSheetVisible = true) }
    }

    fun dismissMedicineSheet() {
        _uiState.update { it.copy(isMedicineSheetVisible = false, editingMedicine = null) }
    }

    fun saveMedicine(
        existingId: String?,
        name: String,
        dosage: String,
        hour: Int,
        minute: Int,
        mealInstruction: MealInstruction,
        reminderEnabled: Boolean,
        notes: String,
    ) {
        if (name.isBlank() || dosage.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in both medicine name and dosage.") }
            return
        }
        viewModelScope.launch {
            val repo = healthRepo
            val tempId = existingId?.takeIf { it.isNotBlank() } ?: "local_${UUID.randomUUID()}"
            // 1. Write immediately to encrypted Room cache (works offline & without sign-in!)
            val localSaved = runCatching {
                localRepo.upsertLocalMedicine(
                    id = tempId,
                    name = name,
                    dosage = dosage,
                    hour = hour,
                    minute = minute,
                    mealInstruction = mealInstruction,
                    reminderEnabled = reminderEnabled,
                    notes = notes,
                    pendingSync = repo != null,
                )
            }
            if (localSaved.isFailure) {
                Log.e(TAG, "Local encrypted medicine save failed", localSaved.exceptionOrNull())
                _uiState.update { it.copy(errorMessage = "Could not save securely on device. Please try again.") }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isMedicineSheetVisible = false,
                    editingMedicine = null,
                    statusMessage = if (existingId.isNullOrBlank()) "Medicine saved" else "Medicine updated",
                )
            }

            // 2. Sync to Cloud Firestore only when signed in
            if (repo != null) {
                if (existingId.isNullOrBlank() || existingId.startsWith("local_")) {
                    repo.addMedicine(
                        name = name,
                        dosage = dosage,
                        hour = hour,
                        minute = minute,
                        mealInstruction = mealInstruction,
                        reminderEnabled = reminderEnabled,
                        notes = notes,
                    ).onSuccess { cloudId ->
                        localRepo.deleteLocalMedicine(tempId)
                        localRepo.upsertLocalMedicine(
                            id = cloudId,
                            name = name,
                            dosage = dosage,
                            hour = hour,
                            minute = minute,
                            mealInstruction = mealInstruction,
                            reminderEnabled = reminderEnabled,
                            notes = notes,
                            pendingSync = false,
                        )
                    }.onFailure { e ->
                        Log.w(TAG, "Medicine saved locally (encrypted); cloud sync pending: ${e.message}")
                        _uiState.update {
                            it.copy(statusMessage = "Saved securely on device (offline)")
                        }
                    }
                } else {
                    repo.updateMedicine(
                        medicineId = existingId,
                        name = name,
                        dosage = dosage,
                        hour = hour,
                        minute = minute,
                        mealInstruction = mealInstruction,
                        reminderEnabled = reminderEnabled,
                        notes = notes,
                    ).onSuccess {
                        localRepo.upsertLocalMedicine(
                            id = existingId,
                            name = name,
                            dosage = dosage,
                            hour = hour,
                            minute = minute,
                            mealInstruction = mealInstruction,
                            reminderEnabled = reminderEnabled,
                            notes = notes,
                            pendingSync = false,
                        )
                    }.onFailure { e ->
                        Log.w(TAG, "Medicine update cached locally; cloud sync pending: ${e.message}")
                    }
                }
            }
        }
    }

    fun deleteMedicine(medicineId: String) {
        viewModelScope.launch {
            MedicineReminderScheduler.cancelReminder(appContext, medicineId)
            localRepo.deleteLocalMedicine(medicineId)
            _uiState.update {
                it.copy(
                    isMedicineSheetVisible = false,
                    editingMedicine = null,
                    statusMessage = "Medicine removed",
                )
            }
            val repo = healthRepo
            if (repo != null && !medicineId.startsWith("local_")) {
                repo.deleteMedicine(medicineId)
                    .onFailure { e ->
                        Log.w(TAG, "Delete applied locally; cloud delete failed: ${e.message}")
                    }
            }
        }
    }

    fun toggleDoseTaken(medicineId: String) {
        val wasTaken = medicineId in _uiState.value.takenMedicineIdsToday
        val nextTaken = !wasTaken
        val repo = healthRepo
        viewModelScope.launch {
            // Instant encrypted offline persistence
            localRepo.setLocalDoseTaken(medicineId, todayKey, nextTaken, pendingSync = repo != null)
            repo?.setDoseTaken(medicineId, todayKey, nextTaken)
                ?.onSuccess {
                    localRepo.setLocalDoseTaken(medicineId, todayKey, nextTaken, pendingSync = false)
                }
                ?.onFailure { e ->
                    Log.w(TAG, "Dose status saved locally; cloud sync pending: ${e.message}")
                }
        }
    }

    // --- Voice Controls (SpeechRecognizer + TextToSpeech) ---

    fun startVoiceQuestion(type: AssistantType) {
        voiceManager.startListening { spokenPrompt ->
            sendAiMessage(type = type, rawPrompt = spokenPrompt, initiatedByVoice = true)
        }
    }

    fun stopVoiceAndSend() {
        voiceManager.stopAndSubmitListening()
    }

    fun cancelVoiceListening() {
        voiceManager.cancelListening()
    }

    fun toggleSpeakMessage(messageId: String, text: String) {
        voiceManager.toggleSpeak(messageId, text)
    }

    fun stopSpeaking() {
        voiceManager.stopSpeaking()
    }

    fun dismissVoiceError() {
        voiceManager.clearError()
    }

    // --- AI Assistants (with Voice Read-Aloud & Encrypted Room Persistence) ---

    fun sendAiMessage(
        type: AssistantType = AssistantType.UNIFIED,
        rawPrompt: String,
        initiatedByVoice: Boolean = false,
    ) {
        val unifiedType = AssistantType.UNIFIED
        val prompt = rawPrompt.trim().take(2000)
        if (prompt.isEmpty()) return
        val currentStream = _uiState.value.chatStreamStates[unifiedType]
        if (currentStream is ChatStreamState.Thinking || currentStream is ChatStreamState.Streaming) {
            return
        }

        voiceManager.stopSpeaking()

        // Use full conversation history across legacy assistant keys so nothing is lost.
        val priorHistory: List<ChatMessage> = _uiState.value.allChatMessages

        setChatStreamState(unifiedType, ChatStreamState.Thinking)

        viewModelScope.launch {
            val repo = healthRepo
            val localUserMsgId = "local_u_${UUID.randomUUID()}"
            runCatching {
                localRepo.upsertLocalChatMessage(localUserMsgId, unifiedType, MessageRole.USER, prompt, pendingSync = repo != null)
            }
            repo?.addChatMessage(unifiedType, MessageRole.USER, prompt)
                ?.onSuccess { cloudId ->
                    localRepo.replaceLocalChatMessage(localUserMsgId, cloudId, unifiedType, MessageRole.USER, prompt)
                }
                ?.onFailure { e ->
                    Log.w(TAG, "User message cached locally: ${e.message}")
                }

            try {
                val reply = aiRepo.streamReply(
                    assistantType = unifiedType,
                    historyMessages = priorHistory,
                    userPrompt = prompt,
                    onPartialText = { partial ->
                        setChatStreamState(unifiedType, ChatStreamState.Streaming(partial))
                    }
                )
                if (reply.isNotBlank()) {
                    val localModelMsgId = "local_m_${UUID.randomUUID()}"
                    runCatching {
                        localRepo.upsertLocalChatMessage(localModelMsgId, unifiedType, MessageRole.MODEL, reply, pendingSync = repo != null)
                    }

                    var speakId = localModelMsgId
                    repo?.addChatMessage(unifiedType, MessageRole.MODEL, reply)
                        ?.onSuccess { cloudId ->
                            speakId = cloudId
                            localRepo.replaceLocalChatMessage(localModelMsgId, cloudId, unifiedType, MessageRole.MODEL, reply)
                        }
                        ?.onFailure { e ->
                            Log.w(TAG, "AI reply cached locally: ${e.message}")
                        }

                    setChatStreamState(unifiedType, ChatStreamState.Idle)

                    if (initiatedByVoice || _uiState.value.autoSpeakReplies) {
                        voiceManager.speak(speakId, reply)
                    }
                } else {
                    setChatStreamState(unifiedType, ChatStreamState.Error("HEMIA returned an empty response. Please try again."))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                setChatStreamState(unifiedType, ChatStreamState.Error("Response timed out. Please try asking again."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI request failed", e)
                setChatStreamState(
                    unifiedType,
                    ChatStreamState.Error(e.localizedMessage ?: "Unable to reach the assistant right now. Your chat history remains available offline.")
                )
            }
        }
    }

    fun clearChat(type: AssistantType = AssistantType.UNIFIED) {
        val unifiedType = AssistantType.UNIFIED
        voiceManager.stopSpeaking()
        viewModelScope.launch {
            localRepo.deleteAllLocalChatMessages()
            setChatStreamState(unifiedType, ChatStreamState.Idle)
            val repo = healthRepo
            if (repo == null) {
                _uiState.update { it.copy(statusMessage = "Chat cleared") }
            } else {
                repo.clearAllChatMessages()
                    .onSuccess {
                        _uiState.update { it.copy(statusMessage = "Chat cleared") }
                    }
                    .onFailure {
                        _uiState.update { it.copy(statusMessage = "Cleared locally on device") }
                    }
            }
        }
    }

    fun dismissChatError(type: AssistantType) {
        setChatStreamState(type, ChatStreamState.Idle)
    }

    private fun setChatStreamState(type: AssistantType, state: ChatStreamState) {
        _uiState.update { current ->
            current.copy(
                chatStreamStates = current.chatStreamStates.toMutableMap().apply {
                    put(type, state)
                }
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showNotice(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onSignOutCleanup() {
        voiceManager.stopSpeaking()
        voiceManager.cancelListening()
        MedicineReminderScheduler.cancelAllCachedReminders(appContext)
        viewModelScope.launch {
            localRepo.clearAllForUser()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
