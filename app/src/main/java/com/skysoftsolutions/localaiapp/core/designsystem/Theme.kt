package com.skysoftsolutions.localaiapp.core.designsystem

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

object DevotionalSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

val DevotionalShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val LightColorScheme = lightColorScheme(
    primary = DevotionalPalette.PrimaryRose,
    onPrimary = Color.White,
    primaryContainer = DevotionalPalette.LotusPinkSoft,
    onPrimaryContainer = DevotionalPalette.PrimaryText,
    secondary = DevotionalPalette.DivineGold,
    onSecondary = DevotionalPalette.PrimaryText,
    secondaryContainer = DevotionalPalette.WarmCreamCard,
    onSecondaryContainer = DevotionalPalette.PrimaryText,
    tertiary = DevotionalPalette.DeepPurple,
    onTertiary = Color.White,
    background = DevotionalPalette.SoftCream,
    onBackground = DevotionalPalette.PrimaryText,
    surface = DevotionalPalette.WarmCreamCard,
    onSurface = DevotionalPalette.PrimaryText,
    surfaceVariant = DevotionalPalette.LotusPinkSoft,
    onSurfaceVariant = DevotionalPalette.SecondaryText,
    outline = DevotionalPalette.WarmCreamBorder,
    error = DevotionalPalette.ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DevotionalPalette.LotusPink,
    onPrimary = DevotionalPalette.DeepPurpleDark,
    primaryContainer = DevotionalPalette.PrimaryRose,
    onPrimaryContainer = DevotionalPalette.SoftCream,
    secondary = DevotionalPalette.DivineGold,
    onSecondary = DevotionalPalette.DeepPurpleDark,
    secondaryContainer = DevotionalPalette.DarkCardElevated,
    onSecondaryContainer = DevotionalPalette.SoftCream,
    tertiary = DevotionalPalette.MagentaAccent,
    onTertiary = Color.White,
    background = DevotionalPalette.DarkBackground,
    onBackground = DevotionalPalette.DarkTextPrimary,
    surface = DevotionalPalette.DarkCard,
    onSurface = DevotionalPalette.DarkTextPrimary,
    surfaceVariant = DevotionalPalette.DarkCardElevated,
    onSurfaceVariant = DevotionalPalette.DarkTextSecondary,
    outline = DevotionalPalette.DarkCardBorder,
    error = Color(0xFFFF8A80),
    onError = DevotionalPalette.DeepPurpleDark
)

@Composable
fun RadheRadheTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkStatusBarIcons: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val devotionalColors = if (isDark) DarkDevotionalColors else LightDevotionalColors
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = darkStatusBarIcons && !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalDevotionalColors provides devotionalColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DevotionalTypography,
            shapes = DevotionalShapes,
            content = content
        )
    }
}

object RadheTheme {
    val colors: DevotionalColors
        @Composable
        get() = LocalDevotionalColors.current
}
