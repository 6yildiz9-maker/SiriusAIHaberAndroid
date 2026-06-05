package com.example.siriusaihaber.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SiriusBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF24356F),
    onPrimaryContainer = Color(0xFFDDE5FF),
    inversePrimary = SiriusBlue,
    secondary = PremiumTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0D3F3B),
    onSecondaryContainer = Color(0xFFB7F1E8),
    tertiary = PremiumAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4A3410),
    onTertiaryContainer = Color(0xFFFFDDA2),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF1C2636),
    surfaceContainerHighest = Color(0xFF253044),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF5A1F28),
    onErrorContainer = Color(0xFFFFDADD),
    outline = DarkOutline,
    outlineVariant = Color(0xFF253044),
    scrim = Color.Black,
    inverseSurface = Color(0xFFE7ECF4),
    inverseOnSurface = Color(0xFF1B2433)
)

private val LightColorScheme = lightColorScheme(
    primary = SiriusBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E9FF),
    onPrimaryContainer = SiriusBlueDark,
    inversePrimary = SiriusBlueLight,
    secondary = PremiumTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F2EE),
    onSecondaryContainer = Color(0xFF063B36),
    tertiary = PremiumAmber,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE7BF),
    onTertiaryContainer = Color(0xFF402D06),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = Color(0xFFE9EDF5),
    surfaceContainerHighest = Color(0xFFE1E7F1),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDADD),
    onErrorContainer = Color(0xFF5B1119),
    outline = LightOutline,
    outlineVariant = Color(0xFFE1E7F1),
    scrim = Color.Black,
    inverseSurface = Color(0xFF252D3A),
    inverseOnSurface = Color(0xFFF4F7FB)
)

@Composable
fun SiriusHaberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SiriusTypography,
        content = content
    )
}

@Composable
fun SiriusAIHaberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    SiriusHaberTheme(darkTheme = darkTheme, dynamicColor = false, content = content)
}
