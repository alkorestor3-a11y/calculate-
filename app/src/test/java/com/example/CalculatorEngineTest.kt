package com.example

import com.example.calculator.AngleMode
import com.example.calculator.CalcError
import com.example.calculator.CalculatorEngine
import com.example.calculator.EvaluationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

  private fun evalSuccess(expr: String, mode: AngleMode = AngleMode.DEG): String {
    val result = CalculatorEngine.evaluate(expr, mode)
    assertTrue("Expected success for '$expr' but got $result", result is EvaluationResult.Success)
    return (result as EvaluationResult.Success).formatted
  }

  private fun evalError(expr: String, mode: AngleMode = AngleMode.DEG): CalcError {
    val result = CalculatorEngine.evaluate(expr, mode)
    assertTrue("Expected error for '$expr' but got $result", result is EvaluationResult.Error)
    return (result as EvaluationResult.Error).error
  }

  @Test
  fun basicArithmeticAndPrecedence() {
    assertEquals("7", evalSuccess("3+4"))
    assertEquals("14", evalSuccess("2+3×4"))
    assertEquals("20", evalSuccess("(2+3)×4"))
    assertEquals("0.3", evalSuccess("0.1+0.2"))
    assertEquals("-5", evalSuccess("5−10"))
    assertEquals("2.5", evalSuccess("5÷2"))
  }

  @Test
  fun smartPercentageAndImplicitMultiplication() {
    assertEquals("220", evalSuccess("200+10%"))
    assertEquals("180", evalSuccess("200−10%"))
    assertEquals("20", evalSuccess("200×10%"))
    assertEquals("0.5", evalSuccess("50%"))
    assertEquals("6", evalSuccess("2(3)"))
    assertEquals("6", evalSuccess("(2)(3)"))
    assertEquals("12", evalSuccess("2×(1+5"))
  }

  @Test
  fun scientificOperations() {
    assertEquals("0.5", evalSuccess("sin(30)", AngleMode.DEG))
    assertEquals("0", evalSuccess("cos(90)", AngleMode.DEG))
    assertEquals("1", evalSuccess("tan(45)", AngleMode.DEG))
    assertEquals("30", evalSuccess("asin(0.5)", AngleMode.DEG))
    assertEquals("1", evalSuccess("sin(π÷2)", AngleMode.RAD))
    assertEquals("120", evalSuccess("5!"))
    assertEquals("9", evalSuccess("√(81)"))
    assertEquals("25", evalSuccess("5²"))
    assertEquals("8", evalSuccess("2^3"))
    assertEquals("2", evalSuccess("log(100)"))
    assertEquals("1", evalSuccess("ln(e)"))
  }

  @Test
  fun errorCases() {
    assertEquals(CalcError.DivideByZero, evalError("10÷0"))
    assertEquals(CalcError.InvalidInput, evalError("√(−4)"))
    assertEquals(CalcError.InvalidInput, evalError("tan(90)", AngleMode.DEG))
    assertEquals(CalcError.InvalidInput, evalError("ln(0)"))
    assertEquals(CalcError.InvalidInput, evalError("(2.5)!"))
  }

  @Test
  fun displayFormattingAddsThousandsSeparators() {
    assertEquals("1,234,567.89+2,000", CalculatorEngine.formatForDisplay("1234567.89+2000"))
    assertEquals("", CalculatorEngine.formatForDisplay(""))
  }
}
