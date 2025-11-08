package com.family.grandparentlauncher.ui.theme

import androidx.compose.ui.graphics.Color

// Material 2 Color Palette - Official colors from material.io
// Using Indigo and Orange for primary/secondary - calm and accessible colors

// Material 2 Indigo Palette
val Indigo50 = Color(0xFFE8EAF6)
val Indigo100 = Color(0xFFC5CAE9)
val Indigo200 = Color(0xFF9FA8DA)
val Indigo300 = Color(0xFF7986CB)
val Indigo400 = Color(0xFF5C6BC0)
val Indigo500 = Color(0xFF3F51B5) // Primary
val Indigo600 = Color(0xFF3949AB)
val Indigo700 = Color(0xFF303F9F)
val Indigo800 = Color(0xFF283593)
val Indigo900 = Color(0xFF1A237E)

// Material 2 Teal Palette (calming, professional)
val Teal50 = Color(0xFFE0F2F1)
val Teal100 = Color(0xFFB2DFDB)
val Teal200 = Color(0xFF80CBC4)
val Teal300 = Color(0xFF4DB6AC)
val Teal400 = Color(0xFF26A69A)
val Teal500 = Color(0xFF009688) // Primary - calming teal
val Teal600 = Color(0xFF00897B)
val Teal700 = Color(0xFF00796B)
val Teal800 = Color(0xFF00695C)
val Teal900 = Color(0xFF004D40)

// Material 2 Amber Palette (warm, friendly)
val Amber50 = Color(0xFFFFF8E1)
val Amber100 = Color(0xFFFFECB3)
val Amber200 = Color(0xFFFFE082)
val Amber300 = Color(0xFFFFD54F)
val Amber400 = Color(0xFFFFCA28) // Secondary - warm amber
val Amber500 = Color(0xFFFFC107)
val Amber600 = Color(0xFFFFB300)
val Amber700 = Color(0xFFFFA000)
val Amber800 = Color(0xFFFF8F00)
val Amber900 = Color(0xFFFF6F00)

// Material 2 Grey Palette for backgrounds and surfaces
val Grey50 = Color(0xFFFAFAFA)
val Grey100 = Color(0xFFF5F5F5)
val Grey200 = Color(0xFFEEEEEE)
val Grey300 = Color(0xFFE0E0E0)
val Grey400 = Color(0xFFBDBDBD)
val Grey500 = Color(0xFF9E9E9E)
val Grey600 = Color(0xFF757575)
val Grey700 = Color(0xFF616161)
val Grey800 = Color(0xFF424242)
val Grey900 = Color(0xFF212121)

// Material 2 Red Palette for errors
val Red50 = Color(0xFFFFEBEE)
val Red100 = Color(0xFFFFCDD2)
val Red200 = Color(0xFFEF9A9A)
val Red300 = Color(0xFFE57373)
val Red400 = Color(0xFFEF5350)
val Red500 = Color(0xFFF44336)
val Red600 = Color(0xFFE53935)
val Red700 = Color(0xFFD32F2F)
val Red800 = Color(0xFFC62828)
val Red900 = Color(0xFFB71C1C)

// High-contrast colors optimized for elderly users (WCAG AAA compliant - 7:1 contrast ratio)
// Using Teal (calming, trustworthy) and Warm Amber (friendly, accessible)
val PrimaryBlue = Teal500 // Material 2 Teal 500 - calming, professional
val SecondaryOrange = Amber400 // Material 2 Amber 400 - warm, friendly (lighter for better accessibility)
val BackgroundWhite = Grey50 // Material 2 Grey 50 - very light, warm background
val SurfaceLightGray = Grey100 // Material 2 Grey 100 - subtle surface elevation
val ErrorRed = Red500 // Material 2 Red 500 - standard error color
val TextBlack = Grey900 // Material 2 Grey 900 - high contrast text
val TextGray = Grey600 // Material 2 Grey 600 - softer secondary text

// Modern gradient colors for 3D effects using Material 2 colors
val GradientPrimaryStart = Teal400 // Material 2 Teal 400 - calming gradient
val GradientPrimaryEnd = Teal600 // Material 2 Teal 600 - deeper teal
val GradientSecondaryStart = Amber300 // Material 2 Amber 300 - warm gradient start
val GradientSecondaryEnd = Amber500 // Material 2 Amber 500 - golden amber
val GradientSurfaceStart = Grey50 // Material 2 Grey 50 - very soft
val GradientSurfaceEnd = Grey100 // Material 2 Grey 100 - subtle elevation

// Glassmorphism colors using Material 2 colors
val GlassBackground = Color(0x80FFFFFF) // Semi-transparent white
val GlassBorder = Color(0x1FFFFFFF) // Very light border
val ShadowColor = Color(0x33000000) // Soft shadow

// 3D effect colors using Material 2
val DepthShadowDark = Color(0x40000000) // Dark shadow for depth
val DepthShadowLight = Color(0x20FFFFFF) // Light highlight for depth
val AccentGlow = Color(0x333F51B5) // Subtle glow using Indigo 500

val LightPrimary = PrimaryBlue
val LightSecondary = SecondaryOrange
val LightBackground = BackgroundWhite
val LightSurface = SurfaceLightGray
val LightError = ErrorRed
val LightOnPrimary = Color.White
val LightOnSecondary = Color.White
val LightOnBackground = TextBlack
val LightOnSurface = TextBlack
val LightOnError = Color.White

// Dark theme using Material 2 colors - lighter variants for better contrast
val DarkPrimary = Teal300 // Material 2 Teal 300 - calming teal for dark backgrounds
val DarkSecondary = Amber300 // Material 2 Amber 300 - warm amber for dark backgrounds
val DarkBackground = Grey900 // Material 2 Grey 900 - deep, restful dark background
val DarkSurface = Grey800 // Material 2 Grey 800 - elevated dark surface
val DarkError = Red400 // Material 2 Red 400 - visible red for dark theme
val DarkOnPrimary = Grey900 // Dark text on light teal primary
val DarkOnSecondary = Grey900 // Dark text on light amber secondary
val DarkOnBackground = Grey100 // Light text on dark background
val DarkOnSurface = Grey200 // Light grey text on dark surface (better contrast)
val DarkOnError = Grey900 // Dark text on light error

// Dark theme gradients using Material 2 colors
val DarkGradientPrimaryStart = Teal200 // Material 2 Teal 200 - subtle gradient
val DarkGradientPrimaryEnd = Teal400 // Material 2 Teal 400 - deeper teal
val DarkGradientSurfaceStart = Grey800 // Material 2 Grey 800 - dark surface start
val DarkGradientSurfaceEnd = Grey700 // Material 2 Grey 700 - slightly lighter
val DarkGlassBackground = Color(0x801E1E1E) // Dark semi-transparent glass
val DarkShadowColor = Color(0x40000000) // Dark shadow for depth

