package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ColorErrorSoft = androidx.compose.ui.graphics.Color(0xFFFCA5A5)

private val MuezzinDarkColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = NightCanvas,
    primaryContainer = BrassGoldContainer,
    onPrimaryContainer = BrassGoldLight,
    secondary = CrescentTeal,
    onSecondary = NightCanvas,
    secondaryContainer = CrescentTealContainer,
    onSecondaryContainer = CrescentTeal,
    tertiary = WinterSky,
    onTertiary = NightCanvas,
    tertiaryContainer = WinterSkyContainer,
    onTertiaryContainer = WinterSky,
    background = NightCanvas,
    onBackground = PearlText,
    surface = NightSurface,
    onSurface = PearlText,
    surfaceVariant = NightCard,
    onSurfaceVariant = SoftSlateText,
    surfaceContainerHigh = NightCardElevated,
    outline = NightBorder,
    outlineVariant = NightBorder,
    error = AlertCrimson,
    onError = PearlText,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = ColorErrorSoft
)

@Composable
fun MuezzinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MuezzinDarkColorScheme,
        typography = MuezzinTypography,
        content = content
    )
}
