package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SukoonDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianVoid,
    primaryContainer = Color(0xFF2B2214),
    onPrimaryContainer = ChampagneGold,
    secondary = CeladonTeal,
    onSecondary = ObsidianVoid,
    secondaryContainer = Color(0xFF102A2D),
    onSecondaryContainer = CeladonTeal,
    tertiary = VermilionKoi,
    onTertiary = MoonIvory,
    background = ObsidianVoid,
    onBackground = MoonIvory,
    surface = ObsidianSurface,
    onSurface = MoonIvory,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistSilver,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF212C3F),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1C2535),
    error = RoseError,
    onError = ObsidianVoid
)

private val SukoonLightColorScheme = lightColorScheme(
    primary = BronzePrimary,
    onPrimary = AlabasterSurface,
    primaryContainer = Color(0xFFF0E2C8),
    onPrimaryContainer = Color(0xFF4A320C),
    secondary = DeepTealSecondary,
    onSecondary = AlabasterSurface,
    secondaryContainer = Color(0xFFCDE9E7),
    onSecondaryContainer = Color(0xFF0A3A37),
    tertiary = VermilionKoi,
    onTertiary = AlabasterSurface,
    background = AlabasterBg,
    onBackground = InkCharcoal,
    surface = AlabasterSurface,
    onSurface = InkCharcoal,
    surfaceVariant = AlabasterCard,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = AlabasterSurface,
    surfaceContainer = AlabasterCard,
    surfaceContainerHigh = Color(0xFFE5DFD4),
    surfaceContainerHighest = Color(0xFFDBD3C6),
    outline = AlabasterBorder,
    outlineVariant = Color(0xFFE2DBCE),
    error = Color(0xFFB83232),
    onError = Color.White
)

val SukoonShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SukoonTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SukoonDarkColorScheme else SukoonLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SukoonTypography,
        shapes = SukoonShapes,
        content = content
    )
}
