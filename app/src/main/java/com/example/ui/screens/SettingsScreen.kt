package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FontScaleOption
import com.example.model.ThemeMode
import com.example.notifications.MedicineReminderScheduler
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.theme.AccentEverydayQa
import com.example.ui.theme.AccentHealthInfo
import com.example.ui.theme.AccentMedicine
import com.example.ui.theme.AccentWellness
import com.example.ui.theme.LocalHemiaGlass

@Composable
fun SettingsScreen(
    displayName: String,
    userEmail: String?,
    isGuestMode: Boolean,
    themeMode: ThemeMode,
    fontScale: FontScaleOption,
    reducedMotion: Boolean,
    autoSpeakReplies: Boolean,
    offlinePendingCount: Int,
    onUpdateName: (String) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleAutoSpeakReplies: (Boolean) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues,
) {
    val glass = LocalHemiaGlass.current
    val context = LocalContext.current
    var showNameDialog by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    val notificationsGranted = remember {
        MedicineReminderScheduler.hasNotificationPermission(context)
    }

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
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "settings_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.ink,
                    )
                    Text(
                        text = "Personalize readability, glass lighting, and reminders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary,
                    )
                }
            }

            // Profile Card
            item(key = "profile_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentHealthInfo,
                    strongFill = true,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                .border(1.dp, glass.borderHighlight, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "H",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName.ifBlank { "Friend" },
                                style = MaterialTheme.typography.titleLarge,
                                color = glass.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val accountLabel = if (isGuestMode) {
                                "Using on this device (No Sign-In)"
                            } else {
                                userEmail
                            }
                            if (!accountLabel.isNullOrBlank()) {
                                Text(
                                    text = accountLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(
                            onClick = { showNameDialog = true },
                            modifier = Modifier.testTag("settings_edit_name_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit display name",
                                tint = glass.inkSecondary,
                            )
                        }
                    }
                }
            }

            // Theme Mode Selector (System / Pearl Glass / Midnight Glass)
            item(key = "theme_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentEverydayQa,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = "Liquid Glass Theme",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = mode == themeMode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.30f else 0.16f)
                                            } else {
                                                glass.cardFillSubtle
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else glass.borderHighlight.copy(alpha = 0.45f),
                                            CircleShape,
                                        )
                                        .clickable { onSelectThemeMode(mode) }
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                        .testTag("theme_option_${mode.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) {
                                            if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                                        } else {
                                            glass.inkSecondary
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Font Size Selector (Normal / Large)
            item(key = "font_scale_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentMedicine,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatSize,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Text Size",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FontScaleOption.entries.forEach { option ->
                                val selected = option == fontScale
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.30f else 0.16f)
                                            } else {
                                                glass.cardFillSubtle
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else glass.borderHighlight.copy(alpha = 0.45f),
                                            CircleShape,
                                        )
                                        .clickable { onSelectFontScale(option) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("font_option_${option.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) {
                                            if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                                        } else {
                                            glass.inkSecondary
                                        },
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Preview: Clear, comfortable reading for every dose and answer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.inkSecondary,
                        )
                    }
                }
            }

            // Reduced Motion Toggle
            item(key = "motion_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentWellness,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MotionPhotosOff,
                            contentDescription = null,
                            tint = AccentWellness,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reduced Motion",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                            Text(
                                text = "Pause background aura drift and soften bounce effects.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.inkSecondary,
                            )
                        }
                        Switch(
                            checked = reducedMotion,
                            onCheckedChange = onToggleReducedMotion,
                            modifier = Modifier.testTag("reduced_motion_switch"),
                        )
                    }
                }
            }

            // Voice Read-Aloud Toggle
            item(key = "voice_read_aloud_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentHealthInfo,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Read AI Replies Aloud",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                            Text(
                                text = "Automatically speak assistant answers at a calm, clear pace.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.inkSecondary,
                            )
                        }
                        Switch(
                            checked = autoSpeakReplies,
                            onCheckedChange = onToggleAutoSpeakReplies,
                            modifier = Modifier.testTag("auto_speak_switch"),
                        )
                    }
                }
            }

            // Encrypted Offline Storage Status
            item(key = "encrypted_storage_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentMedicine,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Encrypted Offline Storage",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                            Text(
                                text = when {
                                    isGuestMode -> "Protected on-device with hardware-backed AES-256 encryption. Sign in anytime for cloud sync."
                                    offlinePendingCount > 0 -> "Protected on-device with AES-256 encryption. $offlinePendingCount item(s) waiting to sync."
                                    else -> "Protected on-device with hardware-backed AES-256 encryption for offline access."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.inkSecondary,
                            )
                        }
                    }
                }
            }

            // Notifications Shortcut
            item(key = "notifications_card") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(18.dp),
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notification Settings",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.ink,
                            )
                            Text(
                                text = if (notificationsGranted) {
                                    "Allowed — medicine reminders can alert you on time."
                                } else {
                                    "Tap to enable reminder notifications in Android Settings."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.inkSecondary,
                            )
                        }
                    }
                }
            }

            // Medical Disclaimer
            item(key = "disclaimer_card") {
                MedicalDisclaimerBanner()
            }

            // Optional Google Sign-In (Guest) or Sign Out (Signed In)
            item(key = "auth_action") {
                Spacer(Modifier.height(4.dp))
                if (isGuestMode) {
                    GlassPillButton(
                        text = "Sign in with Google for Cloud Sync",
                        leadingIcon = Icons.Rounded.AccountCircle,
                        onClick = onSignInWithGoogle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_google_sign_in_button"),
                    )
                } else {
                    GlassPillButton(
                        text = "Sign Out",
                        leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.88f),
                        contentColor = Color.White,
                        onClick = { showSignOutConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button"),
                    )
                }
            }
        }
    }

    if (showNameDialog) {
        var edited by remember { mutableStateOf(displayName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Update greeting name") },
            text = {
                OutlinedTextField(
                    value = edited,
                    onValueChange = { if (it.length <= 60) edited = it },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    label = { Text("Preferred name") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateName(edited)
                        showNameDialog = false
                    },
                    enabled = edited.isNotBlank(),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("Sign out of HEMIA?") },
            text = { Text("Local reminder alerts on this device will pause until you sign back in.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                ) { Text("Sign Out", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
