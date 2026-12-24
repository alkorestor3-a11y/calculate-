package com.example

import com.example.calculator.CalculatorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {

  @Test
  fun livePreviewEqualsAndHistoryFlow() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDigit("2")
    vm.onOperator("+")
    vm.onDigit("8")
    assertEquals("20", vm.uiState.value.livePreview)

    vm.onEquals()
    assertEquals("20", vm.uiState.value.expression)
    assertEquals("", vm.uiState.value.livePreview)
    assertTrue(vm.uiState.value.justEvaluated)
    assertEquals(1, vm.uiState.value.history.size)
    assertEquals("12+8", vm.uiState.value.history.first().expression)
    assertEquals("20", vm.uiState.value.history.first().result)
  }

  @Test
  fun clearAndUndoHistory() {
    val vm = CalculatorViewModel()
    vm.onDigit("6")
    vm.onOperator("×")
    vm.onDigit("7")
    vm.onEquals()
    assertEquals(1, vm.uiState.value.history.size)

    vm.onClearHistory()
    assertTrue(vm.uiState.value.history.isEmpty())

    vm.onUndoClearHistory()
    assertEquals(1, vm.uiState.value.history.size)
  }

  @Test
  fun smartParenthesesAndBackspaceFunctionToken() {
    val vm = CalculatorViewModel()
    vm.onScientificToken("sin(")
    vm.onDigit("3")
    vm.onDigit("0")
    vm.onParentheses()
    assertEquals("sin(30)", vm.uiState.value.expression)

    vm.onClearAll()
    vm.onScientificToken("cos(")
    vm.onBackspace()
    assertEquals("", vm.uiState.value.expression)
  }
}
