package com.northfield.clausecraft.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val StudioLightBackground = Color(0xFFFAF8FF)
val StudioLightSurfaceLow = Color(0xFFF3EFFD)
val StudioLightSurface = Color(0xFFEBE5FA)
val StudioLightSurfaceHigh = Color(0xFFE2DAF7)
val StudioLightOnSurface = Color(0xFF181426)
val StudioLightOnSurfaceVariant = Color(0xFF4B4362)

val StudioLightPrimary = Color(0xFF6D28D9)
val StudioLightOnPrimary = Color(0xFFFFFFFF)
val StudioLightPrimaryContainer = Color(0xFFEDE9FE)
val StudioLightOnPrimaryContainer = Color(0xFF2E1065)

val StudioLightSecondary = Color(0xFF059669)
val StudioLightOnSecondary = Color(0xFF021A12)
val StudioLightSecondaryContainer = Color(0xFFD1FAE5)
val StudioLightOnSecondaryContainer = Color(0xFF064E3B)

val StudioLightTertiary = Color(0xFFB45309)
val StudioLightOnTertiary = Color(0xFFFFFFFF)
val StudioLightTertiaryContainer = Color(0xFFFEF3C7)
val StudioLightOnTertiaryContainer = Color(0xFF78350F)

val StudioLightError = Color(0xFFB91C1C)
val StudioLightOnError = Color(0xFFFFFFFF)
val StudioLightErrorContainer = Color(0xFFFEE2E2)
val StudioLightOnErrorContainer = Color(0xFF7F1D1D)

val StudioDarkBackground = Color(0xFF121118)
val StudioDarkSurfaceLow = Color(0xFF1A1823)
val StudioDarkSurface = Color(0xFF221F2E)
val StudioDarkSurfaceHigh = Color(0xFF2C283B)
val StudioDarkOnSurface = Color(0xFFF4F1FF)
val StudioDarkOnSurfaceVariant = Color(0xFFC4BBD9)

val StudioDarkPrimary = Color(0xFFA78BFA)
val StudioDarkOnPrimary = Color(0xFF1E0B4B)
val StudioDarkPrimaryContainer = Color(0xFF4C1D95)
val StudioDarkOnPrimaryContainer = Color(0xFFEDE9FE)

val StudioDarkSecondary = Color(0xFF34D399)
val StudioDarkOnSecondary = Color(0xFF022C22)
val StudioDarkSecondaryContainer = Color(0xFF064E3B)
val StudioDarkOnSecondaryContainer = Color(0xFFD1FAE5)

val StudioDarkTertiary = Color(0xFFFBBF24)
val StudioDarkOnTertiary = Color(0xFF2E1900)
val StudioDarkTertiaryContainer = Color(0xFF78350F)
val StudioDarkOnTertiaryContainer = Color(0xFFFEF3C7)

val StudioDarkError = Color(0xFFFCA5A5)
val StudioDarkOnError = Color(0xFF450A0A)
val StudioDarkErrorContainer = Color(0xFF7F1D1D)
val StudioDarkOnErrorContainer = Color(0xFFFEE2E2)

val ClauseCraftLightColorScheme = lightColorScheme(
    primary = StudioLightPrimary,
    onPrimary = StudioLightOnPrimary,
    primaryContainer = StudioLightPrimaryContainer,
    onPrimaryContainer = StudioLightOnPrimaryContainer,
    secondary = StudioLightSecondary,
    onSecondary = StudioLightOnSecondary,
    secondaryContainer = StudioLightSecondaryContainer,
    onSecondaryContainer = StudioLightOnSecondaryContainer,
    tertiary = StudioLightTertiary,
    onTertiary = StudioLightOnTertiary,
    tertiaryContainer = StudioLightTertiaryContainer,
    onTertiaryContainer = StudioLightOnTertiaryContainer,
    error = StudioLightError,
    onError = StudioLightOnError,
    errorContainer = StudioLightErrorContainer,
    onErrorContainer = StudioLightOnErrorContainer,
    background = StudioLightBackground,
    onBackground = StudioLightOnSurface,
    surface = StudioLightBackground,
    onSurface = StudioLightOnSurface,
    surfaceVariant = StudioLightSurface,
    onSurfaceVariant = StudioLightOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = StudioLightSurfaceLow,
    surfaceContainer = StudioLightSurface,
    surfaceContainerHigh = StudioLightSurfaceHigh,
    outline = Color(0xFF7E7398),
    outlineVariant = Color(0xFFD7CEF0),
)

val ClauseCraftDarkColorScheme = darkColorScheme(
    primary = StudioDarkPrimary,
    onPrimary = StudioDarkOnPrimary,
    primaryContainer = StudioDarkPrimaryContainer,
    onPrimaryContainer = StudioDarkOnPrimaryContainer,
    secondary = StudioDarkSecondary,
    onSecondary = StudioDarkOnSecondary,
    secondaryContainer = StudioDarkSecondaryContainer,
    onSecondaryContainer = StudioDarkOnSecondaryContainer,
    tertiary = StudioDarkTertiary,
    onTertiary = StudioDarkOnTertiary,
    tertiaryContainer = StudioDarkTertiaryContainer,
    onTertiaryContainer = StudioDarkOnTertiaryContainer,
    error = StudioDarkError,
    onError = StudioDarkOnError,
    errorContainer = StudioDarkErrorContainer,
    onErrorContainer = StudioDarkOnErrorContainer,
    background = StudioDarkBackground,
    onBackground = StudioDarkOnSurface,
    surface = StudioDarkBackground,
    onSurface = StudioDarkOnSurface,
    surfaceVariant = StudioDarkSurface,
    onSurfaceVariant = StudioDarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0D0C12),
    surfaceContainerLow = StudioDarkSurfaceLow,
    surfaceContainer = StudioDarkSurface,
    surfaceContainerHigh = StudioDarkSurfaceHigh,
    outline = Color(0xFF968BB0),
    outlineVariant = Color(0xFF3D3652),
)
