package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared Signal Accent (Braun ET66 / Teenage Engineering inspired)
val SignalOrange = Color(0xFFFF6B35)
val SignalOrangeLight = Color(0xFFE85A26)
val SignalOrangePressed = Color(0xFFE05520)

// Matte Obsidian Dark Palette
val DarkBackground = Color(0xFF0F1114)
val DarkSurface = Color(0xFF171A1F)
val DarkSurfaceElevated = Color(0xFF1E232A)
val DarkDisplayBorder = Color(0xFF282E37)
val DarkTextPrimary = Color(0xFFF3F5F8)
val DarkTextSecondary = Color(0xFF9AA4B2)
val DarkTextMuted = Color(0xFF6B7482)
val DarkNumberKey = Color(0xFF1D2229)
val DarkNumberKeyPressed = Color(0xFF272D36)
val DarkUtilityKey = Color(0xFF2B323C)
val DarkUtilityKeyText = Color(0xFFDDE3EC)
val DarkClearKey = Color(0xFF2F2323)
val DarkClearKeyText = Color(0xFFFF8370)
val DarkOperatorKey = Color(0xFF28211E)
val DarkOperatorKeyText = Color(0xFFFF8254)
val DarkScientificKey = Color(0xFF161A20)
val DarkScientificKeyText = Color(0xFFA9C5DC)
val DarkScientificActive = Color(0xFF253445)
val DarkError = Color(0xFFFF7A6B)
val DarkDivider = Color(0xFF232933)

// Warm Ceramic Light Palette
val LightBackground = Color(0xFFF3F2EC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFFAF9F5)
val LightDisplayBorder = Color(0xFFE2DFD5)
val LightTextPrimary = Color(0xFF16191D)
val LightTextSecondary = Color(0xFF5D6570)
val LightTextMuted = Color(0xFF8A919C)
val LightNumberKey = Color(0xFFFFFFFF)
val LightNumberKeyPressed = Color(0xFFEEECE5)
val LightUtilityKey = Color(0xFFE6E4DA)
val LightUtilityKeyText = Color(0xFF272C33)
val LightClearKey = Color(0xFFF9E9E6)
val LightClearKeyText = Color(0xFFC93B2B)
val LightOperatorKey = Color(0xFFFCECE4)
val LightOperatorKeyText = Color(0xFFD44A18)
val LightScientificKey = Color(0xFFECEAE1)
val LightScientificKeyText = Color(0xFF334E68)
val LightScientificActive = Color(0xFFD5E3F0)
val LightError = Color(0xFFC93B2B)
val LightDivider = Color(0xFFE4E1D7)

@Immutable
data class CalculatorColors(
  val displayBackground: Color,
  val displayBorder: Color,
  val displayGlow: Color,
  val numberKeyBackground: Color,
  val numberKeyContent: Color,
  val numberKeyBorder: Color,
  val utilityKeyBackground: Color,
  val utilityKeyContent: Color,
  val clearKeyBackground: Color,
  val clearKeyContent: Color,
  val operatorKeyBackground: Color,
  val operatorKeyContent: Color,
  val operatorKeyBorder: Color,
  val equalsKeyBackground: Color,
  val equalsKeyContent: Color,
  val scientificKeyBackground: Color,
  val scientificKeyContent: Color,
  val scientificActiveBackground: Color,
  val scientificActiveContent: Color,
  val previewText: Color,
  val subtleDivider: Color,
  val pillBackground: Color,
  val pillActiveBackground: Color,
  val pillActiveContent: Color,
  val errorText: Color,
  val isDark: Boolean,
)

val DarkCalculatorColors =
  CalculatorColors(
    displayBackground = DarkSurface,
    displayBorder = DarkDisplayBorder,
    displayGlow = Color(0x18FF6B35),
    numberKeyBackground = DarkNumberKey,
    numberKeyContent = DarkTextPrimary,
    numberKeyBorder = Color(0xFF252B34),
    utilityKeyBackground = DarkUtilityKey,
    utilityKeyContent = DarkUtilityKeyText,
    clearKeyBackground = DarkClearKey,
    clearKeyContent = DarkClearKeyText,
    operatorKeyBackground = DarkOperatorKey,
    operatorKeyContent = DarkOperatorKeyText,
    operatorKeyBorder = Color(0xFF473026),
    equalsKeyBackground = SignalOrange,
    equalsKeyContent = Color.White,
    scientificKeyBackground = DarkScientificKey,
    scientificKeyContent = DarkScientificKeyText,
    scientificActiveBackground = DarkScientificActive,
    scientificActiveContent = Color(0xFF8CC8FF),
    previewText = DarkTextSecondary,
    subtleDivider = DarkDivider,
    pillBackground = DarkSurfaceElevated,
    pillActiveBackground = SignalOrange,
    pillActiveContent = Color.White,
    errorText = DarkError,
    isDark = true,
  )

val LightCalculatorColors =
  CalculatorColors(
    displayBackground = LightSurface,
    displayBorder = LightDisplayBorder,
    displayGlow = Color(0x12E85A26),
    numberKeyBackground = LightNumberKey,
    numberKeyContent = LightTextPrimary,
    numberKeyBorder = Color(0xFFE6E3D9),
    utilityKeyBackground = LightUtilityKey,
    utilityKeyContent = LightUtilityKeyText,
    clearKeyBackground = LightClearKey,
    clearKeyContent = LightClearKeyText,
    operatorKeyBackground = LightOperatorKey,
    operatorKeyContent = LightOperatorKeyText,
    operatorKeyBorder = Color(0xFFF2D0BE),
    equalsKeyBackground = SignalOrangeLight,
    equalsKeyContent = Color.White,
    scientificKeyBackground = LightScientificKey,
    scientificKeyContent = LightScientificKeyText,
    scientificActiveBackground = LightScientificActive,
    scientificActiveContent = Color(0xFF1D4E7A),
    previewText = LightTextSecondary,
    subtleDivider = LightDivider,
    pillBackground = LightUtilityKey,
    pillActiveBackground = SignalOrangeLight,
    pillActiveContent = Color.White,
    errorText = LightError,
    isDark = false,
  )
