package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SpeedforceDarkColorScheme = darkColorScheme(
    primary = FlashCrimson,
    onPrimary = TextPrimary,
    primaryContainer = FlashCrimsonDark,
    onPrimaryContainer = TextPrimary,
    secondary = SpeedGold,
    onSecondary = BlackFlashObsidian,
    secondaryContainer = SlateCardElevated,
    onSecondaryContainer = SpeedGold,
    tertiary = SpeedCyan,
    onTertiary = BlackFlashObsidian,
    tertiaryContainer = SlateCardElevated,
    onTertiaryContainer = SpeedCyan,
    background = MidnightVoid,
    onBackground = TextPrimary,
    surface = DeepAsphalt,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    error = BlackFlashRed,
    onError = TextPrimary
)

private val SpeedforceShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SpeedforceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpeedforceDarkColorScheme,
        typography = SpeedforceTypography,
        shapes = SpeedforceShapes,
        content = content
    )
}
