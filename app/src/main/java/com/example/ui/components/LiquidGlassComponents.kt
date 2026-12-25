package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import com.example.ui.theme.AccentMedicine
import com.example.ui.theme.LocalHemiaGlass
import com.example.ui.theme.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Living ambient gradient mesh ("fluid aura") that drifts gently at very low CPU/GPU cost.
 * Uses draw-phase-only animation state reads (zero per-frame recompositions) and multi-stop
 * Gaussian-feathered radial gradients instead of a full-screen RenderEffect blur pass,
 * eliminating first-frame SurfaceSyncGroup stalls while staying locked at 60fps+.
 */
@Composable
fun FluidAuraBackground(
    accentOverride: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current

    val phaseState = if (reducedMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.25f) }
    } else {
        val transition = rememberInfiniteTransition(label = "fluid_aura")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 22_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "aura_phase",
        )
    }

    val primaryGlow = accentOverride?.copy(alpha = if (glass.isDark) 0.30f else 0.36f)
        ?: glass.auraPrimary
    val secondaryGlow = glass.auraSecondary
    val tertiaryGlow = glass.auraTertiary
    val alphaScale = if (glass.isDark) 0.72f else 0.90f

    val glow1Stops = remember(primaryGlow, alphaScale) {
        val a = primaryGlow.alpha * alphaScale
        listOf(
            0f to primaryGlow.copy(alpha = a),
            0.38f to primaryGlow.copy(alpha = a * 0.54f),
            0.72f to primaryGlow.copy(alpha = a * 0.16f),
            1f to Color.Transparent,
        ).toTypedArray()
    }
    val glow2Stops = remember(secondaryGlow, alphaScale) {
        val a = secondaryGlow.alpha * alphaScale
        listOf(
            0f to secondaryGlow.copy(alpha = a),
            0.38f to secondaryGlow.copy(alpha = a * 0.54f),
            0.72f to secondaryGlow.copy(alpha = a * 0.16f),
            1f to Color.Transparent,
        ).toTypedArray()
    }
    val glow3Stops = remember(tertiaryGlow, alphaScale) {
        val a = tertiaryGlow.alpha * alphaScale
        listOf(
            0f to tertiaryGlow.copy(alpha = a),
            0.38f to tertiaryGlow.copy(alpha = a * 0.52f),
            0.72f to tertiaryGlow.copy(alpha = a * 0.15f),
            1f to Color.Transparent,
        ).toTypedArray()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.baseBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read animation state ONLY during draw phase to avoid recomposing the UI tree
            val phase = phaseState.value
            val w = size.width
            val h = size.height
            val baseSpan = maxOf(w, h) * 0.62f

            val c1 = Offset(
                x = w * (0.20f + 0.13f * cos(phase)),
                y = h * (0.16f + 0.08f * sin(phase)),
            )
            val c2 = Offset(
                x = w * (0.82f + 0.11f * sin(phase * 0.9f)),
                y = h * (0.44f + 0.09f * cos(phase * 0.8f)),
            )
            val c3 = Offset(
                x = w * (0.34f + 0.14f * sin(phase + 1.8f)),
                y = h * (0.82f + 0.08f * cos(phase + 1.1f)),
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = glow1Stops,
                    center = c1,
                    radius = baseSpan * 1.15f,
                ),
                radius = baseSpan * 1.15f,
                center = c1,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = glow2Stops,
                    center = c2,
                    radius = baseSpan * 1.05f,
                ),
                radius = baseSpan * 1.05f,
                center = c2,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = glow3Stops,
                    center = c3,
                    radius = baseSpan * 1.02f,
                ),
                radius = baseSpan * 1.02f,
                center = c3,
            )
        }

        // Subtle readability veil so background blobs never compromise WCAG contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.scrimTint)
        )

        content()
    }
}

