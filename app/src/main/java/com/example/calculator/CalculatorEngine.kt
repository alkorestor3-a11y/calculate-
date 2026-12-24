package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent math expression evaluator.
 * Supports operator precedence, implicit multiplication, smart percentages,
 * parentheses auto-closing, factorial, powers, roots, logs, and trig functions.
 */
object CalculatorEngine {

  private val sciSymbols = DecimalFormatSymbols(Locale.US)
  private val sciFormatter = DecimalFormat("0.######E0", sciSymbols)

  fun evaluate(rawExpression: String, angleMode: AngleMode = AngleMode.DEG): EvaluationResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return EvaluationResult.Empty

    val normalized = normalizeExpression(trimmed)
    if (normalized.isEmpty()) return EvaluationResult.Empty

    return try {
      val tokens = tokenize(normalized)
      if (tokens.isEmpty()) return EvaluationResult.Empty

      val parser = Parser(tokens, angleMode)
      val value = parser.parseExpression()
      if (parser.hasMore()) {
        return EvaluationResult.Error(CalcError.SyntaxError)
      }

      if (value.isNaN()) return EvaluationResult.Error(CalcError.InvalidInput)
      if (value.isInfinite()) return EvaluationResult.Error(CalcError.Overflow)

      val cleanValue = if (abs(value) < 1e-14) 0.0 else value
      EvaluationResult.Success(cleanValue, formatNumber(cleanValue))
    } catch (e: DivideByZeroException) {
      EvaluationResult.Error(CalcError.DivideByZero)
    } catch (e: InvalidInputException) {
      EvaluationResult.Error(CalcError.InvalidInput)
    } catch (e: OverflowException) {
      EvaluationResult.Error(CalcError.Overflow)
    } catch (_: SyntaxException) {
      EvaluationResult.Error(CalcError.SyntaxError)
    }
  }

  /**
   * Formats a number without floating-point artifacts (e.g. 0.30000000000000004 -> "0.3").
   * Output uses standard ASCII digits and '.' with no thousands separators so it can be re-parsed.
   */
  fun formatNumber(value: Double): String {
    if (value == 0.0) return "0"
    if (value.isNaN() || value.isInfinite()) return ""

    val absVal = abs(value)
    if (absVal >= 1e12 || (absVal > 0.0 && absVal < 1e-9)) {
      return sciFormatter.format(value).replace("E", "e")
    }

    // Round to 12 significant digits to eliminate IEEE-754 representation noise
    val rounded =
      BigDecimal.valueOf(value)
        .round(MathContext(12, RoundingMode.HALF_UP))
        .stripTrailingZeros()

    return if (rounded.compareTo(BigDecimal.ZERO) == 0) {
      "0"
    } else {
      rounded.toPlainString()
    }
  }

  /**
   * Adds thin thousands separators for display readability without changing operators or decimals.
   */
  fun formatForDisplay(expression: String): String {
    if (expression.isEmpty()) return ""
    val sb = StringBuilder(expression.length + 8)
    var i = 0
    while (i < expression.length) {
      val ch = expression[i]
      if (ch.isDigit() || ch == '.') {
        val start = i
        while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
          i++
        }
        // Check if part of scientific notation e.g. 1e+12 or 1e-5
        val token = expression.substring(start, i)
        sb.append(formatNumericToken(token))
      } else {
        sb.append(ch)
        i++
      }
    }
    return sb.toString()
  }

  private fun formatNumericToken(token: String): String {
    val dotIndex = token.indexOf('.')
    val intPart = if (dotIndex >= 0) token.substring(0, dotIndex) else token
    val fracPart = if (dotIndex >= 0) token.substring(dotIndex) else ""
    if (intPart.length <= 3) return token

    val out = StringBuilder(intPart.length + intPart.length / 3)
    var count = 0
    for (idx in intPart.length - 1 downTo 0) {
      if (count > 0 && count % 3 == 0) out.append(',')
      out.append(intPart[idx])
      count++
    }
    return out.reverse().toString() + fracPart
  }

  private fun normalizeExpression(input: String): String {
    var s =
      input
        .replace('×', '*')
        .replace('÷', '/')
        .replace('−', '-')
        .replace(",", "")
        .replace("²", "^2")

    // Trim trailing dangling operators/decimal for smooth live preview
    while (s.isNotEmpty() && s.last() in listOf('+', '-', '*', '/', '^', '.')) {
      s = s.dropLast(1)
    }

    // Balance unmatched opening parentheses automatically
    val openCount = s.count { it == '(' }
    val closeCount = s.count { it == ')' }
    if (openCount > closeCount) {
      s += ")".repeat(openCount - closeCount)
    }
    return s
  }

  private sealed interface Token {
    data class Number(val value: Double) : Token

    data class Op(val symbol: Char) : Token

    data class Func(val name: String) : Token

    data object LParen : Token

    data object RParen : Token

    data object Percent : Token

    data object Factorial : Token
  }

  private fun tokenize(input: String): List<Token> {
    val raw = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var hasDot = false
          while (i < input.length) {
            val c = input[i]
            if (c.isDigit()) {
              i++
            } else if (c == '.' && !hasDot) {
              hasDot = true
              i++
            } else if (
              (c == 'e' || c == 'E') &&
                i > start &&
                i + 1 < input.length &&
                (input[i + 1].isDigit() ||
                  ((input[i + 1] == '+' || input[i + 1] == '-') &&
                    i + 2 < input.length &&
                    input[i + 2].isDigit()))
            ) {
              i++
              if (input[i] == '+' || input[i] == '-') i++
            } else {
              break
            }
          }
          val numStr = input.substring(start, i)
          val num = numStr.toDoubleOrNull() ?: throw SyntaxException()
          raw.add(Token.Number(num))
        }
        ch == 'π' -> {
          raw.add(Token.Number(PI))
          i++
        }
        ch == 'e' -> {
          raw.add(Token.Number(Math.E))
          i++
        }
        ch == '√' -> {
          raw.add(Token.Func("sqrt"))
          i++
        }
        ch == '(' -> {
          raw.add(Token.LParen)
          i++
        }
        ch == ')' -> {
          raw.add(Token.RParen)
          i++
        }
        ch == '%' -> {
          raw.add(Token.Percent)
          i++
        }
        ch == '!' -> {
          raw.add(Token.Factorial)
          i++
        }
        ch in listOf('+', '-', '*', '/', '^') -> {
          raw.add(Token.Op(ch))
          i++
        }
        ch.isLetter() -> {
          val start = i
          while (i < input.length && input[i].isLetter()) i++
          val word = input.substring(start, i).lowercase(Locale.US)
          if (
            word in
              listOf("sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "exp")
          ) {
            raw.add(Token.Func(word))
          } else {
            throw SyntaxException()
          }
        }
        else -> throw SyntaxException()
      }
    }

    // Insert implicit multiplication tokens where appropriate:
    // e.g. 2(3) -> 2*(3), (2)(3) -> (2)*(3), 2π -> 2*π, 3sin(30) -> 3*sin(30), 2!3 -> 2!*3
    val result = mutableListOf<Token>()
    for (token in raw) {
      val prev = result.lastOrNull()
      if (prev != null && needsImplicitMultiply(prev, token)) {
        result.add(Token.Op('*'))
      }
      result.add(token)
    }
    return result
  }

  private fun needsImplicitMultiply(prev: Token, next: Token): Boolean {
    val prevEndsValue =
      prev is Token.Number ||
        prev is Token.RParen ||
        prev is Token.Percent ||
        prev is Token.Factorial
    val nextStartsValue =
      next is Token.Number || next is Token.LParen || next is Token.Func
    return prevEndsValue && nextStartsValue
  }

  private class Parser(private val tokens: List<Token>, private val angleMode: AngleMode) {
    private var pos = 0

    fun hasMore(): Boolean = pos < tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token = tokens[pos++]

    // expression := term (('+' | '-') term)*
    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val opToken = peek()
        if (opToken is Token.Op && (opToken.symbol == '+' || opToken.symbol == '-')) {
          consume()
          val isNextPercent = isStandalonePercentTerm()
          val right = parseTerm()
          left =
            if (isNextPercent) {
              // Smart percentage: 200 + 10% = 200 + (200 * 0.10) = 220
              if (opToken.symbol == '+') left + (left * right) else left - (left * right)
            } else {
              if (opToken.symbol == '+') left + right else left - right
            }
        } else {
          break
        }
      }
      return left
    }

    // Detects simple pattern: <Number> '%' (or unary sign <Number> '%') followed by end, ')', '+', '-'
    private fun isStandalonePercentTerm(): Boolean {
      var idx = pos
      while (tokens.getOrNull(idx) is Token.Op &&
        ((tokens[idx] as Token.Op).symbol == '+' || (tokens[idx] as Token.Op).symbol == '-')
      ) {
        idx++
      }
      val t1 = tokens.getOrNull(idx)
      val t2 = tokens.getOrNull(idx + 1)
      val t3 = tokens.getOrNull(idx + 2)
      return t1 is Token.Number &&
        t2 is Token.Percent &&
        (t3 == null ||
          t3 is Token.RParen ||
          (t3 is Token.Op && (t3.symbol == '+' || t3.symbol == '-')))
    }

    // term := unary (('*' | '/') unary)*
    private fun parseTerm(): Double {
      var left = parseUnary()
      while (true) {
        val opToken = peek()
        if (opToken is Token.Op && (opToken.symbol == '*' || opToken.symbol == '/')) {
          consume()
          val right = parseUnary()
          if (opToken.symbol == '*') {
            left *= right
          } else {
            if (right == 0.0) throw DivideByZeroException()
            left /= right
          }
        } else {
          break
        }
      }
      return left
    }

    // unary := ('+' | '-') unary | power
    private fun parseUnary(): Double {
      val token = peek()
      if (token is Token.Op && token.symbol == '+') {
        consume()
        return parseUnary()
      }
      if (token is Token.Op && token.symbol == '-') {
        consume()
        return -parseUnary()
      }
      return parsePower()
    }

    // power := postfix ('^' unary)? (right-associative)
    private fun parsePower(): Double {
      val base = parsePostfix()
      val opToken = peek()
      return if (opToken is Token.Op && opToken.symbol == '^') {
        consume()
        val exponent = parseUnary()
        val result = base.pow(exponent)
        if (result.isNaN()) throw InvalidInputException()
        if (result.isInfinite()) throw OverflowException()
        result
      } else {
        base
      }
    }

    // postfix := primary ('%' | '!')*
    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          Token.Percent -> {
            consume()
            value /= 100.0
          }
          Token.Factorial -> {
            consume()
            value = factorial(value)
          }
          else -> break
        }
      }
      return value
    }

    // primary := Number | Func unaryOrParen | '(' expression ')'
    private fun parsePrimary(): Double {
      val token = peek() ?: throw SyntaxException()
      return when (token) {
        is Token.Number -> {
          consume()
          token.value
        }
        is Token.Func -> {
          consume()
          val arg =
            if (peek() == Token.LParen) {
              consume()
              val inner = parseExpression()
              if (peek() == Token.RParen) consume()
              inner
            } else {
              parseUnary()
            }
          applyFunction(token.name, arg)
        }
        Token.LParen -> {
          consume()
          val inner = parseExpression()
          if (peek() == Token.RParen) consume()
          inner
        }
        else -> throw SyntaxException()
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      val result =
        when (name) {
          "sin" -> {
            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
            if (angleMode == AngleMode.DEG && arg % 180.0 == 0.0) 0.0 else sin(rad)
          }
          "cos" -> {
            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
            if (angleMode == AngleMode.DEG && abs(arg % 180.0) == 90.0) 0.0 else cos(rad)
          }
          "tan" -> {
            if (angleMode == AngleMode.DEG && abs(arg % 180.0) == 90.0) {
              throw InvalidInputException()
            }
            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
            if (angleMode == AngleMode.DEG && arg % 180.0 == 0.0) 0.0 else tan(rad)
          }
          "asin" -> {
            if (arg < -1.0 || arg > 1.0) throw InvalidInputException()
            val rad = asin(arg)
            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
          }
          "acos" -> {
            if (arg < -1.0 || arg > 1.0) throw InvalidInputException()
            val rad = acos(arg)
            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
          }
          "atan" -> {
            val rad = atan(arg)
            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
          }
          "sqrt" -> {
            if (arg < 0.0) throw InvalidInputException()
            sqrt(arg)
          }
          "ln" -> {
            if (arg <= 0.0) throw InvalidInputException()
            ln(arg)
          }
          "log" -> {
            if (arg <= 0.0) throw InvalidInputException()
            log10(arg)
          }
          "exp" -> exp(arg)
          else -> throw SyntaxException()
        }
      if (result.isNaN()) throw InvalidInputException()
      if (result.isInfinite()) throw OverflowException()
      return result
    }

    private fun factorial(n: Double): Double {
      if (n < 0.0 || n != kotlin.math.floor(n)) throw InvalidInputException()
      if (n > 170.0) throw OverflowException()
      var acc = 1.0
      for (k in 2..n.toInt()) {
        acc *= k
      }
      return acc
    }
  }

  private class DivideByZeroException : RuntimeException()

  private class InvalidInputException : RuntimeException()

  private class OverflowException : RuntimeException()

  private class SyntaxException : RuntimeException()
}
