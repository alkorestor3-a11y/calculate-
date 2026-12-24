package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.AngleMode
import com.example.calculator.CalcError
import com.example.calculator.CalculatorEngine
import com.example.calculator.CalculatorUiState
import com.example.ui.theme.CalculatorThemeTokens
import com.example.ui.theme.DisplayNumericFontFamily

@Composable
fun CalculatorDisplayCard(
  uiState: CalculatorUiState,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = CalculatorThemeTokens.colors
  val scrollState = rememberScrollState()
  val formattedExpression = CalculatorEngine.formatForDisplay(uiState.expression)
  val formattedPreview = CalculatorEngine.formatForDisplay(uiState.livePreview)

  val copyableValue =
    when {
      uiState.livePreview.isNotEmpty() -> uiState.livePreview
      uiState.expression.isNotEmpty() && uiState.justEvaluated ->
        uiState.expression.replace('−', '-')
      else -> ""
    }

  LaunchedEffect(formattedExpression) { scrollState.animateScrollTo(scrollState.maxValue) }

  // Dynamic font size so long expressions remain legible without awkward wrapping
  val expressionFontSize =
    when {
      uiState.expression.length <= 9 -> 54.sp
      uiState.expression.length <= 13 -> 44.sp
      uiState.expression.length <= 18 -> 36.sp
      else -> 30.sp
    }

  val errorMessage =
    when (uiState.lastError) {
      CalcError.DivideByZero -> stringResource(R.string.error_divide_by_zero)
      CalcError.InvalidInput -> stringResource(R.string.error_invalid_input)
      CalcError.SyntaxError -> stringResource(R.string.error_syntax)
      CalcError.Overflow -> stringResource(R.string.error_overflow)
      null -> null
    }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("calculator_display"),
    shape = RoundedCornerShape(28.dp),
    color = colors.displayBackground,
    border = BorderStroke(1.dp, colors.displayBorder),
    tonalElevation = if (colors.isDark) 0.dp else 1.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .drawBehind {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(colors.displayGlow, Color.Transparent),
                  center = Offset(size.width * 0.85f, size.height * 0.15f),
                  radius = size.maxDimension * 0.7f,
                ),
              center = Offset(size.width * 0.85f, size.height * 0.15f),
              radius = size.maxDimension * 0.7f,
            )
          }
          .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Subtle status bar inside display (mode badge + copy action)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AnimatedVisibility(visible = uiState.isScientific) {
              Surface(
                shape = CircleShape,
                color = colors.scientificActiveBackground,
              ) {
                Text(
                  text =
                    stringResource(
                      if (uiState.angleMode == AngleMode.DEG) R.string.angle_deg
                      else R.string.angle_rad
                    ),
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.scientificActiveContent,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            if (uiState.history.isNotEmpty() && uiState.justEvaluated) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = CalculatorEngine.formatForDisplay(uiState.history.first().expression),
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.previewText.copy(alpha = 0.7f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          if (copyableValue.isNotEmpty()) {
            IconButton(
              onClick = { onCopyResult(copyableValue) },
              modifier = Modifier.testTag("copy_result_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_result),
                tint = colors.previewText,
                modifier = Modifier.size(18.dp),
              )
            }
          } else {
            Spacer(modifier = Modifier.height(48.dp))
          }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        // Main math expression line (strictly LTR)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .horizontalScroll(scrollState)
                .then(
                  if (copyableValue.isNotEmpty()) {
                    Modifier.clickable { onCopyResult(copyableValue) }
                  } else {
                    Modifier
                  }
                ),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom,
          ) {
            Text(
              text = formattedExpression.ifEmpty { "0" },
              style =
                TextStyle(
                  fontFamily = DisplayNumericFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = expressionFontSize,
                  lineHeight = expressionFontSize * 1.1f,
                  letterSpacing = (-1.2).sp,
                ),
              color =
                when {
                  uiState.expression.isEmpty() ->
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                  uiState.justEvaluated -> colors.equalsKeyBackground
                  else -> MaterialTheme.colorScheme.onSurface
                },
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier.testTag("display_expression_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live preview / inline error area
        Box(
          modifier = Modifier.fillMaxWidth().height(34.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          AnimatedContent(
            targetState = Pair(errorMessage, formattedPreview),
            transitionSpec = {
              (fadeIn(tween(140)) + slideInVertically { it / 3 }) togetherWith
                fadeOut(tween(100))
            },
            label = "preview_or_error",
          ) { (err, preview) ->
            when {
              err != null -> {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.End,
                  modifier =
                    Modifier.clip(RoundedCornerShape(8.dp))
                      .background(colors.clearKeyBackground.copy(alpha = 0.7f))
                      .padding(horizontal = 10.dp, vertical = 4.dp)
                      .testTag("display_error_banner"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = colors.errorText,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = err,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.errorText,
                    maxLines = 1,
                  )
                }
              }
              preview.isNotEmpty() -> {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(
                    text = "= $preview",
                    style =
                      TextStyle(
                        fontFamily = DisplayNumericFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        letterSpacing = (-0.3).sp,
                      ),
                    color = colors.previewText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                      Modifier.clickable { onCopyResult(uiState.livePreview) }
                        .testTag("display_preview_text"),
                  )
                }
              }
              else -> Spacer(modifier = Modifier.height(1.dp))
            }
          }
        }
      }
    }
  }
}
