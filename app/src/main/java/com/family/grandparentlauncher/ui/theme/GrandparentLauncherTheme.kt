package com.family.grandparentlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Material 2 Color Schemes - Official Material Design 2018 colors
// Using Material 2 color palettes from material.io
private val LightColors = lightColorScheme(
    primary = Teal500,            // Material 2 Teal 500 - calming, professional
    onPrimary = Color.White,      // White text on teal primary
    primaryContainer = Teal100,   // Material 2 Teal 100 - light teal container
    onPrimaryContainer = Teal900, // Material 2 Teal 900 - dark text on light teal

    secondary = Amber400,         // Material 2 Amber 400 - warm, friendly
    onSecondary = Grey900,        // Dark text on light amber
    secondaryContainer = Amber100,// Material 2 Amber 100 - light amber container
    onSecondaryContainer = Amber900,// Material 2 Amber 900 - dark text on light amber

    tertiary = Teal700,           // Material 2 Teal 700 for tertiary
    onTertiary = Color.White,     // White text on darker teal
    tertiaryContainer = Teal200,  // Material 2 Teal 200 - medium teal container
    onTertiaryContainer = Teal800,// Material 2 Teal 800 - text on medium teal

    error = Red600,               // Material 2 Red 600
    onError = Color.White,        // White text on error
    errorContainer = Red100,      // Material 2 Red 100
    onErrorContainer = Red900,    // Material 2 Red 900

    background = Grey50,          // Material 2 Grey 50
    onBackground = Grey900,       // Material 2 Grey 900
    surface = Grey100,            // Material 2 Grey 100
    onSurface = Grey900,          // Material 2 Grey 900
    surfaceVariant = Grey200,     // Material 2 Grey 200
    onSurfaceVariant = Grey700,   // Material 2 Grey 700

    outline = Grey500,            // Material 2 Grey 500 for outlines
    outlineVariant = Grey300,     // Material 2 Grey 300 for outline variants

    scrim = Color.Black.copy(alpha = 0.32f), // Standard scrim
    surfaceTint = Teal500         // Teal tint for surfaces
)

private val DarkColors = darkColorScheme(
    primary = Teal300,           // Material 2 Teal 300 - lighter teal for dark
    onPrimary = Grey900,         // Dark text on light teal
    primaryContainer = Teal700,  // Material 2 Teal 700 - darker teal container
    onPrimaryContainer = Teal100,// Material 2 Teal 100 - light text on dark teal

    secondary = Amber300,        // Material 2 Amber 300 - lighter amber for dark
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

    scrim = Color.Black.copy(alpha = 0.32f), // Standard scrim
    surfaceTint = Teal300        // Lighter teal tint for dark surfaces
)

@Composable
fun GrandparentLauncherTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
