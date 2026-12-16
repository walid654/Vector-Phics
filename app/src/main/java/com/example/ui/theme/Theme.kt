package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightStudioColorScheme =
  lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = TealOnContainerLight,
    secondary = SlateLightOnSurfaceVariant,
    onSecondary = SlateLightSurface,
    secondaryContainer = SlateLightSurfaceVariant,
    onSecondaryContainer = SlateLightOnSurface,
    tertiary = CoralAccent,
    onTertiary = CoralOnAccent,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = CoralOnContainerLight,
    background = SlateLightBackground,
    onBackground = SlateLightOnSurface,
    surface = SlateLightSurface,
    onSurface = SlateLightOnSurface,
    surfaceVariant = SlateLightSurfaceVariant,
    onSurfaceVariant = SlateLightOnSurfaceVariant,
    outline = SlateLightOutline,
    outlineVariant = SlateLightOutlineVariant,
    error = StudioError,
  )

val VectorPhicsShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun VectorPhicsTheme(
  @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = LightStudioColorScheme,
    typography = VectorPhicsTypography,
    shapes = VectorPhicsShapes,
    content = content,
  )
}
