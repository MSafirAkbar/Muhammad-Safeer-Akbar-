package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ElegantDarkColorScheme = darkColorScheme(
    primary = LavenderPrimary,
    onPrimary = LavenderOnPrimary,
    primaryContainer = LavenderContainer,
    onPrimaryContainer = LavenderOnContainer,
    secondary = PurpleSecondary,
    onSecondary = PurpleOnSecondary,
    secondaryContainer = PurpleContainer,
    onSecondaryContainer = PurpleOnContainer,
    tertiary = JodGoldAccent,
    onTertiary = LavenderOnPrimary,
    background = ElegantDarkBackground,
    onBackground = ElegantDarkOnSurface,
    surface = ElegantDarkBackground,
    onSurface = ElegantDarkOnSurface,
    surfaceVariant = ElegantDarkSurface,
    onSurfaceVariant = ElegantDarkOnSurfaceVariant,
    surfaceContainer = ElegantDarkSurface,
    surfaceContainerHigh = ElegantDarkSurfaceElevated,
    surfaceContainerLowest = ElegantDarkBackground,
    outline = ElegantDarkOutline,
    outlineVariant = ElegantDarkOutline.copy(alpha = 0.5f)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Defaulting to Elegant Dark
    content: @Composable () -> Unit
) {
    val colorScheme = ElegantDarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = ElegantDarkBackground.toArgb()
            window.navigationBarColor = ElegantDarkBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
