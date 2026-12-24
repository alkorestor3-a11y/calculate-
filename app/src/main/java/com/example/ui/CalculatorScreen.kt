package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.calculator.AngleMode
import com.example.calculator.CalculatorUiState
import com.example.calculator.CalculatorViewModel
import com.example.ui.theme.CalculatorThemeTokens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val copiedMsg = stringResource(R.string.result_copied)
  val clearedMsg = stringResource(R.string.history_cleared)
  val undoLabel = stringResource(R.string.undo)

  val handleCopy: (String) -> Unit = { value ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Calculator Result", value))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message = copiedMsg, duration = SnackbarDuration.Short)
    }
  }

  val handleClearHistory: () -> Unit = {
    viewModel.onClearHistory()
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result =
        snackbarHostState.showSnackbar(
          message = clearedMsg,
          actionLabel = undoLabel,
          duration = SnackbarDuration.Short,
        )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.onUndoClearHistory()
      }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isExpanded = maxWidth >= 760.dp

      if (isExpanded) {
        // Canonical List-Detail / Supporting Pane layout for tablets & unfolded foldables
        Row(
          modifier = Modifier.fillMaxSize().padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          CalculatorWorkspace(
            uiState = uiState,
            showHistoryButton = false,
            viewModel = viewModel,
            onCopyResult = handleCopy,
            modifier = Modifier.weight(1.3f).fillMaxHeight(),
          )
          HistorySidePane(
            history = uiState.history,
            onReuseExpression = viewModel::onReuseHistoryExpression,
            onReuseResult = viewModel::onReuseHistoryResult,
            onClearHistory = handleClearHistory,
            modifier = Modifier.weight(0.9f).fillMaxHeight(),
          )
        }
      } else {
        CalculatorWorkspace(
          uiState = uiState,
          showHistoryButton = true,
          viewModel = viewModel,
          onCopyResult = handleCopy,
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 560.dp)
              .padding(horizontal = 12.dp, vertical = 4.dp),
        )
      }

      // History ModalBottomSheet on Compact/Medium screens
      if (!isExpanded && uiState.isHistorySheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        BackHandler { viewModel.onSetHistorySheetOpen(false) }

        ModalBottomSheet(
          onDismissRequest = { viewModel.onSetHistorySheetOpen(false) },
          sheetState = sheetState,
          containerColor = CalculatorThemeTokens.colors.displayBackground,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
          HistoryPanelContent(
            history = uiState.history,
            onReuseExpression = viewModel::onReuseHistoryExpression,
            onReuseResult = viewModel::onReuseHistoryResult,
            onClearHistory = handleClearHistory,
            onClose = { viewModel.onSetHistorySheetOpen(false) },
            modifier = Modifier.navigationBarsPadding(),
          )
        }
      }
    }
  }
}

@Composable
private fun CalculatorWorkspace(
  uiState: CalculatorUiState,
  showHistoryButton: Boolean,
  viewModel: CalculatorViewModel,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CalculatorTopBar(
      isScientific = uiState.isScientific,
      isDarkTheme = uiState.isDarkTheme,
      historyCount = uiState.history.size,
      showHistoryButton = showHistoryButton,
      onToggleScientific = viewModel::onToggleScientific,
      onToggleTheme = viewModel::onToggleTheme,
      onOpenHistory = { viewModel.onSetHistorySheetOpen(true) },
    )

    CalculatorDisplayCard(
      uiState = uiState,
      onCopyResult = onCopyResult,
      modifier = Modifier.weight(if (uiState.isScientific) 0.9f else 1.1f).fillMaxWidth(),
    )

    // Keep keypad strictly LTR so numeric rows and operators preserve standard layout
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Column(
        modifier = Modifier.weight(if (uiState.isScientific) 2.2f else 1.85f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AnimatedVisibility(
          visible = uiState.isScientific,
          enter =
            expandVertically(
              animationSpec =
                spring(
                  dampingRatio = Spring.DampingRatioLowBouncy,
                  stiffness = Spring.StiffnessMediumLow,
                )
            ) + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          ScientificKeypad(
            angleMode = uiState.angleMode,
            isInverse = uiState.isInverse,
            onToggleAngle = viewModel::onToggleAngleMode,
            onToggleInverse = viewModel::onToggleInverse,
            onToken = { token ->
              if (token == "±") viewModel.onToggleSign() else viewModel.onScientificToken(token)
            },
          )
        }

        StandardKeypad(
          onDigit = viewModel::onDigit,
          onOperator = viewModel::onOperator,
          onDecimal = viewModel::onDecimal,
          onPercent = viewModel::onPercent,
          onParentheses = viewModel::onParentheses,
          onToggleSign = viewModel::onToggleSign,
          onBackspace = viewModel::onBackspace,
          onClearAll = viewModel::onClearAll,
          onEquals = viewModel::onEquals,
          modifier = Modifier.weight(1f).fillMaxWidth(),
          spacing = 10.dp,
        )
      }
    }

    Spacer(modifier = Modifier.height(2.dp))
  }
}

