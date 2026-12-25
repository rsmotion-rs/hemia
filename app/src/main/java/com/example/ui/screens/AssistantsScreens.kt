package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AssistantType
import com.example.model.ChatMessage
import com.example.model.ChatStreamState
import com.example.model.MessageRole
import com.example.ui.components.BreathingGlassOrb
import com.example.ui.components.FluidAuraBackground
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.theme.LocalHemiaGlass
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.accentColor
import com.example.ui.theme.accessibleAccent
import com.example.ui.theme.iconVector
import com.example.voice.VoiceUiState

@Composable
fun AssistantsHubScreen(
    allMessages: List<ChatMessage>,
    onOpenAssistant: (AssistantType) -> Unit,
    contentPadding: PaddingValues,
) {
    val glass = LocalHemiaGlass.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 18.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hub_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "AI Health Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.ink,
                    )
                    Text(
                        text = "Talk or type with any assistant for clear, read-aloud guidance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary,
                    )
                }
            }

            item(key = "hub_disclaimer") {
                MedicalDisclaimerBanner(compact = true)
            }

            items(
                items = AssistantType.entries,
                key = { it.name },
            ) { type ->
                val count = remember(allMessages, type) {
                    allMessages.count { it.resolvedAssistant == type }
                }
                val accent = type.accentColor()
                val accessibleAccent = type.accessibleAccent(glass.isDark)

                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_assistant_${type.name.lowercase()}"),
                    cornerRadius = 26.dp,
                    accentGlow = accent,
                    contentPadding = PaddingValues(18.dp),
                    onClick = { onOpenAssistant(type) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BreathingGlassOrb(
                                accentColor = accent,
                                isActive = false,
                                size = 56.dp,
                            )
                            Icon(
                                imageVector = type.iconVector(),
                                contentDescription = type.title,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = type.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = glass.ink,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = type.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.inkSecondary,
                            )
                            if (count > 0) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "$count saved message${if (count == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accessibleAccent,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open ${type.title}",
                            tint = glass.inkMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AssistantChatScreen(
    type: AssistantType,
    messages: List<ChatMessage>,
    streamState: ChatStreamState,
    voiceState: VoiceUiState,
    autoSpeakReplies: Boolean,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onStartVoice: () -> Unit,
    onStopVoiceAndSend: () -> Unit,
    onCancelVoice: () -> Unit,
    onToggleSpeakMessage: (String, String) -> Unit,
    onDismissVoiceError: () -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onOpenSchedule: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val glass = LocalHemiaGlass.current
    val haptic = LocalHapticFeedback.current
    val accent = type.accentColor()
    val accessibleAccent = type.accessibleAccent(glass.isDark)
    val isBusy = streamState is ChatStreamState.Thinking || streamState is ChatStreamState.Streaming

    var inputText by remember(type) { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var micPermissionDeniedMessage by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionDeniedMessage = null
            onStartVoice()
        } else {
            micPermissionDeniedMessage = "Microphone permission is needed to talk to HEMIA."
        }
    }

    val totalItemsCount = messages.size + if (streamState !is ChatStreamState.Idle) 1 else 0
    LaunchedEffect(totalItemsCount, (streamState as? ChatStreamState.Streaming)?.text?.length) {
        if (totalItemsCount > 0) {
            listState.animateScrollToItem(totalItemsCount - 1)
        }
    }

    FluidAuraBackground(accentOverride = accent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding(),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = glass.ink,
                    )
                }

                BreathingGlassOrb(
                    accentColor = accent,
                    isActive = isBusy || voiceState.isSpeaking || voiceState.isListening,
                    size = 42.dp,
                )

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = type.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = when {
                            voiceState.isListening -> "Listening to you…"
                            voiceState.isSpeaking -> "Speaking aloud…"
                            streamState is ChatStreamState.Thinking -> "Thinking carefully…"
                            streamState is ChatStreamState.Streaming -> "Responding…"
                            else -> type.subtitle
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isBusy || voiceState.isListening || voiceState.isSpeaking) accessibleAccent else glass.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Auto-speak read-aloud toggle
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleAutoSpeak(!autoSpeakReplies)
                    },
                    modifier = Modifier.testTag("chat_auto_speak_toggle"),
                ) {
                    Icon(
                        imageVector = if (autoSpeakReplies) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (autoSpeakReplies) "Auto-speak replies on" else "Auto-speak replies off",
                        tint = if (autoSpeakReplies) accessibleAccent else glass.inkMuted,
                    )
                }

                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("chat_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = glass.inkSecondary,
                        )
                    }
                }
            }

            // Gentle safety disclaimer banner pinned inside AI chats
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                MedicalDisclaimerBanner(
                    compact = true,
                    modifier = Modifier.widthIn(max = 680.dp),
                )
            }

            // Quick jump to schedule for Medicine Helper assistant
            if (type == AssistantType.MEDICINE_REMINDER) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    LiquidGlassCard(
                        cornerRadius = 50.dp,
                        accentGlow = accent,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        onClick = onOpenSchedule,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chat_open_schedule_chip"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = accessibleAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Open Medicine Schedule",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.ink,
                            )
                        }
                    }
                }
            }

            // Chat Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (messages.isEmpty() && streamState is ChatStreamState.Idle) {
                    item(key = "chat_welcome_empty") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            cornerRadius = 26.dp,
                            accentGlow = accent,
                            strongFill = true,
                            contentPadding = PaddingValues(20.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                BreathingGlassOrb(
                                    accentColor = accent,
                                    isActive = true,
                                    size = 64.dp,
                                )
                                Text(
                                    text = "Ask ${type.title}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = glass.ink,
                                )
                                Text(
                                    text = "Tap the microphone to speak, tap a starter question below, or type in plain language.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.inkSecondary,
                                )
                            }
                        }
                    }
                }

                items(
                    items = messages,
                    key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } },
                ) { msg ->
                    val isSpeakingThis = voiceState.isSpeaking && voiceState.speakingMessageId == msg.id
                    ChatBubbleItem(
                        role = msg.resolvedRole,
                        text = msg.text,
                        accent = accent,
                        accessibleAccent = accessibleAccent,
                        isSpeaking = isSpeakingThis,
                        onToggleSpeak = if (msg.resolvedRole == MessageRole.MODEL) {
                            { onToggleSpeakMessage(msg.id, msg.text) }
                        } else {
                            null
                        },
                    )
                }

                when (streamState) {
                    is ChatStreamState.Thinking -> {
                        item(key = "stream_thinking") {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                LiquidGlassCard(
                                    cornerRadius = 24.dp,
                                    accentGlow = accent,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        BreathingGlassOrb(
                                            accentColor = accent,
                                            isActive = true,
                                            size = 24.dp,
                                        )
                                        Text(
                                            text = "Preparing a clear answer…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = glass.inkSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is ChatStreamState.Streaming -> {
                        item(key = "stream_active") {
                            ChatBubbleItem(
                                role = MessageRole.MODEL,
                                text = streamState.text,
                                accent = accent,
                                accessibleAccent = accessibleAccent,
                                isSpeaking = false,
                                onToggleSpeak = null,
                            )
                        }
                    }

                    is ChatStreamState.Error -> {
                        item(key = "stream_error") {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxWidth(),
                                cornerRadius = 22.dp,
                                accentGlow = MaterialTheme.colorScheme.error,
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = "Assistant error",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = streamState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.ink,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = onDismissError) {
                                        Text("Dismiss")
                                    }
                                }
                            }
                        }
                    }

                    ChatStreamState.Idle -> Unit
                }
            }

            // Voice error banner (friendly retryable feedback)
            val activeVoiceError = micPermissionDeniedMessage ?: voiceState.voiceError
            AnimatedVisibility(visible = activeVoiceError != null && !voiceState.isListening) {
                if (activeVoiceError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                            cornerRadius = 20.dp,
                            accentGlow = MaterialTheme.colorScheme.error,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Voice notice",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = activeVoiceError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.ink,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        micPermissionDeniedMessage = null
                                        onDismissVoiceError()
                                    }
                                ) { Text("OK") }
                            }
                        }
                    }
                }
            }

            // Live Listening Liquid Glass Voice Card
            AnimatedVisibility(
                visible = voiceState.isListening,
                enter = fadeIn() + slideInVertically { it / 3 },
                exit = fadeOut(),
            ) {
                val ampScale by animateFloatAsState(
                    targetValue = 1f + voiceState.audioLevel * 0.28f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "voice_amp_scale",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .testTag("voice_listening_card"),
                        cornerRadius = 26.dp,
                        accentGlow = accent,
                        strongFill = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .scale(ampScale)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.28f))
                                        .border(1.5.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = "Listening microphone",
                                        tint = accessibleAccent,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Listening… speak naturally",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accessibleAccent,
                                    )
                                    Text(
                                        text = voiceState.partialTranscript.ifBlank {
                                            "Your words will appear here as you speak."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = glass.ink,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GlassPillButton(
                                    text = "Cancel",
                                    leadingIcon = Icons.Rounded.Close,
                                    containerColor = glass.cardFillSubtle,
                                    contentColor = glass.ink,
                                    onClick = onCancelVoice,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_cancel_button"),
                                )
                                GlassPillButton(
                                    text = "Done & Send",
                                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                                    containerColor = accessibleAccent,
                                    contentColor = Color.White,
                                    onClick = onStopVoiceAndSend,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_send_button"),
                                )
                            }
                        }
                    }
                }
            }

            // Quick-Tap Starter Question Chips (when idle and not listening)
            if (!isBusy && !voiceState.isListening) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = type.starterQuestions,
                        key = { it },
                    ) { chipText ->
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(glass.cardFillStrong)
                                .border(
                                    1.dp,
                                    accent.copy(alpha = if (glass.isDark) 0.42f else 0.48f),
                                    CircleShape,
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSendMessage(chipText)
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("starter_chip_${chipText.hashCode()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = chipText,
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Floating Liquid Glass Input Pill with Microphone + Send
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(glass.bottomBarFill)
                        .border(1.dp, glass.borderHighlight.copy(alpha = 0.7f), RoundedCornerShape(30.dp))
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Accessible 48dp Voice Input Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (voiceState.isListening) accent.copy(alpha = 0.35f)
                                else accent.copy(alpha = if (glass.isDark) 0.18f else 0.14f)
                            )
                            .clickable(enabled = !isBusy) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (voiceState.isListening) {
                                    onStopVoiceAndSend()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        micPermissionDeniedMessage = null
                                        onStartVoice()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("chat_mic_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (voiceState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (voiceState.isListening) "Stop listening" else "Talk to ${type.title}",
                            tint = accessibleAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    TextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 2000) inputText = it },
                        placeholder = {
                            Text(
                                text = type.placeholderHint,
                                color = glass.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send,
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank() && !isBusy) {
                                    val prompt = inputText
                                    inputText = ""
                                    onSendMessage(prompt)
                                }
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = glass.ink,
                            unfocusedTextColor = glass.ink,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                    )

                    val canSend = inputText.isNotBlank() && !isBusy
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (canSend) accessibleAccent else glass.inkMuted.copy(alpha = 0.25f)
                            )
                            .clickable(enabled = canSend) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val prompt = inputText
                                inputText = ""
                                onSendMessage(prompt)
                            }
                            .testTag("chat_send_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) Color.White else glass.inkMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear conversation?") },
            text = { Text("This deletes your saved chat messages with ${type.title} from this device and the cloud.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearChat()
                    }
                ) { Text("Clear", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Keep") }
            },
        )
    }
}

