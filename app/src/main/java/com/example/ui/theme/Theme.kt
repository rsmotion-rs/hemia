package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Medication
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

private val PearlGlassPalette = HemiaGlassPalette(
    isDark = false,
    baseBg = PearlBase,
    auraPrimary = PearlGlowAqua,
    auraSecondary = PearlGlowMint,
    auraTertiary = PearlGlowLavender,
    ink = PearlInk,
    inkSecondary = PearlInkSecondary,
    inkMuted = PearlInkMuted,
    cardFill = PearlCardFill,
    cardFillStrong = PearlCardFillStrong,
    cardFillSubtle = PearlCardFillSubtle,
    borderHighlight = PearlBorderHighlight,
    borderShadow = PearlBorderShadow,
    bottomBarFill = Color(0xD9FFFFFF),
    scrimTint = Color(0x47FFFFFF),
)

private val MidnightGlassPalette = HemiaGlassPalette(
    isDark = true,
    baseBg = MidnightBase,
    auraPrimary = MidnightGlowEmerald,
    auraSecondary = MidnightGlowSapphire,
    auraTertiary = MidnightGlowIndigo,
    ink = MidnightInk,
    inkSecondary = MidnightInkSecondary,
    inkMuted = MidnightInkMuted,
    cardFill = MidnightCardFill,
    cardFillStrong = MidnightCardFillStrong,
    cardFillSubtle = MidnightCardFillSubtle,
    borderHighlight = MidnightBorderHighlight,
    borderShadow = MidnightBorderShadow,
    bottomBarFill = Color(0xCC0C1726),
    scrimTint = Color(0x2E060D16),
)

private val PearlColorScheme = lightColorScheme(
    primary = AccentMedicineDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = AccentHealthInfoDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = AccentEverydayQaDeep,
    onTertiary = Color.White,
    background = PearlBase,
    onBackground = PearlInk,
    surface = PearlCardFillStrong,
    onSurface = PearlInk,
    surfaceVariant = Color(0xFFE8F1F8),
    onSurfaceVariant = PearlInkSecondary,
    error = ErrorCoralLight,
    onError = Color.White,
)

private val MidnightColorScheme = darkColorScheme(
    primary = AccentMedicine,
    onPrimary = Color(0xFF042F21),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = AccentHealthInfo,
    onSecondary = Color(0xFF042A3D),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = AccentEverydayQa,
    onTertiary = Color(0xFF141840),
    background = MidnightBase,
    onBackground = MidnightInk,
    surface = Color(0xFF0F1A2A),
    onSurface = MidnightInk,
    surfaceVariant = Color(0xFF162436),
    onSurfaceVariant = MidnightInkSecondary,
    error = ErrorCoral,
    onError = Color.White,
)

val HemiaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalHemiaGlass = staticCompositionLocalOf { PearlGlassPalette }
val LocalReducedMotion = staticCompositionLocalOf { false }

fun AssistantType.accentColor(): Color = when (this) {
    AssistantType.HEALTH_INFO -> AccentHealthInfo
    AssistantType.MEDICINE_REMINDER -> AccentMedicine
    AssistantType.WELLNESS_GUIDE -> AccentWellness
    AssistantType.EVERYDAY_QA -> AccentEverydayQa
}

/** High-contrast foreground tint for text/icons sitting over frosted glass cards. */
fun AssistantType.accessibleAccent(isDark: Boolean): Color = when (this) {
    AssistantType.HEALTH_INFO -> if (isDark) AccentHealthInfo else AccentHealthInfoDeep
    AssistantType.MEDICINE_REMINDER -> if (isDark) AccentMedicine else AccentMedicineDeep
    AssistantType.WELLNESS_GUIDE -> if (isDark) AccentWellness else AccentWellnessDeep
    AssistantType.EVERYDAY_QA -> if (isDark) AccentEverydayQa else AccentEverydayQaDeep
}

fun AssistantType.iconVector(): ImageVector = when (this) {
    AssistantType.HEALTH_INFO -> Icons.Rounded.HealthAndSafety
    AssistantType.MEDICINE_REMINDER -> Icons.Rounded.Medication
    AssistantType.WELLNESS_GUIDE -> Icons.Rounded.AutoAwesome
    AssistantType.EVERYDAY_QA -> Icons.Rounded.Forum
}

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

    val glassPalette = if (useDark) MidnightGlassPalette else PearlGlassPalette
    val colorScheme = if (useDark) MidnightColorScheme else PearlColorScheme
    val typography = buildHemiaTypography(fontScale.multiplier)

    CompositionLocalProvider(
        LocalHemiaGlass provides glassPalette,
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
