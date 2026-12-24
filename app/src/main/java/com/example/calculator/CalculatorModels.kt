package com.example.calculator

import androidx.compose.runtime.Immutable

enum class AngleMode {
  DEG,
  RAD,
}

sealed interface CalcError {
  data object DivideByZero : CalcError

  data object InvalidInput : CalcError

  data object SyntaxError : CalcError

  data object Overflow : CalcError
}

sealed interface EvaluationResult {
  data class Success(val value: Double, val formatted: String) : EvaluationResult

  data class Error(val error: CalcError) : EvaluationResult

  data object Empty : EvaluationResult
}

@Immutable
data class HistoryItem(
  val id: Long,
  val expression: String,
  val result: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@Immutable
data class CalculatorUiState(
  val expression: String = "",
  val livePreview: String = "",
  val lastError: CalcError? = null,
  val justEvaluated: Boolean = false,
  val isScientific: Boolean = false,
  val isInverse: Boolean = false,
  val angleMode: AngleMode = AngleMode.DEG,
  val isDarkTheme: Boolean = true,
  val history: List<HistoryItem> = emptyList(),
  val isHistorySheetOpen: Boolean = false,
)
