package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BreezyColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color(0xFF160E2A),
    primaryContainer = RoyalViolet,
    onPrimaryContainer = ChromeWhite,
    secondary = HoloCyan,
    onSecondary = Color(0xFF0A1E24),
    secondaryContainer = Color(0xFF153E54),
    onSecondaryContainer = Color(0xFFCFFBFF),
    tertiary = SunsetOrange,
    onTertiary = Color(0xFF281204),
    tertiaryContainer = Color(0xFF5A2A10),
    onTertiaryContainer = Color(0xFFFFE5CE),
    background = VoidCharcoal,
    onBackground = ChromeWhite,
    surface = CharcoalSurface,
    onSurface = ChromeWhite,
    surfaceVariant = GlassPlum,
    onSurfaceVariant = MutedLavender,
    surfaceContainerLowest = Color(0xFF171228),
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = GlassPlum,
    surfaceContainerHigh = IlluminatedDeck,
    surfaceContainerHighest = BrightIrisCard,
    outline = HairlineGlow,
    outlineVariant = Color(0xFF473775),
    error = StatusRejected,
    onError = Color(0xFF2A050C),
    errorContainer = Color(0xFF5A1525),
    onErrorContainer = Color(0xFFFFD9E0)
)

val BreezyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BreezyWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BreezyColorScheme,
        typography = BreezyTypography,
        shapes = BreezyShapes,
        content = content
    )
}
