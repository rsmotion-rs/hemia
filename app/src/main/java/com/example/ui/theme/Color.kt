package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Mode — Warm Editorial Calm (Ivory Paper & Botanical Teal)
val IvoryBase = Color(0xFFF7F5F0)
val IvorySurface = Color(0xFFFFFFFF)
val IvorySurfaceSubtle = Color(0xFFEFECE4)
val IvoryBorder = Color(0xFFE3DED2)
val IvoryBorderStrong = Color(0xFFCEC7B8)
val IvoryInk = Color(0xFF1A2421)
val IvoryInkSecondary = Color(0xFF4F5D59)
val IvoryInkMuted = Color(0xFF6A7874)

// Dark Mode — Deep Botanical Slate (Matte Pine Charcoal)
val SlateBase = Color(0xFF101715)
val SlateSurface = Color(0xFF18221F)
val SlateSurfaceSubtle = Color(0xFF212E2A)
val SlateBorder = Color(0xFF2B3A35)
val SlateBorderStrong = Color(0xFF3C5049)
val SlateInk = Color(0xFFF2F5F3)
val SlateInkSecondary = Color(0xFFB5C3BF)
val SlateInkMuted = Color(0xFF8B9C97)

// Brand & Semantic Accents (High-contrast, calm clinical warmth)
val BrandTeal = Color(0xFF0F6A5B)
val BrandTealLight = Color(0xFF5AC8B3)
val BrandTealContainer = Color(0xFFD9F0EA)
val BrandTealOnContainer = Color(0xFF083D34)
val BrandTealDarkContainer = Color(0xFF134038)
val BrandTealDarkOnContainer = Color(0xFFC5F1E8)

val AccentAmber = Color(0xFFB86B27)
val AccentAmberLight = Color(0xFFF0A868)
val AccentAmberContainer = Color(0xFFFAEBDD)
val AccentAmberDarkContainer = Color(0xFF422810)

val AccentSlateBlue = Color(0xFF2F5D8C)
val AccentSlateBlueLight = Color(0xFF7DB0E0)

// Keep legacy semantic aliases pointing to the new cohesive palette
val AccentHealthInfo = AccentSlateBlueLight
val AccentHealthInfoDeep = AccentSlateBlue

val AccentMedicine = BrandTealLight
val AccentMedicineDeep = BrandTeal

val AccentWellness = AccentAmberLight
val AccentWellnessDeep = AccentAmber

val AccentEverydayQa = BrandTealLight
val AccentEverydayQaDeep = BrandTeal

val ErrorCoral = Color(0xFFEF6A62)
val ErrorCoralLight = Color(0xFFB42318)
