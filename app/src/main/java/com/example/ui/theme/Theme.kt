package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalPurpleColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = TextPrimary,
    primaryContainer = RoyalPurpleDeep,
    onPrimaryContainer = TextPrimary,
    secondary = LuxuryGold,
    onSecondary = RoyalVoid,
    secondaryContainer = LuxuryGoldDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldPitch,
    onTertiary = RoyalVoid,
    tertiaryContainer = EmeraldPitchDark,
    onTertiaryContainer = TextPrimary,
    background = RoyalVoid,
    onBackground = TextPrimary,
    surface = RoyalSurface,
    onSurface = TextPrimary,
    surfaceVariant = RoyalSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = RoyalCardBorder,
    outlineVariant = RoyalSurfaceElevated,
    error = StatusCrimson,
    onError = TextPrimary
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun UFLTactixTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalPurpleColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
