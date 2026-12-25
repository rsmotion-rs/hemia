package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BottomTab
import com.example.model.HEMIA_DISCLAIMER_TEXT
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealLight
import com.example.ui.theme.LocalHemiaGlass
import com.example.ui.theme.LocalReducedMotion

/**
 * Clean, calm editorial background with a subtle top tonal wash—no heavy blur or drifting blobs.
 */
@Composable
fun FluidAuraBackground(
    accentOverride: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalHemiaGlass.current
    val topWash = accentOverride?.copy(alpha = if (palette.isDark) 0.08f else 0.06f)
        ?: palette.auraPrimary.copy(alpha = if (palette.isDark) 0.55f else 0.65f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        topWash,
                        palette.baseBg,
                        palette.baseBg,
                    )
                )
            )
            .background(palette.scrimTint),
        content = content,
    )
}

/**
 * Crisp, solid elevated card with clean hairline border—high contrast and effortless to scan.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    accentGlow: Color? = null,
    strongFill: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reducedMotion) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "card_press_scale",
    )

    val fillColor = if (strongFill) palette.cardFillStrong else palette.cardFill
    val borderColor = when {
        accentGlow != null && accentGlow == MaterialTheme.colorScheme.error ->
            MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
        strongFill -> palette.borderShadow.copy(alpha = if (palette.isDark) 0.65f else 0.55f)
        else -> palette.borderHighlight
    }

    val interactiveModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = MaterialTheme.colorScheme.primary),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.scale(scale),
        shape = shape,
        color = fillColor,
        tonalElevation = if (palette.isDark) 1.dp else 0.dp,
        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .then(interactiveModifier)
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val palette = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "btn_scale",
    )

    val shape = RoundedCornerShape(16.dp)
    val isLightSurfaceBtn = containerColor == palette.cardFill || containerColor == palette.cardFillStrong || containerColor == palette.cardFillSubtle

    Row(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.45f))
            .then(
                if (isLightSurfaceBtn) {
                    Modifier.border(1.dp, palette.borderShadow, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MedicalDisclaimerBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val palette = LocalHemiaGlass.current
    val bannerBg = if (palette.isDark) Color(0xFF152528) else Color(0xFFEAF3F5)
    val bannerBorder = if (palette.isDark) Color(0xFF28474D) else Color(0xFFC6DEE3)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compact) 14.dp else 16.dp))
            .background(bannerBg)
            .border(1.dp, bannerBorder, RoundedCornerShape(if (compact) 14.dp else 16.dp))
            .padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 10.dp else 12.dp,
            ),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = "Medical safety notice",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(if (compact) 18.dp else 20.dp),
        )
        Text(
            text = HEMIA_DISCLAIMER_TEXT,
            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
        )
    }
}

/**
 * Calm solid monogram badge for the unified HEMIA assistant (soft pulse only when actively thinking/listening).
 */
@Composable
fun BreathingGlassOrb(
    accentColor: Color,
    isActive: Boolean,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val pulseState = if (isActive && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "assistant_pulse")
        transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "assistant_scale",
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.0f) }
    }

    val solidTone = if (palette.isDark) BrandTealLight else BrandTeal

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            if (isActive) {
                drawCircle(
                    color = solidTone.copy(alpha = 0.20f),
                    radius = radius * pulseState.value,
                    center = center,
                )
            }
            drawCircle(
                color = solidTone,
                radius = radius * 0.80f,
                center = center,
            )
        }
    }
}

/**
 * Clean, high-contrast circular progress ring for daily medicine adherence.
 */
@Composable
fun AnimatedDoseProgressRing(
    takenCount: Int,
    totalCount: Int,
    accentColor: Color = BrandTeal,
    ringSize: Dp = 122.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val targetFraction = if (totalCount == 0) 0f else (takenCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val arcColor = if (palette.isDark) BrandTealLight else BrandTeal

    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (reducedMotion) {
            tween(150)
        } else {
            tween(durationMillis = 420, easing = FastOutSlowInEasing)
        },
        label = "dose_ring_progress",
    )

    val percentText = "${(targetFraction * 100).toInt()}%"

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = if (palette.isDark) Color(0xFF283732) else Color(0xFFE5E1D7),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            if (animatedProgress > 0.01f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (totalCount == 0) "0/0" else "$takenCount/$totalCount",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (totalCount == 0) "Ready" else "$percentText done",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
            )
        }
    }
}

private data class NavItem(
    val tab: BottomTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val BottomNavItems = listOf(
    NavItem(BottomTab.Home, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(BottomTab.Schedule, "Meds", Icons.Rounded.Medication, Icons.Outlined.Medication, "nav_meds"),
    NavItem(BottomTab.Assistants, "HEMIA AI", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_ai"),
    NavItem(BottomTab.Settings, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
)

/**
 * Clean, grounded solid M3-style bottom navigation bar with crisp active pill indicator.
 */
@Composable
fun SlidingGlassBottomBar(
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHemiaGlass.current
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.bottomBarFill,
        shadowElevation = if (palette.isDark) 0.dp else 6.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = palette.borderHighlight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(68.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavItems.forEach { item ->
                    val isSelected = item.tab == selectedTab
                    val tint = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        palette.inkMuted
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = MaterialTheme.colorScheme.primary),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(item.tab)
                                },
                            )
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else palette.inkMuted,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
