package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudioPalette(
  val isDark: Boolean,
  val homeBackground: Color,
  val homeCard: Color,
  val homeCardBorder: Color,
  val bottomNavBg: Color,
  val editorWorkspace: Color,
  val editorSurface: Color,
  val drawerBg: Color,
  val drawerCard: Color,
  val drawerCardBorder: Color,
  val subtleSurface: Color,
  val textPrimary: Color,
  val textSecondary: Color,
)

val MidnightStudioPalette =
  StudioPalette(
    isDark = true,
    homeBackground = Color(0xFF0B0E17),
    homeCard = Color(0xFF131829),
    homeCardBorder = Color(0xFF28314D),
    bottomNavBg = Color(0xFF131829),
    editorWorkspace = Color(0xFFF3F4F6),
    editorSurface = Color(0xFFFFFFFF),
    drawerBg = Color(0xFF131829),
    drawerCard = Color(0xFF1C233B),
    drawerCardBorder = Color(0xFF28314D),
    subtleSurface = Color(0xFF1C233B),
    textPrimary = Color(0xFFF9FAFB),
    textSecondary = Color(0xFF9CA3AF),
  )

val DaylightStudioPalette =
  StudioPalette(
    isDark = false,
    homeBackground = LightStudioBackground,
    homeCard = LightStudioSurface,
    homeCardBorder = LightStudioOutlineVariant,
    bottomNavBg = LightStudioSurface,
    editorWorkspace = LightStudioBackground,
    editorSurface = LightStudioSurface,
    drawerBg = LightStudioSurface,
    drawerCard = BrandIndigoTint,
    drawerCardBorder = LightStudioOutlineVariant,
    subtleSurface = LightStudioSurfaceContainer,
    textPrimary = LightStudioOnSurface,
    textSecondary = LightStudioOnSurfaceVariant,
  )

val LocalStudioPalette = staticCompositionLocalOf { DaylightStudioPalette }

val LightStudioColorScheme =
  lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = BrandIndigoTint,
    onPrimaryContainer = Color(0xFF340EDD),
    secondary = Color(0xFF5954A6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3DFFF),
    onSecondaryContainer = Color(0xFF2A2375),
    tertiary = ElectricIndigo,
    onTertiary = Color.White,
    tertiaryContainer = BrandIndigoTint,
    onTertiaryContainer = BrandIndigo,
    background = LightStudioBackground,
    onBackground = LightStudioOnSurface,
    surface = LightStudioSurface,
    onSurface = LightStudioOnSurface,
    surfaceVariant = LightStudioSurfaceContainer,
    onSurfaceVariant = LightStudioOnSurfaceVariant,
    outline = Color(0xFF777588),
    outlineVariant = LightStudioOutlineVariant,
    error = Color(0xFFBA1A1A),
  )

val DarkStudioColorScheme =
  darkColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = DarkIndigoTile,
    onPrimaryContainer = IndigoBorder,
    secondary = SlateDarkOnSurfaceVariant,
    onSecondary = Color(0xFF0B0E17),
    secondaryContainer = SlateDarkSurfaceVariant,
    onSecondaryContainer = SlateDarkOnSurface,
    tertiary = IndigoDeep,
    onTertiary = Color.White,
    tertiaryContainer = DarkIndigoTile,
    onTertiaryContainer = IndigoSoft,
    background = SlateDarkBackground,
    onBackground = SlateDarkOnSurface,
    surface = SlateDarkSurface,
    onSurface = SlateDarkOnSurface,
    surfaceVariant = SlateDarkSurfaceVariant,
    onSurfaceVariant = SlateDarkOnSurfaceVariant,
    outline = SlateDarkOutline,
    outlineVariant = SlateDarkOutlineVariant,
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
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val studioPalette = if (darkTheme) MidnightStudioPalette else DaylightStudioPalette
  CompositionLocalProvider(LocalStudioPalette provides studioPalette) {
    MaterialTheme(
      colorScheme = if (darkTheme) DarkStudioColorScheme else LightStudioColorScheme,
      typography = VectorPhicsTypography,
      shapes = VectorPhicsShapes,
      content = content,
    )
  }
}