/**
 * Translucent squircle Liquid Glass container with diagonal 1dp specular border
 * and soft inner glow tinted to the active assistant's accent color.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    accentGlow: Color? = null,
    strongFill: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reducedMotion) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "glass_press_scale",
    )

    val fillColor = if (strongFill) glass.cardFillStrong else glass.cardFill
    val borderEndColor = accentGlow?.copy(alpha = if (glass.isDark) 0.28f else 0.34f)
        ?: glass.borderShadow

    val specularBorder = Brush.linearGradient(
        colors = listOf(
            glass.borderHighlight,
            glass.borderHighlight.copy(alpha = glass.borderHighlight.alpha * 0.32f),
            borderEndColor,
        ),
    )

    val interactiveModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = accentGlow ?: MaterialTheme.colorScheme.primary),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(fillColor)
            .drawBehind {
                // Soft inner accent glow concentrated near top-left refractive edge
                if (accentGlow != null) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentGlow.copy(alpha = if (glass.isDark) 0.18f else 0.14f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.12f),
                            radius = maxOf(size.width, size.height) * 0.92f,
                        )
                    )
                }
                // Subtle top specular sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.28f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f,
                    )
                )
            }
            .border(width = 1.dp, brush = specularBorder, shape = shape)
            .then(interactiveModifier)
            .padding(contentPadding),
        content = content,
    )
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
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !reducedMotion) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "pill_btn_scale",
    )

    val shape = CircleShape
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (enabled) 0.65f else 0.20f),
            Color.White.copy(alpha = 0.10f),
        )
    )

    Row(
        modifier = modifier
            .scale(scale)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.45f))
            .border(1.dp, borderBrush, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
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
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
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
    val glass = LocalHemiaGlass.current
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = if (compact) 20.dp else 24.dp,
        accentGlow = if (glass.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        strongFill = true,
        contentPadding = PaddingValues(
            horizontal = if (compact) 14.dp else 16.dp,
            vertical = if (compact) 11.dp else 14.dp,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Medical safety notice",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(if (compact) 18.dp else 20.dp),
            )
            Text(
                text = HEMIA_DISCLAIMER_TEXT,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = glass.inkSecondary,
            )
        }
    }
}

/**
 * Animated glass AI orb that gently breathes/pulses while thinking or responding.
 */
@Composable
fun BreathingGlassOrb(
    accentColor: Color,
    isActive: Boolean,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val pulseState = if (isActive && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "orb_pulse")
        transition.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb_scale",
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.0f) }
    }

    val haloColor = remember(accentColor, isActive) {
        accentColor.copy(alpha = if (isActive) 0.42f else 0.24f)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pulse = pulseState.value
            val radius = this.size.minDimension / 2f
            // Ambient outer halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor, Color.Transparent),
                    center = center,
                    radius = radius * pulse,
                ),
                radius = radius * pulse,
            )
            // Inner glass sphere
            val sphereRadius = radius * 0.68f * (if (isActive) (0.95f + (pulse - 0.9f) * 0.4f) else 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.90f),
                        accentColor.copy(alpha = 0.85f),
                        accentColor.copy(alpha = 0.45f),
                    ),
                    center = Offset(center.x - sphereRadius * 0.3f, center.y - sphereRadius * 0.35f),
                    radius = sphereRadius * 1.4f,
                ),
                radius = sphereRadius,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = sphereRadius,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
    }
}

/**
 * Glowing animated circular progress ring for daily medicine adherence.
 */
@Composable
fun AnimatedDoseProgressRing(
    takenCount: Int,
    totalCount: Int,
    accentColor: Color = AccentMedicine,
    ringSize: Dp = 132.dp,
    modifier: Modifier = Modifier,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val targetFraction = if (totalCount == 0) 0f else (takenCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (reducedMotion) {
            tween(180)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        },
        label = "dose_ring_progress",
    )

    val percentText = "${(targetFraction * 100).toInt()}%"

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 12.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Soft track
            drawArc(
                color = if (glass.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.08f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Ambient halo behind progress arc
            if (animatedProgress > 0.01f) {
                drawArc(
                    color = accentColor.copy(alpha = if (glass.isDark) 0.34f else 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 6.dp.toPx(), cap = StrokeCap.Round),
                )
                // Crisp luminous foreground arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.85f),
                            Color(0xFF38BDF8),
                            accentColor,
                        ),
                    ),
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
                style = MaterialTheme.typography.headlineMedium,
                color = glass.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (totalCount == 0) "Ready" else "$percentText done",
                style = MaterialTheme.typography.labelSmall,
                color = glass.inkSecondary,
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
    NavItem(BottomTab.Assistants, "AI Hub", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    NavItem(BottomTab.Settings, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
)

/**
 * Floating Liquid Glass bottom navigation pill with a smooth sliding luminous indicator.
 */
@Composable
fun SlidingGlassBottomBar(
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalHemiaGlass.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val selectedIndex = BottomNavItems.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glass.borderHighlight,
            glass.borderHighlight.copy(alpha = glass.borderHighlight.alpha * 0.25f),
            glass.borderShadow,
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(CircleShape)
                .background(glass.bottomBarFill)
                .border(1.dp, borderBrush, CircleShape)
                .padding(5.dp),
        ) {
            val itemWidth = maxWidth / BottomNavItems.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = if (reducedMotion) {
                    tween(160)
                } else {
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    )
                },
                label = "nav_pill_offset",
            )

            // Sliding luminous glass indicator pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.30f else 0.18f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = if (glass.isDark) 0.18f else 0.10f),
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = if (glass.isDark) 0.32f else 0.85f),
                        CircleShape,
                    ),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                BottomNavItems.forEach { item ->
                    val isSelected = item.tab == selectedTab
                    val tint = if (isSelected) {
                        if (glass.isDark) Color.White else MaterialTheme.colorScheme.primary
                    } else {
                        glass.inkMuted
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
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
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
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
