package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CalculatorThemeTokens
import com.example.ui.theme.DisplayNumericFontFamily

enum class KeyRole {
  NUMBER,
  UTILITY,
  CLEAR,
  OPERATOR,
  EQUALS,
  SCIENTIFIC,
  SCIENTIFIC_ACTIVE,
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalcKeyButton(
  label: String,
  role: KeyRole,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  icon: ImageVector? = null,
  contentDescriptionText: String? = null,
  fontSize: TextUnit = 24.sp,
  isCompact: Boolean = false,
  testTag: String = "key_$label",
) {
  val colors = CalculatorThemeTokens.colors
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
      label = "key_scale",
    )

  val targetContainer =
    when (role) {
      KeyRole.NUMBER -> colors.numberKeyBackground
      KeyRole.UTILITY -> colors.utilityKeyBackground
      KeyRole.CLEAR -> colors.clearKeyBackground
      KeyRole.OPERATOR -> colors.operatorKeyBackground
      KeyRole.EQUALS -> colors.equalsKeyBackground
      KeyRole.SCIENTIFIC -> colors.scientificKeyBackground
      KeyRole.SCIENTIFIC_ACTIVE -> colors.scientificActiveBackground
    }
  val containerColor by
    animateColorAsState(
      targetValue = targetContainer,
      animationSpec = tween(durationMillis = 150),
      label = "key_bg",
    )

  val contentColor =
    when (role) {
      KeyRole.NUMBER -> colors.numberKeyContent
      KeyRole.UTILITY -> colors.utilityKeyContent
      KeyRole.CLEAR -> colors.clearKeyContent
      KeyRole.OPERATOR -> colors.operatorKeyContent
      KeyRole.EQUALS -> colors.equalsKeyContent
      KeyRole.SCIENTIFIC -> colors.scientificKeyContent
      KeyRole.SCIENTIFIC_ACTIVE -> colors.scientificActiveContent
    }

  val borderColor =
    when (role) {
      KeyRole.NUMBER -> colors.numberKeyBorder
      KeyRole.OPERATOR -> colors.operatorKeyBorder
      KeyRole.EQUALS -> Color.Transparent
      KeyRole.SCIENTIFIC,
      KeyRole.SCIENTIFIC_ACTIVE -> colors.subtleDivider
      else -> Color.Transparent
    }

  val cornerRadius = if (isCompact) 14.dp else 22.dp
  val shape = RoundedCornerShape(cornerRadius)
  val semanticDesc = contentDescriptionText ?: label

  Box(
    modifier =
      modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(shape)
        .background(containerColor, shape)
        .then(
          if (borderColor != Color.Transparent) {
            Modifier.border(BorderStroke(1.dp, borderColor), shape)
          } else {
            Modifier
          }
        )
        .combinedClickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = contentColor.copy(alpha = 0.18f)),
          role = Role.Button,
          onClick = {
            haptics.performHapticFeedback(
              if (role == KeyRole.EQUALS || role == KeyRole.CLEAR) {
                HapticFeedbackType.LongPress
              } else {
                HapticFeedbackType.TextHandleMove
              }
            )
            onClick()
          },
          onLongClick =
            onLongClick?.let { action ->
              {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                action()
              }
            },
        )
        .semantics { contentDescription = semanticDesc }
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(if (isCompact) 20.dp else 24.dp),
      )
    } else {
      Text(
        text = label,
        color = contentColor,
        fontFamily = DisplayNumericFontFamily,
        fontWeight =
          when (role) {
            KeyRole.EQUALS,
            KeyRole.OPERATOR,
            KeyRole.CLEAR -> FontWeight.SemiBold
            KeyRole.NUMBER -> FontWeight.Medium
            else -> FontWeight.Medium
          },
        fontSize = fontSize,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

@Composable
fun CalculatorTopBar(
  isScientific: Boolean,
  isDarkTheme: Boolean,
  historyCount: Int,
  showHistoryButton: Boolean,
  onToggleScientific: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = CalculatorThemeTokens.colors

  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Leading group: App identity + Scientific mode pill
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(10.dp).clip(CircleShape).background(colors.equalsKeyBackground),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.width(12.dp))
      Surface(
        onClick = onToggleScientific,
        shape = CircleShape,
        color = if (isScientific) colors.pillActiveBackground else colors.pillBackground,
        border =
          if (isScientific) null else BorderStroke(1.dp, colors.subtleDivider),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .testTag("toggle_scientific_button")
            .semantics {
              contentDescription =
                if (isScientific) "التبديل إلى الوضع الأساسي" else "التبديل إلى الوضع العلمي"
            },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isScientific) Icons.Rounded.Functions else Icons.Outlined.Functions,
            contentDescription = null,
            tint =
              if (isScientific) colors.pillActiveContent
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text =
              stringResource(
                if (isScientific) R.string.scientific_mode else R.string.basic_mode
              ),
            style = MaterialTheme.typography.labelLarge,
            color =
              if (isScientific) colors.pillActiveContent
              else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }

    // Trailing actions: History & Theme Toggle
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (showHistoryButton) {
        IconButton(
          onClick = onOpenHistory,
          modifier = Modifier.testTag("open_history_button"),
        ) {
          BadgedBox(
            badge = {
              if (historyCount > 0) {
                Badge(
                  containerColor = colors.equalsKeyBackground,
                  contentColor = colors.equalsKeyContent,
                ) {
                  Text(
                    text = if (historyCount > 99) "99+" else historyCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          ) {
            Icon(
              imageVector =
                if (historyCount > 0) Icons.Rounded.History else Icons.Outlined.History,
              contentDescription = stringResource(R.string.cd_history),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier.testTag("toggle_theme_button"),
      ) {
        Icon(
          imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
          contentDescription = stringResource(R.string.cd_toggle_theme),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
