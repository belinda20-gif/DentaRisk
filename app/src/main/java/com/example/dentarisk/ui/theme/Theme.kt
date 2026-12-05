package com.example.dentarisk.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueLight,
    onPrimary = MedicalNavyDark,
    primaryContainer = MedicalNavyCard,
    onPrimaryContainer = SurfaceWhite,
    secondary = TealAccentLight,
    onSecondary = MedicalNavyDark,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = TealAccentLight,
    tertiary = TealAccent,
    background = MedicalNavyDark,
    onBackground = SurfaceWhite,
    surface = MedicalNavyCard,
    onSurface = SurfaceWhite,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = TextMutedDark,
    outline = Color(0xFF475569)
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = PrimaryBlueDark,
    secondary = TealAccent,
    onSecondary = SurfaceWhite,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF0E7490),
    tertiary = PrimaryBlueDark,
    background = IceBackground,
    onBackground = TextPrimaryDark,
    surface = SurfaceWhite,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceCardLight,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderLight
)

@Composable
fun DentaRiskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            activity?.window?.let { window ->
                window.statusBarColor = if (darkTheme) MedicalNavyHeader.toArgb() else PrimaryBlueDark.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}