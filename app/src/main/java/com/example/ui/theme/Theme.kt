package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.model.AssistantType
import com.example.model.FontScaleOption
import com.example.model.ThemeMode

@Immutable
data class HemiaGlassPalette(
    val isDark: Boolean,
    val baseBg: Color,
    val auraPrimary: Color,
    val auraSecondary: Color,
    val auraTertiary: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val cardFill: Color,
    val cardFillStrong: Color,
    val cardFillSubtle: Color,
    val borderHighlight: Color,
    val borderShadow: Color,
    val bottomBarFill: Color,
    val scrimTint: Color,
)

private val WarmLightPalette = HemiaGlassPalette(
    isDark = false,
    baseBg = IvoryBase,
    auraPrimary = Color(0xFFE7EFEA),
    auraSecondary = Color(0xFFF3ECE1),
    auraTertiary = Color(0xFFE5ECF2),
    ink = IvoryInk,
    inkSecondary = IvoryInkSecondary,
    inkMuted = IvoryInkMuted,
    cardFill = IvorySurface,
    cardFillStrong = IvorySurface,
    cardFillSubtle = IvorySurfaceSubtle,
    borderHighlight = IvoryBorder,
    borderShadow = IvoryBorderStrong,
    bottomBarFill = IvorySurface,
    scrimTint = Color.Transparent,
)

private val DeepDarkPalette = HemiaGlassPalette(
    isDark = true,
    baseBg = SlateBase,
    auraPrimary = Color(0xFF152622),
    auraSecondary = Color(0xFF1D221D),
    auraTertiary = Color(0xFF152028),
    ink = SlateInk,
    inkSecondary = SlateInkSecondary,
    inkMuted = SlateInkMuted,
    cardFill = SlateSurface,
    cardFillStrong = SlateSurface,
    cardFillSubtle = SlateSurfaceSubtle,
    borderHighlight = SlateBorder,
    borderShadow = SlateBorderStrong,
    bottomBarFill = SlateSurface,
    scrimTint = Color.Transparent,
)

private val WarmLightColorScheme = lightColorScheme(
    primary = BrandTeal,
    onPrimary = Color.White,
    primaryContainer = BrandTealContainer,
    onPrimaryContainer = BrandTealOnContainer,
    secondary = AccentAmber,
    onSecondary = Color.White,
    secondaryContainer = AccentAmberContainer,
    onSecondaryContainer = Color(0xFF5A300B),
    tertiary = AccentSlateBlue,
    onTertiary = Color.White,
    background = IvoryBase,
    onBackground = IvoryInk,
    surface = IvorySurface,
    onSurface = IvoryInk,
    surfaceVariant = IvorySurfaceSubtle,
    onSurfaceVariant = IvoryInkSecondary,
    outline = IvoryBorderStrong,
    outlineVariant = IvoryBorder,
    error = ErrorCoralLight,
    onError = Color.White,
)

private val DeepDarkColorScheme = darkColorScheme(
    primary = BrandTealLight,
    onPrimary = Color(0xFF062E27),
    primaryContainer = BrandTealDarkContainer,
    onPrimaryContainer = BrandTealDarkOnContainer,
    secondary = AccentAmberLight,
    onSecondary = Color(0xFF3E2208),
    secondaryContainer = AccentAmberDarkContainer,
    onSecondaryContainer = Color(0xFFFDE4C8),
    tertiary = AccentSlateBlueLight,
    onTertiary = Color(0xFF0D2844),
    background = SlateBase,
    onBackground = SlateInk,
    surface = SlateSurface,
    onSurface = SlateInk,
    surfaceVariant = SlateSurfaceSubtle,
    onSurfaceVariant = SlateInkSecondary,
    outline = SlateBorderStrong,
    outlineVariant = SlateBorder,
    error = ErrorCoral,
    onError = Color(0xFF3A0806),
)

val HemiaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalHemiaGlass = staticCompositionLocalOf { WarmLightPalette }
val LocalReducedMotion = staticCompositionLocalOf { false }

fun AssistantType.accentColor(): Color = BrandTeal

fun AssistantType.accessibleAccent(isDark: Boolean): Color =
    if (isDark) BrandTealLight else BrandTeal

fun AssistantType.iconVector(): ImageVector = Icons.Rounded.HealthAndSafety

@Composable
fun HemiaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: FontScaleOption = FontScaleOption.NORMAL,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val palette = if (useDark) DeepDarkPalette else WarmLightPalette
    val colorScheme = if (useDark) DeepDarkColorScheme else WarmLightColorScheme
    val typography = buildHemiaTypography(fontScale.multiplier)

    CompositionLocalProvider(
        LocalHemiaGlass provides palette,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = HemiaShapes,
            content = content,
        )
    }
}
