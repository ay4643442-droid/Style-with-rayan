package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BoutiqueLightColorScheme =
  lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = PureWhite,
    primaryContainer = SoftBeige,
    onPrimaryContainer = ObsidianBlack,
    secondary = EspressoTaupe,
    onSecondary = PureWhite,
    secondaryContainer = WarmSand,
    onSecondaryContainer = ObsidianBlack,
    tertiary = ChampagneGold,
    onTertiary = PureWhite,
    background = AlabasterIvory,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = MutedStone,
    outline = HairlineBeige,
    outlineVariant = WarmSand,
    error = AtelierBurgundy,
    onError = PureWhite,
  )

private val BoutiqueDarkColorScheme =
  darkColorScheme(
    primary = WarmSand,
    onPrimary = NightObsidian,
    primaryContainer = NightSurfaceElevated,
    onPrimaryContainer = WarmSand,
    secondary = ChampagneGold,
    onSecondary = NightObsidian,
    secondaryContainer = NightSurfaceElevated,
    onSecondaryContainer = SoftBeige,
    tertiary = SoftBeige,
    onTertiary = NightObsidian,
    background = NightObsidian,
    onBackground = AlabasterIvory,
    surface = NightSurface,
    onSurface = AlabasterIvory,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = WarmSand,
    outline = NightBorder,
    outlineVariant = NightSurfaceElevated,
    error = AtelierBurgundy,
    onError = PureWhite,
  )

val BoutiqueShapes =
  Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun StyleWithRayanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) BoutiqueDarkColorScheme else BoutiqueLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = BoutiqueShapes,
    content = content,
  )
}
