package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AssistantType
import com.example.model.MedicineItem
import com.example.ui.components.AnimatedDoseProgressRing
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.theme.AccentMedicine
import com.example.ui.theme.LocalHemiaGlass
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.accentColor
import com.example.ui.theme.accessibleAccent
import com.example.ui.theme.iconVector
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    displayName: String,
    medicines: List<MedicineItem>,
    takenIdsToday: Set<String>,
    onToggleDose: (String) -> Unit,
    onAddMedicine: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenAssistant: (AssistantType) -> Unit,
    contentPadding: PaddingValues,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current

    val greeting by remember {
        derivedStateOf {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 4..11 -> "Good morning"
                in 12..16 -> "Good afternoon"
                else -> "Good evening"
            }
        }
    }

    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    val takenCount by remember(medicines, takenIdsToday) {
        derivedStateOf { medicines.count { it.id in takenIdsToday } }
    }

    val nextReminder by remember(medicines, takenIdsToday) {
        derivedStateOf {
            val now = Calendar.getInstance()
            val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val remaining = medicines.filter { it.id !in takenIdsToday }
            remaining.firstOrNull { it.minutesOfDay >= currentMinutes }
                ?: remaining.firstOrNull()
        }
    }

    // Staggered entrance animation flags
    var showHero by remember { mutableStateOf(reducedMotion) }
    var showNext by remember { mutableStateOf(reducedMotion) }
    var showAssistants by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            showHero = true
            showNext = true
            showAssistants = true
        } else {
            showHero = true
            delay(85)
            showNext = true
            delay(95)
            showAssistants = true
        }
    }

    val safeName = displayName.ifBlank { "Friend" }
    val initial = safeName.firstOrNull()?.uppercaseChar()?.toString() ?: "H"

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
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Personalized Greeting Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.inkMuted,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$greeting, $safeName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = glass.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                            .border(1.dp, glass.borderHighlight, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Daily Progress Ring Hero Card
            item(key = "progress_hero") {
                AnimatedVisibility(
                    visible = showHero,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        )
                    ) { it / 5 },
                ) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_progress_card"),
                        cornerRadius = 28.dp,
                        accentGlow = AccentMedicine,
                        strongFill = true,
                        contentPadding = PaddingValues(20.dp),
                        onClick = onOpenSchedule,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            AnimatedDoseProgressRing(
                                takenCount = takenCount,
                                totalCount = medicines.size,
                                accentColor = AccentMedicine,
                                ringSize = 122.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Today's Medicines",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.ink,
                                )
                                val statusSubtitle = when {
                                    medicines.isEmpty() -> "Add your daily medicines for gentle reminders."
                                    takenCount == medicines.size -> "Wonderful job! All doses are complete today."
                                    else -> "${medicines.size - takenCount} remaining today. Tap below to review."
                                }
                                Text(
                                    text = statusSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.inkSecondary,
                                )
                                GlassPillButton(
                                    text = if (medicines.isEmpty()) "Add Medicine" else "View Schedule",
                                    leadingIcon = if (medicines.isEmpty()) Icons.Rounded.Add else Icons.Rounded.Medication,
                                    onClick = if (medicines.isEmpty()) onAddMedicine else onOpenSchedule,
                                    modifier = Modifier
                                        .testTag("home_progress_action_button"),
                                )
                            }
                        }
                    }
                }
            }

            // Next Upcoming Reminder Card
            item(key = "next_reminder") {
                AnimatedVisibility(
                    visible = showNext,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        )
                    ) { it / 4 },
                ) {
                    val reminder = nextReminder
                    if (reminder != null) {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_next_reminder_card"),
                            cornerRadius = 26.dp,
                            accentGlow = AccentMedicine,
                            contentPadding = PaddingValues(18.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Alarm,
                                        contentDescription = null,
                                        tint = AssistantType.MEDICINE_REMINDER.accessibleAccent(glass.isDark),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Next Upcoming Reminder",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AssistantType.MEDICINE_REMINDER.accessibleAccent(glass.isDark),
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = reminder.formattedTime,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = glass.ink,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reminder.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = glass.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = reminder.dosage,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = glass.inkSecondary,
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Restaurant,
                                                contentDescription = null,
                                                tint = glass.inkMuted,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Text(
                                                text = reminder.resolvedMeal.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = glass.inkSecondary,
                                            )
                                        }
                                    }

                                    GlassPillButton(
                                        text = "Taken",
                                        leadingIcon = Icons.Rounded.CheckCircle,
                                        onClick = { onToggleDose(reminder.id) },
                                        modifier = Modifier.testTag("home_mark_taken_button"),
                                    )
                                }
                            }
                        }
                    } else if (medicines.isNotEmpty()) {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            accentGlow = AccentMedicine,
                            contentPadding = PaddingValues(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "All doses complete",
                                    tint = AssistantType.MEDICINE_REMINDER.accessibleAccent(glass.isDark),
                                    modifier = Modifier.size(28.dp),
                                )
                                Column {
                                    Text(
                                        text = "All caught up for today",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = glass.ink,
                                    )
                                    Text(
                                        text = "Every scheduled dose has been marked taken.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.inkSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unified Single HEMIA AI Assistant Card
            item(key = "ai_section_title") {
                Text(
                    text = "Your Health Assistant",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.ink,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            item(key = "unified_ai_card") {
                AnimatedVisibility(
                    visible = showAssistants,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        )
                    ) { it / 4 },
                ) {
                    UnifiedAssistantCard(
                        onClick = { onOpenAssistant(AssistantType.UNIFIED) },
                        modifier = Modifier.testTag("assistant_card_unified"),
                    )
                }
            }

            item(key = "home_disclaimer") {
                MedicalDisclaimerBanner(compact = true)
            }
        }
    }
}

@Composable
private fun UnifiedAssistantCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHemiaGlass.current
    val unified = AssistantType.UNIFIED
    val accessibleAccent = unified.accessibleAccent(palette.isDark)

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        strongFill = true,
        contentPadding = PaddingValues(20.dp),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = unified.iconVector(),
                        contentDescription = unified.title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unified.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "One calm chat for lab terms, medicine timing, daily wellness & everyday questions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TopicBadge(label = "Health Info", modifier = Modifier.weight(1f))
                TopicBadge(label = "Medicines", modifier = Modifier.weight(1f))
                TopicBadge(label = "Wellness", modifier = Modifier.weight(1f))
            }

            GlassPillButton(
                text = "Ask HEMIA",
                leadingIcon = Icons.Rounded.ChevronRight,
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_ask_hemia_button"),
            )

            Text(
                text = "Type or tap the mic inside chat to talk & listen aloud.",
                style = MaterialTheme.typography.bodySmall,
                color = accessibleAccent,
            )
        }
    }
}

@Composable
private fun TopicBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHemiaGlass.current
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.cardFillSubtle)
            .border(1.dp, palette.borderHighlight, CircleShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkSecondary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
