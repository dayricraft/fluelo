package com.aibuddy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Dark Palette (Default)
val BackgroundDark = Color(0xFF09090B)
val SurfaceDark = Color(0xFF17171B)
val SurfaceCardDark = Color(0xFF222227)
val TextPrimaryDark = Color(0xFFF4F4F6)
val TextSecondaryDark = Color(0xFF8E8E93)

// Light Palette
val BackgroundLight = Color(0xFFF6F7F9)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceCardLight = Color(0xFFF0F1F5)
val TextPrimaryLight = Color(0xFF111113)
val TextSecondaryLight = Color(0xFF686870)

// Brand Accents
val NeonLime = Color(0xFFC8F53B)
val NeonLimeLightInk = Color(0xFF4D6900) // WCAG AA 6.29:1 on light surface
val SoftPurple = Color(0xFFC9B6FF)
val SoftPurpleLightInk = Color(0xFF6E44D9) // WCAG AA 6.01:1 on light surface
val SoftPink = Color(0xFFFFC8E2)

// Opsi 2: 3-Stop Pastel Chromatic Palette (Soft Lavender -> Cool Mint -> Soft Lime)
val ChromaticLavender = Color(0xFFD4C4FF)
val ChromaticMint = Color(0xFFBCEAD5)
val ChromaticLime = Color(0xFFD8F76C)

val FlueloChromaticBrush: Brush = Brush.horizontalGradient(
    colors = listOf(ChromaticLavender, ChromaticMint, ChromaticLime)
)

val FlueloChromaticVerticalBrush: Brush = Brush.verticalGradient(
    colors = listOf(ChromaticLavender, ChromaticMint, ChromaticLime)
)

val FlueloChromaticSurfaceWash: Brush = Brush.horizontalGradient(
    colors = listOf(
        ChromaticLavender.copy(alpha = 0.16f),
        ChromaticMint.copy(alpha = 0.11f),
        ChromaticLime.copy(alpha = 0.15f)
    )
)

val FlueloChromaticBorderBrush: Brush = Brush.horizontalGradient(
    colors = listOf(
        ChromaticLavender.copy(alpha = 0.50f),
        ChromaticMint.copy(alpha = 0.38f),
        ChromaticLime.copy(alpha = 0.50f)
    )
)

val FlueloNavPillBrush: Brush = Brush.horizontalGradient(
    colors = listOf(
        ChromaticLavender.copy(alpha = 0.24f),
        ChromaticMint.copy(alpha = 0.18f),
        ChromaticLime.copy(alpha = 0.22f)
    )
)

@Composable
fun accentLimeInk(): Color {
    return if (MaterialTheme.colorScheme.background.luminance() < 0.5f) NeonLime else NeonLimeLightInk
}

@Composable
fun accentPurpleInk(): Color {
    return if (MaterialTheme.colorScheme.background.luminance() < 0.5f) SoftPurple else SoftPurpleLightInk
}

// Flashcard Accent Candidates (New)
val ElectricBlue = Color(0xFF5B8CFF)
val SkyCyan = Color(0xFF67D8FF)
val FreshMint = Color(0xFF8CF0C7)
val AquaTeal = Color(0xFF51DFC7)
val Peach = Color(0xFFFFC3A5)
val SoftCoral = Color(0xFFFF938F)
val ButterYellow = Color(0xFFFFE58A)
val Tangerine = Color(0xFFFFAE70)
val VividViolet = Color(0xFF9D79FF)

// Flashcard Color Palette for dynamic card backgrounds
val FlashcardColorPalette = listOf(
    ElectricBlue,
    VividViolet,
    SkyCyan,
    AquaTeal,
    FreshMint,
    NeonLime,
    ButterYellow,
    Tangerine,
    Peach,
    SoftCoral,
    SoftPurple,
    SoftPink
)

// Functional Status Colors
val ErrorRed = Color(0xFFFF5252)
val WarningAmber = Color(0xFFFFB74D)
val SuccessGreen = Color(0xFF4CAF50)

// Backward compatibility aliases
val SurfaceCard = SurfaceCardDark
val TextPrimary = TextPrimaryDark
val TextSecondary = TextSecondaryDark

