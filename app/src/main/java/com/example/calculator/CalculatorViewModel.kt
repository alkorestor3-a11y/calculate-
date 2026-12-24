package com.example.calculator

import androidx.lifecycle.ViewModel
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val nextHistoryId = AtomicLong(1L)
  private var lastClearedHistory: List<HistoryItem> = emptyList()

  private val binaryOperators = setOf('+', '−', '×', '÷', '^')
  private val functionTokens = listOf("asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log(", "ln(", "√(")

  fun setInitialDarkTheme(isDark: Boolean) {
    // Only set once if needed; allow manual toggle afterward
    _uiState.update { it.copy(isDarkTheme = isDark) }
  }

  fun onDigit(digit: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val updated = base + digit
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "0" else state.expression
      val currentSegment = getTrailingNumberSegment(base)
      if (currentSegment.contains('.')) {
        return@update state
      }
      val updated =
        when {
          base.isEmpty() -> "0."
          base.last() in binaryOperators || base.last() == '(' -> base + "0."
          base.last() == ')' || base.last() == 'π' || base.last() == 'e' || base.last() == '%' ->
            base + "×0."
          else -> "$base."
        }
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onOperator(op: String) {
    _uiState.update { state ->
      val base = state.expression
      if (base.isEmpty()) {
        return@update if (op == "−") {
          recalculate(state.copy(expression = "−", justEvaluated = false))
        } else {
          state
        }
      }

      val lastChar = base.last()
      val updated =
        when {
          lastChar == '(' -> if (op == "−") base + op else base
          lastChar in binaryOperators -> {
            // Allow replacing trailing operator cleanly
            if (base.length == 1 && base[0] == '−' && op != "−") {
              base
            } else {
              base.dropLast(1) + op
            }
          }
          else -> base + op
        }
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      val base = state.expression
      if (base.isEmpty()) return@update state
      val last = base.last()
      if (last in binaryOperators || last == '(' || last == '%') return@update state
      recalculate(state.copy(expression = "$base%", justEvaluated = false))
    }
  }

  fun onParentheses() {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val openCount = base.count { it == '(' }
      val closeCount = base.count { it == ')' }
      val last = base.lastOrNull()

      val shouldClose =
        openCount > closeCount &&
          last != null &&
          (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!')

      val updated = base + if (shouldClose) ")" else "("
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) {
        return@update recalculate(state.copy(expression = "−", justEvaluated = false))
      }
      if (expr == "−") {
        return@update recalculate(state.copy(expression = "", justEvaluated = false))
      }

      val toggled =
        when {
          expr.startsWith("−(") && expr.endsWith(")") && isOuterWrapped(expr.substring(1)) ->
            expr.substring(2, expr.length - 1)
          expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' } -> expr.drop(1)
          expr.all { it.isDigit() || it == '.' } -> "−$expr"
          else -> "−($expr)"
        }
      recalculate(state.copy(expression = toggled, justEvaluated = false))
    }
  }

  fun onScientificToken(token: String) {
    _uiState.update { state ->
      val base =
        when {
          state.justEvaluated && token in listOf("²", "!", "^") -> state.expression
          state.justEvaluated -> ""
          else -> state.expression
        }

      val updated =
        when (token) {
          "²", "!", "^" -> {
            if (base.isEmpty() || base.last() in binaryOperators || base.last() == '(') {
              base
            } else {
              base + token
            }
          }
          "1/x" -> {
            if (base.isEmpty()) "1÷(" else "1÷($base)"
          }
          else -> base + token
        }
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) return@update state

      // Delete whole function token like "sin(" in one tap
      val matchingFunc = functionTokens.firstOrNull { expr.endsWith(it) }
      val updated =
        if (matchingFunc != null) {
          expr.dropLast(matchingFunc.length)
        } else {
          expr.dropLast(1)
        }
      recalculate(state.copy(expression = updated, justEvaluated = false))
    }
  }

  fun onClearAll() {
    _uiState.update { state ->
      state.copy(expression = "", livePreview = "", lastError = null, justEvaluated = false)
    }
  }

  fun onEquals() {
    _uiState.update { state ->
      if (state.expression.isBlank()) return@update state

      when (val result = CalculatorEngine.evaluate(state.expression, state.angleMode)) {
        is EvaluationResult.Success -> {
          val formattedExpr = state.expression
          val newResult = result.formatted
          // Don't duplicate identical trivial entry like "5 = 5"
          val shouldSave =
            formattedExpr != newResult &&
              (state.history.firstOrNull()?.let {
                it.expression != formattedExpr || it.result != newResult
              } ?: true)

          val updatedHistory =
            if (shouldSave) {
              listOf(
                HistoryItem(
                  id = nextHistoryId.getAndIncrement(),
                  expression = formattedExpr,
                  result = newResult,
                )
              ) + state.history.take(99)
            } else {
              state.history
            }

          state.copy(
            expression = newResult.replace('-', '−'),
            livePreview = "",
            lastError = null,
            justEvaluated = true,
            history = updatedHistory,
          )
        }
        is EvaluationResult.Error -> {
          state.copy(livePreview = "", lastError = result.error, justEvaluated = false)
        }
        EvaluationResult.Empty -> state.copy(livePreview = "", lastError = null)
      }
    }
  }

  fun onToggleScientific() {
    _uiState.update { it.copy(isScientific = !it.isScientific) }
  }

  fun onToggleInverse() {
    _uiState.update { it.copy(isInverse = !it.isInverse) }
  }

  fun onToggleAngleMode() {
    _uiState.update { state ->
      val nextMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
      recalculate(state.copy(angleMode = nextMode))
    }
  }

  fun onToggleTheme() {
    _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
  }

  fun onSetHistorySheetOpen(open: Boolean) {
    _uiState.update { it.copy(isHistorySheetOpen = open) }
  }

  fun onReuseHistoryExpression(item: HistoryItem) {
    _uiState.update { state ->
      recalculate(
        state.copy(
          expression = item.expression,
          justEvaluated = false,
          isHistorySheetOpen = false,
        )
      )
    }
  }

  fun onReuseHistoryResult(item: HistoryItem) {
    _uiState.update { state ->
      val formattedResult = item.result.replace('-', '−')
      val updated =
        if (state.expression.isNotEmpty() && state.expression.last() in binaryOperators) {
          state.expression + formattedResult
        } else {
          formattedResult
        }
      recalculate(
        state.copy(
          expression = updated,
          justEvaluated = false,
          isHistorySheetOpen = false,
        )
      )
    }
  }

  fun onClearHistory() {
    _uiState.update { state ->
      lastClearedHistory = state.history
      state.copy(history = emptyList())
    }
  }

  fun onUndoClearHistory() {
    if (lastClearedHistory.isNotEmpty()) {
      val restored = lastClearedHistory
      lastClearedHistory = emptyList()
      _uiState.update { it.copy(history = restored) }
    }
  }

  private fun recalculate(state: CalculatorUiState): CalculatorUiState {
    if (state.expression.isBlank()) {
      return state.copy(livePreview = "", lastError = null)
    }
    return when (val eval = CalculatorEngine.evaluate(state.expression, state.angleMode)) {
      is EvaluationResult.Success -> {
        val cleanExpr = state.expression.replace('−', '-')
        val showPreview = eval.formatted != cleanExpr
        state.copy(
          livePreview = if (showPreview) eval.formatted else "",
          lastError = null,
        )
      }
      is EvaluationResult.Error -> {
        // Don't flash syntax errors while the user is mid-expression
        val showError =
          eval.error == CalcError.DivideByZero || eval.error == CalcError.Overflow
        state.copy(
          livePreview = "",
          lastError = if (showError) eval.error else null,
        )
      }
      EvaluationResult.Empty -> state.copy(livePreview = "", lastError = null)
    }
  }

  private fun getTrailingNumberSegment(expr: String): String {
    val idx = expr.indexOfLast { !it.isDigit() && it != '.' }
    return if (idx == -1) expr else expr.substring(idx + 1)
  }

  private fun isOuterWrapped(s: String): Boolean {
    if (!s.startsWith("(") || !s.endsWith(")")) return false
    var depth = 0
    for (i in s.indices) {
      when (s[i]) {
        '(' -> depth++
        ')' -> {
          depth--
          if (depth == 0 && i < s.lastIndex) return false
        }
      }
    }
    return depth == 0
  }
}
