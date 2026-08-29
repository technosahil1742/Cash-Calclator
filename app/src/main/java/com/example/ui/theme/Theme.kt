package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldSecondary,
    onPrimary = Slate950,
    primaryContainer = EmeraldPrimaryDark,
    onPrimaryContainer = EmeraldTertiary,
    secondary = AmberAccent,
    onSecondary = Slate950,
    secondaryContainer = AmberAccentDark,
    onSecondaryContainer = AmberAccentLight,
    tertiary = TealAccent,
    background = Slate950,
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate300,
    outline = Slate700,
    error = RoseAccent,
    errorContainer = RoseContainer
)

private val EmeraldLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = EmeraldPrimaryDark,
    secondary = AmberAccentDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = TealAccent,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = RoseAccent
)

@Composable
fun CashCalculatorTheme(
    themePreference: String = "emerald", // "emerald", "dark", "light"
    content: @Composable () -> Unit
) {
    val colorScheme = when (themePreference) {
        "light" -> EmeraldLightColorScheme
        "dark" -> EmeraldDarkColorScheme.copy(
            surface = Slate900,
            background = Slate950,
            primary = EmeraldSecondary
        )
        else -> EmeraldDarkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            activity?.window?.let { window ->
                window.statusBarColor = Slate950.toArgb()
                window.navigationBarColor = Slate950.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
