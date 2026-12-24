package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HistoryToggleOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorEngine
import com.example.calculator.HistoryItem
import com.example.ui.theme.CalculatorThemeTokens
import com.example.ui.theme.DisplayNumericFontFamily

@Composable
fun HistoryPanelContent(
  history: List<HistoryItem>,
  onReuseExpression: (HistoryItem) -> Unit,
  onReuseResult: (HistoryItem) -> Unit,
  onClearHistory: () -> Unit,
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = CalculatorThemeTokens.colors

  Column(modifier = modifier.fillMaxWidth()) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (history.isNotEmpty()) {
          Text(
            text = stringResource(R.string.tap_to_reuse),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.previewText,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              tint = colors.errorText,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.clear_history),
              style = MaterialTheme.typography.labelLarge,
              color = colors.errorText,
            )
          }
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("close_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.cd_close_history),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    HorizontalDivider(color = colors.subtleDivider, thickness = 1.dp)

    if (history.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier =
              Modifier.size(72.dp).clip(CircleShape).background(colors.pillBackground),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.HistoryToggleOff,
              contentDescription = null,
              tint = colors.previewText,
              modifier = Modifier.size(34.dp),
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.history_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.previewText,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = history, key = { it.id }) { item ->
          HistoryRowCard(
            item = item,
            onReuseExpression = { onReuseExpression(item) },
            onReuseResult = { onReuseResult(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryRowCard(
  item: HistoryItem,
  onReuseExpression: () -> Unit,
  onReuseResult: () -> Unit,
) {
  val colors = CalculatorThemeTokens.colors

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = colors.numberKeyBackground,
    border = BorderStroke(1.dp, colors.subtleDivider),
    modifier = Modifier.fillMaxWidth().testTag("history_item_${item.id}"),
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = CalculatorEngine.formatForDisplay(item.expression),
          fontFamily = DisplayNumericFontFamily,
          fontSize = 16.sp,
          color = colors.previewText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.End,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onReuseExpression)
              .padding(vertical = 4.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "= ${CalculatorEngine.formatForDisplay(item.result)}",
          fontFamily = DisplayNumericFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 24.sp,
          color = colors.equalsKeyBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.End,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onReuseResult)
              .padding(vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
fun HistorySidePane(
  history: List<HistoryItem>,
  onReuseExpression: (HistoryItem) -> Unit,
  onReuseResult: (HistoryItem) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = CalculatorThemeTokens.colors

  Surface(
    modifier = modifier.fillMaxSize(),
    shape = RoundedCornerShape(28.dp),
    color = colors.displayBackground,
    border = BorderStroke(1.dp, colors.displayBorder),
  ) {
    HistoryPanelContent(
      history = history,
      onReuseExpression = onReuseExpression,
      onReuseResult = onReuseResult,
      onClearHistory = onClearHistory,
      onClose = null,
    )
  }
}
