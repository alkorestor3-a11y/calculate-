package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = SignalOrange,
    onPrimary = Color.White,
    primaryContainer = DarkOperatorKey,
    onPrimaryContainer = DarkOperatorKeyText,
    secondary = DarkScientificKeyText,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDisplayBorder,
    error = DarkError,
    onError = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SignalOrangeLight,
    onPrimary = Color.White,
    primaryContainer = LightOperatorKey,
    onPrimaryContainer = LightOperatorKeyText,
    secondary = LightScientificKeyText,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightDisplayBorder,
    error = LightError,
    onError = Color.White,
  )

private val CalculatorShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

val LocalCalculatorColors = staticCompositionLocalOf { DarkCalculatorColors }

object CalculatorThemeTokens {
  val colors: CalculatorColors
    @Composable @ReadOnlyComposable get() = LocalCalculatorColors.current
}

@Composable
fun CalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val calcColors = if (darkTheme) DarkCalculatorColors else LightCalculatorColors

  CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CalculatorTypography,
      shapes = CalculatorShapes,
      content = content,
    )
  }
}
