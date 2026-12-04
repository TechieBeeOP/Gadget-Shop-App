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

// Day Mode: Emerald Green & Crisp White (Matching Reference Design)
private val LightColorScheme = lightColorScheme(
    primary = EkGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = EkGreenContainer,
    onPrimaryContainer = EkGreenDark,
    secondary = EkGreenDark,
    onSecondary = Color.White,
    secondaryContainer = EkGreenSurface,
    onSecondaryContainer = EkGreenDark,
    tertiary = BrandOrange,
    onTertiary = Color.White,
    background = Color(0xFFF3F4F6),
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    outlineVariant = DividerLight,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

// Night Mode: Emerald Green & Charcoal Slate
private val DarkColorScheme = darkColorScheme(
    primary = EkGreenLight,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = EkGreenMint,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF042F2E),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = BrandOrangeGlow,
    onTertiary = Color.Black,
    background = DarkBackgroundOled,
    onBackground = Color(0xFFF9FAFB),
    surface = DarkSurfaceCharcoal,
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = DarkBorder,
    outlineVariant = Color(0xFF22222A),
    error = Color(0xFFEF4444),
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFCA5A5)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
