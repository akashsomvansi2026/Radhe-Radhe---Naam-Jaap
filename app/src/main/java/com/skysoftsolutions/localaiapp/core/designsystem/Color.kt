package com.skysoftsolutions.localaiapp.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object DevotionalPalette {
    val DeepPurple = Color(0xFF310B45)
    val DeepPurpleDark = Color(0xFF1C0529)
    val DeepPurpleContainer = Color(0xFF471261)
    val PrimaryRose = Color(0xFF920B64)
    val MagentaAccent = Color(0xFFC21875)
    val DivineGold = Color(0xFFFFC65C)
    val DivineGoldDark = Color(0xFFD99526)
    val DivineGoldLight = Color(0xFFFFE5A8)
    val SoftCream = Color(0xFFFFF4E5)
    val WarmCreamCard = Color(0xFFFFF9F0)
    val WarmCreamBorder = Color(0xFFF0D8B8)
    val LotusPink = Color(0xFFF8C7D8)
    val LotusPinkSoft = Color(0xFFFDF0F5)
    val PrimaryText = Color(0xFF320B32)
    val SecondaryText = Color(0xFF6B3E68)
    val MutedText = Color(0xFF8C6389)
    val SuccessGreen = Color(0xFF2E7D32)
    val SuccessGreenSoft = Color(0xFFE8F5E9)
    val ErrorRed = Color(0xFFC62828)

    // Dark Mode Devotional Surfaces
    val DarkBackground = Color(0xFF160521)
    val DarkSurface = Color(0xFF220933)
    val DarkCard = Color(0xFF2D0E42)
    val DarkCardElevated = Color(0xFF3A1354)
    val DarkCardBorder = Color(0xFF5D2A73)
    val DarkTextPrimary = Color(0xFFFFF4E5)
    val DarkTextSecondary = Color(0xFFE7BFD1)
}

@Immutable
data class DevotionalColors(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentRose: Color,
    val accentMagenta: Color,
    val gold: Color,
    val goldSoft: Color,
    val lotusPink: Color,
    val deepPurple: Color,
    val navBarContainer: Color,
    val navBarSelectedPill: Color,
    val heroGradient: Brush,
    val buttonGradient: Brush,
    val goldButtonGradient: Brush,
    val screenGradient: Brush
)

val LightDevotionalColors = DevotionalColors(
    isDark = false,
    background = DevotionalPalette.SoftCream,
    cardSurface = DevotionalPalette.WarmCreamCard,
    cardElevated = Color(0xFFFFFFFF),
    cardBorder = DevotionalPalette.WarmCreamBorder,
    textPrimary = DevotionalPalette.PrimaryText,
    textSecondary = DevotionalPalette.SecondaryText,
    accentRose = DevotionalPalette.PrimaryRose,
    accentMagenta = DevotionalPalette.MagentaAccent,
    gold = DevotionalPalette.DivineGold,
    goldSoft = DevotionalPalette.DivineGoldLight,
    lotusPink = DevotionalPalette.LotusPink,
    deepPurple = DevotionalPalette.DeepPurple,
    navBarContainer = DevotionalPalette.DeepPurple,
    navBarSelectedPill = DevotionalPalette.PrimaryRose,
    heroGradient = Brush.verticalGradient(
        colors = listOf(
            DevotionalPalette.DeepPurple,
            Color(0xFF640A54),
            DevotionalPalette.PrimaryRose
        )
    ),
    buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            DevotionalPalette.DeepPurple,
            DevotionalPalette.PrimaryRose,
            DevotionalPalette.MagentaAccent
        )
    ),
    goldButtonGradient = Brush.horizontalGradient(
        colors = listOf(
            DevotionalPalette.DivineGoldLight,
            DevotionalPalette.DivineGold,
            DevotionalPalette.DivineGoldDark
        )
    ),
    screenGradient = Brush.verticalGradient(
        colors = listOf(
            DevotionalPalette.DeepPurple,
            DevotionalPalette.PrimaryRose,
            DevotionalPalette.LotusPink,
            DevotionalPalette.SoftCream
        )
    )
)

val DarkDevotionalColors = DevotionalColors(
    isDark = true,
    background = DevotionalPalette.DarkBackground,
    cardSurface = DevotionalPalette.DarkCard,
    cardElevated = DevotionalPalette.DarkCardElevated,
    cardBorder = DevotionalPalette.DarkCardBorder,
    textPrimary = DevotionalPalette.DarkTextPrimary,
    textSecondary = DevotionalPalette.DarkTextSecondary,
    accentRose = Color(0xFFD84B9B),
    accentMagenta = DevotionalPalette.MagentaAccent,
    gold = DevotionalPalette.DivineGold,
    goldSoft = Color(0xFF4A3410),
    lotusPink = DevotionalPalette.LotusPink,
    deepPurple = DevotionalPalette.DeepPurple,
    navBarContainer = Color(0xFF14041E),
    navBarSelectedPill = DevotionalPalette.PrimaryRose,
    heroGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A0429),
            DevotionalPalette.DeepPurple,
            Color(0xFF6B0A4C)
        )
    ),
    buttonGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF4A1063),
            DevotionalPalette.PrimaryRose,
            DevotionalPalette.MagentaAccent
        )
    ),
    goldButtonGradient = Brush.horizontalGradient(
        colors = listOf(
            DevotionalPalette.DivineGoldLight,
            DevotionalPalette.DivineGold,
            DevotionalPalette.DivineGoldDark
        )
    ),
    screenGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF14031E),
            DevotionalPalette.DeepPurple,
            Color(0xFF3E104E),
            DevotionalPalette.DarkBackground
        )
    )
)

val LocalDevotionalColors = staticCompositionLocalOf { LightDevotionalColors }