@Composable
private fun ScientificKeypad(
  angleMode: AngleMode,
  isInverse: Boolean,
  onToggleAngle: () -> Unit,
  onToggleInverse: () -> Unit,
  onToken: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val degLabel = stringResource(if (angleMode == AngleMode.DEG) R.string.angle_deg else R.string.angle_rad)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Row 1: DEG/RAD | 2nd | sin/asin | cos/acos | tan/atan
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalcKeyButton(
        label = degLabel,
        role = KeyRole.SCIENTIFIC_ACTIVE,
        onClick = onToggleAngle,
        fontSize = 14.sp,
        isCompact = true,
        contentDescriptionText = stringResource(R.string.cd_toggle_angle),
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_angle",
      )
      CalcKeyButton(
        label = "2nd",
        role = if (isInverse) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
        onClick = onToggleInverse,
        fontSize = 14.sp,
        isCompact = true,
        contentDescriptionText = stringResource(R.string.cd_toggle_inverse),
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_inv",
      )
      CalcKeyButton(
        label = if (isInverse) "sin⁻¹" else "sin",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken(if (isInverse) "asin(" else "sin(") },
        fontSize = 14.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_sin",
      )
      CalcKeyButton(
        label = if (isInverse) "cos⁻¹" else "cos",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken(if (isInverse) "acos(" else "cos(") },
        fontSize = 14.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_cos",
      )
      CalcKeyButton(
        label = if (isInverse) "tan⁻¹" else "tan",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken(if (isInverse) "atan(" else "tan(") },
        fontSize = 14.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_tan",
      )
    }

    // Row 2: √ | x² | xʸ | ln | log
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalcKeyButton(
        label = "√",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("√(") },
        fontSize = 18.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_sqrt",
      )
      CalcKeyButton(
        label = "x²",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("²") },
        fontSize = 16.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_square",
      )
      CalcKeyButton(
        label = "xʸ",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("^") },
        fontSize = 16.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_pow",
      )
      CalcKeyButton(
        label = "ln",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("ln(") },
        fontSize = 15.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_ln",
      )
      CalcKeyButton(
        label = "log",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("log(") },
        fontSize = 15.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_log",
      )
    }

    // Row 3: π | e | n! | 1/x | ±
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalcKeyButton(
        label = "π",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("π") },
        fontSize = 18.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_pi",
      )
      CalcKeyButton(
        label = "e",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("e") },
        fontSize = 17.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_e",
      )
      CalcKeyButton(
        label = "n!",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("!") },
        fontSize = 15.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_fact",
      )
      CalcKeyButton(
        label = "1/x",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("1/x") },
        fontSize = 14.sp,
        isCompact = true,
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_reciprocal",
      )
      CalcKeyButton(
        label = "±",
        role = KeyRole.SCIENTIFIC,
        onClick = { onToken("±") },
        fontSize = 18.sp,
        isCompact = true,
        contentDescriptionText = stringResource(R.string.cd_plus_minus),
        modifier = Modifier.weight(1f).height(48.dp),
        testTag = "sci_toggle_sign",
      )
    }
  }
}

