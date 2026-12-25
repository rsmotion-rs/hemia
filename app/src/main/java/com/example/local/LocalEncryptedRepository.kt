package com.example.local

import android.content.Context
import com.example.model.AssistantType
import com.example.model.ChatMessage
import com.example.model.FontScaleOption
import com.example.model.MealInstruction
import com.example.model.MedicineItem
import com.example.model.MessageRole
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Date

/**
 * Encrypted local repository wrapping Room DAOs with Android Keystore AES-256-GCM encryption.
 * Sensitive user health text (names, dosages, notes, chat messages) is encrypted on write
 * and decrypted off the main thread on read.
 */
class LocalEncryptedRepository(
    private val db: HemiaLocalDatabase,
    private val userId: String,
) {
    constructor(context: Context, userId: String) : this(
        HemiaLocalDatabase.getInstance(context),
        userId,
    )

    private val profileDao = db.profileDao()
    private val medicineDao = db.medicineDao()
    private val doseLogDao = db.doseLogDao()
    private val chatDao = db.chatMessageDao()

    // --- Profile ---

    fun observeProfile(): Flow<Pair<UserProfile, Boolean>?> =
        profileDao.observeProfile(userId)
            .map { entity ->
                entity?.let {
                    val decryptedName = CryptoVault.decrypt(it.encryptedDisplayName)
                    UserProfile(
                        id = it.userId,
                        userId = it.userId,
                        displayName = decryptedName,
                        onboardingCompleted = it.onboardingCompleted,
                        themeMode = it.themeMode,
                        fontScale = it.fontScale,
                        reducedMotion = it.reducedMotion,
                        updatedAt = Timestamp(Date(it.updatedAtMs)),
                    ) to it.autoSpeakReplies
                }
            }
            .flowOn(Dispatchers.IO)

    suspend fun cacheProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val existingAutoSpeak = profileDao.getProfile(userId)?.autoSpeakReplies ?: true
        profileDao.upsert(
            LocalProfileEntity(
                userId = userId,
                encryptedDisplayName = CryptoVault.encrypt(profile.displayName),
                onboardingCompleted = profile.onboardingCompleted,
                themeMode = profile.themeMode,
                fontScale = profile.fontScale,
                reducedMotion = profile.reducedMotion,
                autoSpeakReplies = existingAutoSpeak,
                updatedAtMs = profile.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveLocalProfile(
        displayName: String,
        onboardingCompleted: Boolean,
        themeMode: ThemeMode,
        fontScale: FontScaleOption,
        reducedMotion: Boolean,
    ) = withContext(Dispatchers.IO) {
        val existingAutoSpeak = profileDao.getProfile(userId)?.autoSpeakReplies ?: true
        profileDao.upsert(
            LocalProfileEntity(
                userId = userId,
                encryptedDisplayName = CryptoVault.encrypt(displayName.trim().take(60)),
                onboardingCompleted = onboardingCompleted,
                themeMode = themeMode.name,
                fontScale = fontScale.name,
                reducedMotion = reducedMotion,
                autoSpeakReplies = existingAutoSpeak,
                updatedAtMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun setAutoSpeakReplies(enabled: Boolean) = withContext(Dispatchers.IO) {
        val existing = profileDao.getProfile(userId)
        if (existing != null) {
            profileDao.updateAutoSpeak(userId, enabled, System.currentTimeMillis())
        } else {
            profileDao.upsert(
                LocalProfileEntity(
                    userId = userId,
                    encryptedDisplayName = CryptoVault.encrypt("Friend"),
                    onboardingCompleted = false,
                    themeMode = ThemeMode.SYSTEM.name,
                    fontScale = FontScaleOption.NORMAL.name,
                    reducedMotion = false,
                    autoSpeakReplies = enabled,
                    updatedAtMs = System.currentTimeMillis(),
                )
            )
        }
    }

    // --- Medicines ---

    fun observeMedicines(): Flow<List<MedicineItem>> =
        medicineDao.observeMedicines(userId)
            .map { entities ->
                entities.map { entity ->
                    MedicineItem(
                        id = entity.id,
                        userId = entity.userId,
                        name = CryptoVault.decrypt(entity.encryptedName),
                        dosage = CryptoVault.decrypt(entity.encryptedDosage),
                        hour = entity.hour,
                        minute = entity.minute,
                        mealInstruction = entity.mealInstruction,
                        reminderEnabled = entity.reminderEnabled,
                        notes = CryptoVault.decrypt(entity.encryptedNotes),
                        createdAt = Timestamp(Date(entity.createdAtMs)),
                        updatedAt = Timestamp(Date(entity.updatedAtMs)),
                    )
                }.filter { it.name.isNotBlank() }
            }
            .flowOn(Dispatchers.IO)

    fun observePendingMedicineCount(): Flow<Int> =
        medicineDao.observePendingCount(userId).flowOn(Dispatchers.IO)

    suspend fun syncMedicinesFromCloud(items: List<MedicineItem>) = withContext(Dispatchers.IO) {
        val valid = items.filter { it.id.isNotBlank() }
        if (valid.isEmpty()) {
            medicineDao.clearSyncedForUser(userId)
        } else {
            medicineDao.pruneSyncedNotIn(userId, valid.map { it.id })
            medicineDao.upsertAll(
                valid.map { med ->
                    val now = System.currentTimeMillis()
                    LocalMedicineEntity(
                        id = med.id,
                        userId = userId,
                        encryptedName = CryptoVault.encrypt(med.name),
                        encryptedDosage = CryptoVault.encrypt(med.dosage),
                        hour = med.hour.coerceIn(0, 23),
                        minute = med.minute.coerceIn(0, 59),
                        mealInstruction = med.mealInstruction,
                        reminderEnabled = med.reminderEnabled,
                        encryptedNotes = CryptoVault.encrypt(med.notes),
                        createdAtMs = med.createdAt?.toDate()?.time ?: now,
                        updatedAtMs = med.updatedAt?.toDate()?.time ?: now,
                        pendingSync = false,
                    )
                }
            )
        }
    }

    suspend fun upsertLocalMedicine(
        id: String,
        name: String,
        dosage: String,
        hour: Int,
        minute: Int,
        mealInstruction: MealInstruction,
        reminderEnabled: Boolean,
        notes: String,
        pendingSync: Boolean,
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        medicineDao.upsert(
            LocalMedicineEntity(
                id = id,
                userId = userId,
                encryptedName = CryptoVault.encrypt(name.trim().take(80)),
                encryptedDosage = CryptoVault.encrypt(dosage.trim().take(40)),
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                mealInstruction = mealInstruction.name,
                reminderEnabled = reminderEnabled,
                encryptedNotes = CryptoVault.encrypt(notes.trim().take(300)),
                createdAtMs = now,
                updatedAtMs = now,
                pendingSync = pendingSync,
            )
        )
    }

    suspend fun deleteLocalMedicine(id: String) = withContext(Dispatchers.IO) {
        medicineDao.deleteById(userId, id)
    }

    // --- Dose Logs ---

    fun observeTakenIdsForDate(dateKey: String): Flow<Set<String>> =
        doseLogDao.observeLogsForDate(userId, dateKey)
            .map { logs -> logs.map { it.medicineId }.toSet() }
            .flowOn(Dispatchers.IO)

    suspend fun syncDoseLogsFromCloud(dateKey: String, medicineIds: Set<String>) =
        withContext(Dispatchers.IO) {
            val entities = medicineIds.map { medId ->
                LocalDoseLogEntity(
                    logId = "${dateKey}_${medId}",
                    userId = userId,
                    medicineId = medId,
                    dateKey = dateKey,
                    takenAtMs = System.currentTimeMillis(),
                    pendingSync = false,
                )
            }
            if (entities.isEmpty()) {
                doseLogDao.clearSyncedForDate(userId, dateKey)
            } else {
                doseLogDao.pruneSyncedForDate(userId, dateKey, entities.map { it.logId })
                doseLogDao.upsertAll(entities)
            }
        }

    suspend fun setLocalDoseTaken(
        medicineId: String,
        dateKey: String,
        taken: Boolean,
        pendingSync: Boolean,
    ) = withContext(Dispatchers.IO) {
        val logId = "${dateKey}_${medicineId}"
        if (taken) {
            doseLogDao.upsert(
                LocalDoseLogEntity(
                    logId = logId,
                    userId = userId,
                    medicineId = medicineId,
                    dateKey = dateKey,
                    takenAtMs = System.currentTimeMillis(),
                    pendingSync = pendingSync,
                )
            )
        } else {
            doseLogDao.deleteById(userId, logId)
        }
    }

    // --- Chat History ---

    fun observeChatMessages(): Flow<List<ChatMessage>> =
        chatDao.observeAllMessages(userId)
            .map { list ->
                list.map { entity ->
                    ChatMessage(
                        id = entity.id,
                        userId = entity.userId,
                        assistantType = entity.assistantType,
                        role = entity.role,
                        text = CryptoVault.decrypt(entity.encryptedText),
                        createdAt = Timestamp(Date(entity.createdAtMs)),
                    )
                }.filter { it.text.isNotBlank() }
            }
            .flowOn(Dispatchers.IO)

    suspend fun syncChatMessagesFromCloud(messages: List<ChatMessage>) =
        withContext(Dispatchers.IO) {
            val valid = messages.filter { it.id.isNotBlank() }
            if (valid.isEmpty()) {
                chatDao.clearSyncedForUser(userId)
            } else {
                chatDao.pruneSyncedNotIn(userId, valid.map { it.id })
                chatDao.upsertAll(
                    valid.map { msg ->
                        LocalChatMessageEntity(
                            id = msg.id,
                            userId = userId,
                            assistantType = msg.assistantType,
                            role = msg.role,
                            encryptedText = CryptoVault.encrypt(msg.text),
                            createdAtMs = msg.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                            pendingSync = false,
                        )
                    }
                )
            }
        }

    suspend fun upsertLocalChatMessage(
        id: String,
        assistantType: AssistantType,
        role: MessageRole,
        text: String,
        pendingSync: Boolean,
    ) = withContext(Dispatchers.IO) {
        chatDao.upsert(
            LocalChatMessageEntity(
                id = id,
                userId = userId,
                assistantType = assistantType.name,
                role = role.name,
                encryptedText = CryptoVault.encrypt(text.trim().take(6000)),
                createdAtMs = System.currentTimeMillis(),
                pendingSync = pendingSync,
            )
        )
    }

    suspend fun replaceLocalChatMessage(
        oldLocalId: String,
        newCloudId: String,
        assistantType: AssistantType,
        role: MessageRole,
        text: String,
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val encrypted = CryptoVault.encrypt(text.trim().take(6000))
        chatDao.upsert(
            LocalChatMessageEntity(
                id = newCloudId,
                userId = userId,
                assistantType = assistantType.name,
                role = role.name,
                encryptedText = encrypted,
                createdAtMs = now,
                pendingSync = false,
            )
        )
        if (oldLocalId != newCloudId) {
            chatDao.deleteById(userId, oldLocalId)
        }
    }

    suspend fun deleteLocalChatForAssistant(assistantType: AssistantType) =
        withContext(Dispatchers.IO) {
            chatDao.deleteForAssistant(userId, assistantType.name)
        }

    suspend fun deleteAllLocalChatMessages() =
        withContext(Dispatchers.IO) {
            chatDao.deleteAllForUser(userId)
        }

    suspend fun clearAllForUser() = withContext(Dispatchers.IO) {
        medicineDao.deleteAllForUser(userId)
        doseLogDao.deleteAllForUser(userId)
        chatDao.deleteAllForUser(userId)
        profileDao.deleteForUser(userId)
    }
}
