package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DinoColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = ObsidianNight,
    primaryContainer = SoftInk,
    onPrimaryContainer = CreamText,
    secondary = DinoEmerald,
    onSecondary = ObsidianNight,
    secondaryContainer = DinoEmeraldDark,
    onSecondaryContainer = CreamText,
    tertiary = CyanDash,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = CreamText,
    surface = DuskSurface,
    onSurface = CreamText,
    surfaceVariant = CardSlate,
    onSurfaceVariant = MutedSand,
    error = LavaCrimson,
    onError = CreamText,
    outline = CardBorder,
)

private val DinoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun DinoCaosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DinoColorScheme,
        typography = Typography,
        shapes = DinoShapes,
        content = content,
    )
}
