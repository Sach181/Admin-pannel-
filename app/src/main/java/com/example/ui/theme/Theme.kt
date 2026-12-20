package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = SiennaPrimary,
    onPrimary = Color.White,
    primaryContainer = SiennaContainer,
    onPrimaryContainer = OnSiennaContainer,
    secondary = SiennaLight,
    onSecondary = Color.White,
    secondaryContainer = CreamSurfaceVariant,
    onSecondaryContainer = CharcoalText,
    tertiary = AmberWarning,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = CharcoalText,
    background = CreamBackground,
    onBackground = CharcoalText,
    surface = WarmWhiteSurface,
    onSurface = CharcoalText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedTaupeText,
    surfaceContainerLowest = WarmWhiteSurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = CreamSurfaceVariant,
    surfaceContainerHigh = CreamSurfaceHigh,
    outline = WarmBorder,
    outlineVariant = WarmBorder,
    error = CrimsonDanger,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonDanger,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = SiennaLight,
    onPrimary = DarkEspressoBackground,
    primaryContainer = SiennaDark,
    onPrimaryContainer = DarkCreamText,
    secondary = SiennaPrimary,
    onSecondary = Color.White,
    secondaryContainer = DarkEspressoVariant,
    onSecondaryContainer = DarkCreamText,
    tertiary = AmberWarning,
    onTertiary = DarkEspressoBackground,
    background = DarkEspressoBackground,
    onBackground = DarkCreamText,
    surface = DarkEspressoSurface,
    onSurface = DarkCreamText,
    surfaceVariant = DarkEspressoVariant,
    onSurfaceVariant = DarkMutedText,
    outline = Color(0xFF473930),
    error = Color(0xFFE57373),
    onError = DarkEspressoBackground,
  )

val VastraShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun VastraTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = VastraTypography,
    shapes = VastraShapes,
    content = content,
  )
}
