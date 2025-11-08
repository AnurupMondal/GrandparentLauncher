package com.family.grandparentlauncher.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Material 2 Color Schemes - Updated to use calming Teal & warm Amber
private val DarkColorScheme = darkColorScheme(
    primary = Teal300,           // Material 2 Teal 300 - calming teal for dark
    onPrimary = Grey900,         // Dark text on light teal
    primaryContainer = Teal700,  // Material 2 Teal 700 - darker teal container
    onPrimaryContainer = Teal100,// Material 2 Teal 100 - light text on dark teal

    secondary = Amber300,        // Material 2 Amber 300 - warm amber for dark
    onSecondary = Grey900,       // Dark text on light amber
    secondaryContainer = Amber700,// Material 2 Amber 700 - darker amber container
    onSecondaryContainer = Amber100,// Material 2 Amber 100 - light text on dark amber

    tertiary = Teal200,          // Material 2 Teal 200 - light teal for tertiary
    onTertiary = Grey900,        // Dark text on light teal tertiary
    tertiaryContainer = Teal600, // Material 2 Teal 600 - medium teal container
    onTertiaryContainer = Teal100,// Material 2 Teal 100 - light text on medium teal

    error = Red400,              // Material 2 Red 400 - visible red for dark
    onError = Grey900,           // Dark text on light error
    errorContainer = Red700,     // Material 2 Red 700 - dark error container
    onErrorContainer = Red100,   // Material 2 Red 100 - light text on dark error

    background = Grey900,        // Material 2 Grey 900 - deep, restful dark
    onBackground = Grey100,      // Material 2 Grey 100 - light text on dark
    surface = Grey800,           // Material 2 Grey 800 - elevated dark surface
    onSurface = Grey200,         // Material 2 Grey 200 - better contrast on dark surface
    surfaceVariant = Grey700,    // Material 2 Grey 700 - variant dark surface
    onSurfaceVariant = Grey300,  // Material 2 Grey 300 - text on variant surface

    outline = Grey400,           // Material 2 Grey 400 for outlines
    outlineVariant = Grey600,    // Material 2 Grey 600 for outline variants

    scrim = Color.Black.copy(alpha = 0.32f),
    surfaceTint = Teal300
)

private val LightColorScheme = lightColorScheme(
    primary = Teal500,           // Material 2 Teal 500 - calming, professional
    onPrimary = Color.White,     // White text on teal primary
    primaryContainer = Teal100,  // Material 2 Teal 100 - light teal container
    onPrimaryContainer = Teal900,// Material 2 Teal 900 - dark text on light teal

    secondary = Amber400,        // Material 2 Amber 400 - warm, friendly
    onSecondary = Grey900,       // Dark text on light amber
    secondaryContainer = Amber100,// Material 2 Amber 100 - light amber container
    onSecondaryContainer = Amber900,// Material 2 Amber 900 - dark text on light amber

    tertiary = Teal700,          // Material 2 Teal 700 for tertiary
    onTertiary = Color.White,    // White text on darker teal
    tertiaryContainer = Teal200, // Material 2 Teal 200 - medium teal container
    onTertiaryContainer = Teal800,// Material 2 Teal 800 - text on medium teal

    error = Red500,              // Material 2 Red 500 - standard error
    onError = Color.White,       // White text on error
    errorContainer = Red100,     // Material 2 Red 100 - light error container
    onErrorContainer = Red900,   // Material 2 Red 900 - dark text on light error

    background = Grey50,         // Material 2 Grey 50 - very soft background
    onBackground = Grey900,      // Material 2 Grey 900 - high contrast text
    surface = Grey100,           // Material 2 Grey 100 - subtle surface elevation
    onSurface = Grey900,         // Material 2 Grey 900 - high contrast surface text
    surfaceVariant = Grey200,    // Material 2 Grey 200 - variant surface
    onSurfaceVariant = Grey700,  // Material 2 Grey 700 - text on variant surface

    outline = Grey500,           // Material 2 Grey 500 for outlines
    outlineVariant = Grey300,    // Material 2 Grey 300 for outline variants

    scrim = Color.Black.copy(alpha = 0.32f),
    surfaceTint = Teal500
)

@Composable
fun GrandparentLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