@Composable
private fun ChatBubbleItem(
    role: MessageRole,
    text: String,
    accent: Color,
    accessibleAccent: Color,
    isSpeaking: Boolean,
    onToggleSpeak: (() -> Unit)?,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val isUser = role == MessageRole.USER
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        ) { it / 4 },
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            val bubbleShape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp,
                bottomStart = if (isUser) 24.dp else 8.dp,
                bottomEnd = if (isUser) 8.dp else 24.dp,
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 316.dp)
                    .clip(bubbleShape)
                    .background(
                        if (isUser) {
                            accent.copy(alpha = if (glass.isDark) 0.28f else 0.22f)
                        } else {
                            glass.cardFillStrong
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSpeaking) {
                            accessibleAccent
                        } else if (isUser) {
                            accent.copy(alpha = if (glass.isDark) 0.55f else 0.52f)
                        } else {
                            glass.borderHighlight.copy(alpha = 0.72f)
                        },
                        shape = bubbleShape,
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (onToggleSpeak != null) 4.dp else 12.dp),
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.ink,
                    fontWeight = if (isUser) FontWeight.Medium else FontWeight.Normal,
                )

                if (onToggleSpeak != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onToggleSpeak() }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "Stop reading aloud" else "Listen to reply",
                                tint = accessibleAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (isSpeaking) "Stop reading" else "Listen",
                                style = MaterialTheme.typography.labelMedium,
                                color = accessibleAccent,
                            )
                        }
                    }
                }
            }
        }
    }
}
