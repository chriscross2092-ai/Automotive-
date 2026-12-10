package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkCobaltPrimary,
    onPrimary = DarkOnCobaltPrimary,
    primaryContainer = DarkCobaltContainer,
    onPrimaryContainer = DarkOnCobaltContainer,
    secondary = DarkRacingOrange,
    onSecondary = DarkOnRacingOrange,
    secondaryContainer = DarkOrangeContainer,
    onSecondaryContainer = DarkOnOrangeContainer,
    tertiary = DarkFitEmerald,
    tertiaryContainer = DarkFitEmeraldContainer,
    background = CarbonDarkBackground,
    onBackground = AluminumText,
    surface = GunmetalSurface,
    onSurface = AluminumText,
    surfaceVariant = GunmetalSurfaceVariant,
    onSurfaceVariant = PewterMutedText,
    outline = GunmetalOutline,
    outlineVariant = GunmetalOutlineVariant,
    error = DangerRed,
    errorContainer = DangerRedContainer,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = OnCobaltPrimary,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = RacingOrange,
    onSecondary = OnRacingOrange,
    secondaryContainer = OrangeContainer,
    onSecondaryContainer = OnOrangeContainer,
    tertiary = FitEmerald,
    tertiaryContainer = FitEmeraldContainer,
    onTertiaryContainer = OnFitEmeraldContainer,
    background = SteelLightBackground,
    onBackground = CarbonText,
    surface = MachinedSurface,
    onSurface = CarbonText,
    surfaceVariant = MachinedSurfaceVariant,
    onSurfaceVariant = SlateMutedText,
    outline = SteelOutline,
    outlineVariant = SteelOutlineVariant,
    error = DangerRed,
    errorContainer = DangerRedContainer,
  )

val AutoPartShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun AutoPartTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AutoPartShapes,
    content = content,
  )
}
