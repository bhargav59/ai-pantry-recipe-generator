package com.pantrypal.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * PantryPal dark color scheme.
 * Uses a rich dark theme with green primary accent (food/freshness theme).
 */
private val PantryPalDarkColorScheme = darkColorScheme(
    primary = PantryGreen,
    onPrimary = DarkBackground,
    primaryContainer = GradientGreenStart,
    onPrimaryContainer = PantryGreenLight,
    secondary = PantryOrange,
    onSecondary = DarkBackground,
    secondaryContainer = GradientOrangeStart,
    onSecondaryContainer = PantryOrangeLight,
    tertiary = PantryAmber,
    onTertiary = DarkBackground,
    error = PantryRed,
    onError = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = TextTertiary,
    outlineVariant = DarkSurfaceElevated
)

/**
 * PantryPal Material3 theme.
 * Always uses dark mode for premium aesthetic.
 */
@Composable
fun PantryPalTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = PantryPalDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBackground.toArgb()
            window.navigationBarColor = DarkBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PantryPalTypography,
        content = content
    )
}
