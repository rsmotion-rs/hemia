package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.content.Context
import com.example.data.HealthRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutUser
import com.example.local.LocalEncryptedRepository
import com.example.model.BottomTab
import com.example.model.ChatStreamState
import com.example.model.FontScaleOption
import com.example.model.HemiaScreen
import com.example.model.ThemeMode
import com.example.notifications.MedicineReminderScheduler
import com.example.ui.components.FluidAuraBackground
import com.example.ui.components.SlidingGlassBottomBar
import com.example.model.AssistantType
import com.example.ui.screens.AssistantChatScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MedicineEditorBottomSheet
import com.example.ui.screens.MedicineScheduleScreen
import com.example.ui.screens.NameOnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.HemiaTheme
import com.example.ui.theme.LocalReducedMotion
import com.example.viewmodel.HemiaViewModel
import com.example.voice.HemiaVoiceManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        MedicineReminderScheduler.ensureNotificationChannel(this)
        enableEdgeToEdge()

        setContent {
            HemiaRootApp()
        }
    }
}

private const val SESSION_PREFS = "hemia_session_prefs"
private const val KEY_GUEST_MODE = "guest_mode_enabled"
private const val LOCAL_GUEST_USER_ID = "local_guest"

@Composable
private fun HemiaRootApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val sessionPrefs = remember(appContext) {
        appContext.getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE)
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    // Default to guest mode available right away if user tapped "Continue without Sign In" before.
    var isGuestMode by remember {
        mutableStateOf(sessionPrefs.getBoolean(KEY_GUEST_MODE, true))
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        HemiaTheme(
            themeMode = ThemeMode.SYSTEM,
            fontScale = FontScaleOption.NORMAL,
            reducedMotion = false,
        ) {
            AuthWelcomeScreen(
                onAuthSuccess = {
                    sessionPrefs.edit().putBoolean(KEY_GUEST_MODE, false).apply()
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onContinueAsGuest = {
                    sessionPrefs.edit().putBoolean(KEY_GUEST_MODE, true).apply()
                    isGuestMode = true
                },
            )
        }
    } else {
        val activeUserId = user?.uid ?: LOCAL_GUEST_USER_ID
        val guestActive = user == null
        key(activeUserId) {
            val credentialManager = remember(context) { CredentialManager.create(context) }
            val scope = rememberCoroutineScope()

            val viewModel: HemiaViewModel = viewModel(
                key = activeUserId,
                factory = viewModelFactory {
                    initializer {
                        HemiaViewModel(
                            appContext = appContext,
                            healthRepo = if (guestActive) null else HealthRepository(appContext),
                            localRepo = LocalEncryptedRepository(appContext, activeUserId),
                            voiceManager = HemiaVoiceManager(appContext),
                        )
                    }
                }
            )

            AuthenticatedHemiaShell(
                viewModel = viewModel,
                googleDisplayName = user?.displayName.orEmpty(),
                userEmail = user?.email,
                isGuestMode = guestActive,
                onSignInWithGoogle = {
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            sessionPrefs.edit().putBoolean(KEY_GUEST_MODE, false).apply()
                            isGuestMode = false
                            currentUser = Firebase.auth.currentUser
                        },
                        onAuthError = { msg ->
                            viewModel.showNotice(msg)
                        },
                    )
                },
                onSignOut = {
                    viewModel.onSignOutCleanup()
                    sessionPrefs.edit().putBoolean(KEY_GUEST_MODE, false).apply()
                    isGuestMode = false
                    signOutUser(credentialManager, scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedHemiaShell(
    viewModel: HemiaViewModel,
    googleDisplayName: String,
    userEmail: String?,
    isGuestMode: Boolean,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val profile = state.profile
    val themeMode = profile?.resolvedThemeMode ?: ThemeMode.SYSTEM
    val fontScale = profile?.resolvedFontScale ?: FontScaleOption.NORMAL
    val reducedMotion = profile?.reducedMotion ?: false

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(state.errorMessage) {
        val msg = state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearErrorMessage()
        }
    }

    HemiaTheme(
        themeMode = themeMode,
        fontScale = fontScale,
        reducedMotion = reducedMotion,
    ) {
        val effectiveName = profile?.displayName?.ifBlank { googleDisplayName } ?: googleDisplayName

        when {
            !state.profileLoaded -> {
                FluidAuraBackground {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                        )
                    }
                }
            }

            profile == null || !profile.onboardingCompleted -> {
                NameOnboardingScreen(
                    suggestedName = googleDisplayName,
                    onContinue = { chosenName ->
                        viewModel.completeOnboarding(chosenName)
                    }
                )
            }

            else -> {
                val activeScreen = state.currentScreen
                val motionOff = LocalReducedMotion.current

                // Handle Android back button cleanly for sub-screens and non-Home tabs
                if (activeScreen is HemiaScreen.AssistantChat ||
                    (activeScreen is HemiaScreen.Tab && activeScreen.tab != BottomTab.Home)
                ) {
                    BackHandler {
                        viewModel.navigateBackToAssistantsOrHome()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = activeScreen,
                        transitionSpec = {
                            if (motionOff) {
                                fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                            } else if (targetState is HemiaScreen.AssistantChat) {
                                (fadeIn(tween(240)) + slideInHorizontally { it / 8 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally { -it / 10 })
                            } else if (initialState is HemiaScreen.AssistantChat) {
                                (fadeIn(tween(240)) + slideInHorizontally { -it / 10 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally { it / 8 })
                            } else {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                                    fadeOut(tween(160))
                            }
                        },
                        label = "hemia_screen_transition",
                    ) { screen ->
                        when (screen) {
                            is HemiaScreen.AssistantChat -> {
                                val unifiedType = AssistantType.UNIFIED
                                val streamState = state.chatStreamStates[unifiedType] ?: ChatStreamState.Idle
                                AssistantChatScreen(
                                    type = unifiedType,
                                    messages = state.allChatMessages,
                                    streamState = streamState,
                                    voiceState = voiceState,
                                    autoSpeakReplies = state.autoSpeakReplies,
                                    onToggleAutoSpeak = viewModel::setAutoSpeakReplies,
                                    onStartVoice = { viewModel.startVoiceQuestion(unifiedType) },
                                    onStopVoiceAndSend = viewModel::stopVoiceAndSend,
                                    onCancelVoice = viewModel::cancelVoiceListening,
                                    onToggleSpeakMessage = viewModel::toggleSpeakMessage,
                                    onDismissVoiceError = viewModel::dismissVoiceError,
                                    onSendMessage = { prompt -> viewModel.sendAiMessage(unifiedType, prompt) },
                                    onClearChat = { viewModel.clearChat(unifiedType) },
                                    onDismissError = { viewModel.dismissChatError(unifiedType) },
                                    onOpenSchedule = { viewModel.selectTab(BottomTab.Schedule) },
                                    onBack = { viewModel.navigateBackToAssistantsOrHome() },
                                )
                            }

                            is HemiaScreen.Tab -> {
                                FluidAuraBackground {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .windowInsetsPadding(WindowInsets.statusBars),
                                    ) {
                                        when (screen.tab) {
                                            BottomTab.Home -> HomeDashboardScreen(
                                                displayName = effectiveName,
                                                medicines = state.medicines,
                                                takenIdsToday = state.takenMedicineIdsToday,
                                                onToggleDose = viewModel::toggleDoseTaken,
                                                onAddMedicine = viewModel::openAddMedicineSheet,
                                                onOpenSchedule = { viewModel.selectTab(BottomTab.Schedule) },
                                                onOpenAssistant = viewModel::openAssistant,
                                                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                                            )

                                            BottomTab.Schedule -> MedicineScheduleScreen(
                                                medicines = state.medicines,
                                                takenIdsToday = state.takenMedicineIdsToday,
                                                onToggleDose = viewModel::toggleDoseTaken,
                                                onAddClick = viewModel::openAddMedicineSheet,
                                                onEditClick = viewModel::openEditMedicineSheet,
                                                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                                            )

                                            BottomTab.Assistants -> HomeDashboardScreen(
                                                displayName = effectiveName,
                                                medicines = state.medicines,
                                                takenIdsToday = state.takenMedicineIdsToday,
                                                onToggleDose = viewModel::toggleDoseTaken,
                                                onAddMedicine = viewModel::openAddMedicineSheet,
                                                onOpenSchedule = { viewModel.selectTab(BottomTab.Schedule) },
                                                onOpenAssistant = viewModel::openAssistant,
                                                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                                            )

                                            BottomTab.Settings -> SettingsScreen(
                                                displayName = effectiveName,
                                                userEmail = userEmail,
                                                isGuestMode = isGuestMode,
                                                themeMode = themeMode,
                                                fontScale = fontScale,
                                                reducedMotion = reducedMotion,
                                                autoSpeakReplies = state.autoSpeakReplies,
                                                offlinePendingCount = state.offlinePendingCount,
                                                onUpdateName = viewModel::updateDisplayName,
                                                onSelectThemeMode = viewModel::updateThemeMode,
                                                onSelectFontScale = viewModel::updateFontScale,
                                                onToggleReducedMotion = viewModel::updateReducedMotion,
                                                onToggleAutoSpeakReplies = viewModel::setAutoSpeakReplies,
                                                onSignInWithGoogle = onSignInWithGoogle,
                                                onSignOut = onSignOut,
                                                contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
                                            )
                                        }
                                    }

                                    // Floating Liquid Glass bottom navigation pill
                                    SlidingGlassBottomBar(
                                        selectedTab = screen.tab,
                                        onSelectTab = viewModel::selectTab,
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                    )
                                }
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = if (activeScreen is HemiaScreen.Tab) 86.dp else 72.dp, start = 16.dp, end = 16.dp),
                    ) { data ->
                        Snackbar(snackbarData = data)
                    }

                    if (state.isMedicineSheetVisible) {
                        MedicineEditorBottomSheet(
                            existing = state.editingMedicine,
                            onDismiss = viewModel::dismissMedicineSheet,
                            onSave = viewModel::saveMedicine,
                            onDelete = viewModel::deleteMedicine,
                        )
                    }
                }
            }
        }
    }
}
