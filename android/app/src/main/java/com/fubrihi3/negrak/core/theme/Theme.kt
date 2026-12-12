package com.fubrihi3.negrak.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CandyColorScheme = lightColorScheme(
    primary = CandyPrimary,
    onPrimary = TextInverse,
    primaryContainer = CandySurfaceTint,
    onPrimaryContainer = TextPrimary,
    secondary = CandySecondary,
    onSecondary = TextInverse,
    secondaryContainer = CandySurfaceAlt,
    onSecondaryContainer = TextPrimary,
    tertiary = SunnyTrim,
    onTertiary = TextPrimary,
    background = CandyBackground,
    onBackground = TextPrimary,
    surface = CandySurface,
    onSurface = TextPrimary,
    surfaceVariant = CandySurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = CandySurfaceTint,
    outlineVariant = CandySurfaceAlt,
    error = CandySecondary,
    onError = TextInverse
)

private val CandyShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CandyColorScheme,
        typography = CandyTypography,
        shapes = CandyShapes,
        content = content
    )
}