@Composable
private fun StandardKeypad(
  onDigit: (String) -> Unit,
  onOperator: (String) -> Unit,
  onDecimal: () -> Unit,
  onPercent: () -> Unit,
  onParentheses: () -> Unit,
  onToggleSign: () -> Unit,
  onBackspace: () -> Unit,
  onClearAll: () -> Unit,
  onEquals: () -> Unit,
  spacing: Dp,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing)) {
    // Row 1: AC | ( ) | % | ÷
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalcKeyButton(
        label = "AC",
        role = KeyRole.CLEAR,
        onClick = onClearAll,
        fontSize = 21.sp,
        contentDescriptionText = stringResource(R.string.cd_clear_all),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_clear",
      )
      CalcKeyButton(
        label = "( )",
        role = KeyRole.UTILITY,
        onClick = onParentheses,
        fontSize = 20.sp,
        contentDescriptionText = stringResource(R.string.cd_parentheses),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_parens",
      )
      CalcKeyButton(
        label = "%",
        role = KeyRole.UTILITY,
        onClick = onPercent,
        fontSize = 22.sp,
        contentDescriptionText = stringResource(R.string.cd_percent),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_percent",
      )
      CalcKeyButton(
        label = "÷",
        role = KeyRole.OPERATOR,
        onClick = { onOperator("÷") },
        fontSize = 30.sp,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_divide",
      )
    }

    // Row 2: 7 | 8 | 9 | ×
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalcKeyButton("7", KeyRole.NUMBER, { onDigit("7") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_7")
      CalcKeyButton("8", KeyRole.NUMBER, { onDigit("8") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_8")
      CalcKeyButton("9", KeyRole.NUMBER, { onDigit("9") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_9")
      CalcKeyButton("×", KeyRole.OPERATOR, { onOperator("×") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 30.sp, testTag = "key_multiply")
    }

    // Row 3: 4 | 5 | 6 | −
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalcKeyButton("4", KeyRole.NUMBER, { onDigit("4") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_4")
      CalcKeyButton("5", KeyRole.NUMBER, { onDigit("5") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_5")
      CalcKeyButton("6", KeyRole.NUMBER, { onDigit("6") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_6")
      CalcKeyButton("−", KeyRole.OPERATOR, { onOperator("−") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 30.sp, testTag = "key_minus")
    }

    // Row 4: 1 | 2 | 3 | +
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalcKeyButton("1", KeyRole.NUMBER, { onDigit("1") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_1")
      CalcKeyButton("2", KeyRole.NUMBER, { onDigit("2") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_2")
      CalcKeyButton("3", KeyRole.NUMBER, { onDigit("3") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 27.sp, testTag = "key_3")
      CalcKeyButton("+", KeyRole.OPERATOR, { onOperator("+") }, Modifier.weight(1f).fillMaxHeight(), fontSize = 30.sp, testTag = "key_plus")
    }

    // Row 5: ± | 0 | . | ⌫ (wait — we also need = prominently! Let's put 0 | . | ⌫ | = and ± inside top? Or 0 | . | ⌫ | =)
    Row(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
      CalcKeyButton(
        label = "0",
        role = KeyRole.NUMBER,
        onClick = { onDigit("0") },
        onLongClick = onToggleSign,
        fontSize = 27.sp,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_0",
      )
      CalcKeyButton(
        label = ".",
        role = KeyRole.NUMBER,
        onClick = onDecimal,
        fontSize = 28.sp,
        contentDescriptionText = stringResource(R.string.cd_decimal),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_decimal",
      )
      CalcKeyButton(
        label = "⌫",
        role = KeyRole.UTILITY,
        icon = Icons.AutoMirrored.Rounded.Backspace,
        onClick = onBackspace,
        onLongClick = onClearAll,
        contentDescriptionText = stringResource(R.string.cd_backspace),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_backspace",
      )
      CalcKeyButton(
        label = "=",
        role = KeyRole.EQUALS,
        onClick = onEquals,
        fontSize = 32.sp,
        contentDescriptionText = stringResource(R.string.cd_equals),
        modifier = Modifier.weight(1f).fillMaxHeight(),
        testTag = "key_equals",
      )
    }
  }
}
