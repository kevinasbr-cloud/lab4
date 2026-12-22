package com.example.lab4

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pure Kotlin calculation engine implementing Windows Standard Calculator behavior
 * from scratch without third-party math or expression libraries.
 */
class CalculatorEngine {

    enum class Operator(val symbol: String) {
        ADD("+"),
        SUBTRACT("−"),
        MULTIPLY("×"),
        DIVIDE("÷")
    }

    enum class ErrorType {
        DIVIDE_BY_ZERO,
        INVALID_INPUT
    }

    data class HistoryEntry(
        val expression: String,
        val result: String
    )

    data class UiState(
        val display: String,
        val expression: String,
        val error: ErrorType?,
        val hasMemory: Boolean,
        val history: List<HistoryEntry>
    )

    data class Snapshot(
        val currentInput: String,
        val expressionText: String,
        val storedValue: Double?,
        val pendingOperator: Operator?,
        val lastOperator: Operator?,
        val lastOperand: Double?,
        val isNewEntry: Boolean,
        val error: ErrorType?,
        val memoryValue: Double,
        val hasMemory: Boolean,
        val justEvaluated: Boolean,
        val history: List<HistoryEntry>
    )

    private var currentInput: String = "0"
    private var expressionText: String = ""
    private var storedValue: Double? = null
    private var pendingOperator: Operator? = null
    private var lastOperator: Operator? = null
    private var lastOperand: Double? = null
    private var isNewEntry: Boolean = true
    private var hasRightOperand: Boolean = false
    private var error: ErrorType? = null
    private var memoryValue: Double = 0.0
    private var hasMemory: Boolean = false
    private var justEvaluated: Boolean = false
    private val historyList: MutableList<HistoryEntry> = mutableListOf()

    fun getState(): UiState = UiState(
        display = currentInput,
        expression = expressionText,
        error = error,
        hasMemory = hasMemory,
        history = historyList.toList()
    )

    fun getSnapshot(): Snapshot = Snapshot(
        currentInput = currentInput,
        expressionText = expressionText,
        storedValue = storedValue,
        pendingOperator = pendingOperator,
        lastOperator = lastOperator,
        lastOperand = lastOperand,
        isNewEntry = isNewEntry,
        error = error,
        memoryValue = memoryValue,
        hasMemory = hasMemory,
        justEvaluated = justEvaluated,
        history = historyList.toList()
    )

    fun restoreSnapshot(snapshot: Snapshot) {
        currentInput = snapshot.currentInput
        expressionText = snapshot.expressionText
        storedValue = snapshot.storedValue
        pendingOperator = snapshot.pendingOperator
        lastOperator = snapshot.lastOperator
        lastOperand = snapshot.lastOperand
        isNewEntry = snapshot.isNewEntry
        hasRightOperand = !snapshot.isNewEntry
        error = snapshot.error
        memoryValue = snapshot.memoryValue
        hasMemory = snapshot.hasMemory
        justEvaluated = snapshot.justEvaluated
        historyList.clear()
        historyList.addAll(snapshot.history)
    }

    fun onDigit(digit: String) {
        if (digit.length != 1 || digit[0] !in '0'..'9') return
        if (error != null) {
            clearAll()
        }
        if (isNewEntry) {
            if (justEvaluated) {
                expressionText = ""
                justEvaluated = false
            }
            currentInput = digit
            isNewEntry = false
        } else if (currentInput == "0") {
            currentInput = digit
        } else if (currentInput == "-0") {
            currentInput = "-$digit"
        } else {
            val digitCount = currentInput.count { it.isDigit() }
            if (digitCount < MAX_INPUT_DIGITS) {
                currentInput += digit
            }
        }
        hasRightOperand = true
    }

    fun onDecimal() {
        if (error != null) {
            clearAll()
        }
        if (isNewEntry) {
            if (justEvaluated) {
                expressionText = ""
                justEvaluated = false
            }
            currentInput = "0."
            isNewEntry = false
        } else if (!currentInput.contains('.')) {
            currentInput += "."
        }
        hasRightOperand = true
    }

    fun onBackspace() {
        if (error != null) {
            clearAll()
            return
        }
        if (isNewEntry) return
        currentInput = if (currentInput.length <= 1 || (currentInput.length == 2 && currentInput.startsWith('-'))) {
            "0"
        } else {
            currentInput.dropLast(1)
        }
    }

    fun onClearEntry() {
        if (error != null) {
            clearAll()
            return
        }
        currentInput = "0"
        isNewEntry = true
        hasRightOperand = false
    }

    fun clearAll() {
        currentInput = "0"
        expressionText = ""
        storedValue = null
        pendingOperator = null
        lastOperator = null
        lastOperand = null
        isNewEntry = true
        hasRightOperand = false
        error = null
        justEvaluated = false
    }

    fun onNegate() {
        if (error != null) return
        val value = parseCurrent()
        if (value == 0.0) {
            currentInput = "0"
            return
        }
        currentInput = formatNumber(-value)
    }

    fun onOperator(operator: Operator) {
        if (error != null) return
        val currentValue = parseCurrent()

        if (pendingOperator != null && storedValue != null && hasRightOperand) {
            val computed = applyBinary(storedValue!!, currentValue, pendingOperator!!)
            if (computed == null) {
                return
            }
            storedValue = computed
            currentInput = formatNumber(computed)
        } else {
            storedValue = currentValue
        }

        pendingOperator = operator
        expressionText = "${formatNumber(storedValue!!)} ${operator.symbol}"
        isNewEntry = true
        hasRightOperand = false
        justEvaluated = false
    }

    fun onEquals() {
        if (error != null) return

        val op = pendingOperator
        val left = storedValue
        if (op != null && left != null) {
            val right = parseCurrent()
            val result = applyBinary(left, right, op) ?: return
            val formattedLeft = formatNumber(left)
            val formattedRight = formatNumber(right)
            val formattedResult = formatNumber(result)
            val expr = "$formattedLeft ${op.symbol} $formattedRight ="

            expressionText = expr
            currentInput = formattedResult
            addHistory(expr, formattedResult)

            lastOperator = op
            lastOperand = right
            storedValue = null
            pendingOperator = null
            isNewEntry = true
            hasRightOperand = false
            justEvaluated = true
        } else if (lastOperator != null && lastOperand != null) {
            val currentLeft = parseCurrent()
            val repeatOp = lastOperator!!
            val repeatRight = lastOperand!!
            val result = applyBinary(currentLeft, repeatRight, repeatOp) ?: return
            val formattedLeft = formatNumber(currentLeft)
            val formattedRight = formatNumber(repeatRight)
            val formattedResult = formatNumber(result)
            val expr = "$formattedLeft ${repeatOp.symbol} $formattedRight ="

            expressionText = expr
            currentInput = formattedResult
            addHistory(expr, formattedResult)

            isNewEntry = true
            hasRightOperand = false
            justEvaluated = true
        } else {
            val current = parseCurrent()
            val formatted = formatNumber(current)
            val expr = "$formatted ="
            expressionText = expr
            currentInput = formatted
            isNewEntry = true
            hasRightOperand = false
            justEvaluated = true
        }
    }

    fun onPercent() {
        if (error != null) return
        val current = parseCurrent()
        val result = if (pendingOperator != null && storedValue != null) {
            val base = storedValue!!
            if (pendingOperator == Operator.ADD || pendingOperator == Operator.SUBTRACT) {
                base * (current / 100.0)
            } else {
                current / 100.0
            }
        } else {
            current / 100.0
        }
        if (!result.isFinite()) {
            val expr = if (pendingOperator != null && storedValue != null) {
                "${formatNumber(storedValue!!)} ${pendingOperator!!.symbol} ${formatNumber(current)}%"
            } else {
                "${formatNumber(current)}%"
            }
            triggerError(ErrorType.INVALID_INPUT, expr)
            return
        }
        val formatted = formatNumber(result)
        currentInput = formatted
        expressionText = if (pendingOperator != null && storedValue != null) {
            "${formatNumber(storedValue!!)} ${pendingOperator!!.symbol} $formatted"
        } else {
            formatted
        }
        isNewEntry = false
        hasRightOperand = true
    }

    fun onReciprocal() {
        if (error != null) return
        val value = parseCurrent()
        if (value == 0.0) {
            triggerError(ErrorType.DIVIDE_BY_ZERO, "1/(0)")
            return
        }
        val result = 1.0 / value
        if (!result.isFinite()) {
            triggerError(ErrorType.INVALID_INPUT, "1/(${formatNumber(value)})")
            return
        }
        val formattedArg = formatNumber(value)
        val formattedResult = formatNumber(result)
        val expr = "1/($formattedArg)"
        currentInput = formattedResult
        expressionText = expr
        addHistory("$expr =", formattedResult)
        isNewEntry = true
        hasRightOperand = true
        justEvaluated = pendingOperator == null
    }

    fun onSquare() {
        if (error != null) return
        val value = parseCurrent()
        val result = value * value
        if (!result.isFinite()) {
            triggerError(ErrorType.INVALID_INPUT, "sqr(${formatNumber(value)})")
            return
        }
        val formattedArg = formatNumber(value)
        val formattedResult = formatNumber(result)
        val expr = "sqr($formattedArg)"
        currentInput = formattedResult
        expressionText = expr
        addHistory("$expr =", formattedResult)
        isNewEntry = true
        hasRightOperand = true
        justEvaluated = pendingOperator == null
    }

    fun onSquareRoot() {
        if (error != null) return
        val value = parseCurrent()
        if (value < 0.0) {
            triggerError(ErrorType.INVALID_INPUT, "√(${formatNumber(value)})")
            return
        }
        val result = sqrt(value)
        val formattedArg = formatNumber(value)
        val formattedResult = formatNumber(result)
        val expr = "√($formattedArg)"
        currentInput = formattedResult
        expressionText = expr
        addHistory("$expr =", formattedResult)
        isNewEntry = true
        hasRightOperand = true
        justEvaluated = pendingOperator == null
    }

    fun onMemoryClear() {
        memoryValue = 0.0
        hasMemory = false
    }

    fun onMemoryRecall() {
        if (!hasMemory) return
        if (error != null) {
            clearAll()
        }
        currentInput = formatNumber(memoryValue)
        isNewEntry = true
        hasRightOperand = true
        justEvaluated = false
    }

    fun onMemoryAdd() {
        if (error != null) return
        memoryValue = if (hasMemory) memoryValue + parseCurrent() else parseCurrent()
        hasMemory = true
        isNewEntry = true
    }

    fun onMemorySubtract() {
        if (error != null) return
        memoryValue = if (hasMemory) memoryValue - parseCurrent() else -parseCurrent()
        hasMemory = true
        isNewEntry = true
    }

    fun onMemoryStore() {
        if (error != null) return
        memoryValue = parseCurrent()
        hasMemory = true
        isNewEntry = true
    }

    fun clearHistory() {
        historyList.clear()
    }

    fun loadHistoryResult(entry: HistoryEntry) {
        error = null
        currentInput = entry.result
        expressionText = ""
        pendingOperator = null
        storedValue = null
        isNewEntry = true
        hasRightOperand = false
        justEvaluated = true
    }

    private fun applyBinary(left: Double, right: Double, operator: Operator): Double? {
        val result = when (operator) {
            Operator.ADD -> left + right
            Operator.SUBTRACT -> left - right
            Operator.MULTIPLY -> left * right
            Operator.DIVIDE -> {
                if (right == 0.0) {
                    triggerError(
                        ErrorType.DIVIDE_BY_ZERO,
                        "${formatNumber(left)} ${operator.symbol} ${formatNumber(right)}"
                    )
                    return null
                }
                left / right
            }
        }
        if (!result.isFinite()) {
            triggerError(
                ErrorType.INVALID_INPUT,
                "${formatNumber(left)} ${operator.symbol} ${formatNumber(right)}"
            )
            return null
        }
        return result
    }

    private fun triggerError(type: ErrorType, expr: String) {
        error = type
        expressionText = expr
        storedValue = null
        pendingOperator = null
        isNewEntry = true
        hasRightOperand = false
        justEvaluated = false
    }

    private fun parseCurrent(): Double {
        return currentInput.toDoubleOrNull() ?: 0.0
    }

    private fun addHistory(expression: String, result: String) {
        historyList.add(0, HistoryEntry(expression, result))
        if (historyList.size > MAX_HISTORY_ITEMS) {
            historyList.removeAt(historyList.lastIndex)
        }
    }

    private fun formatNumber(value: Double): String {
        if (value == 0.0) return "0"
        val absVal = abs(value)
        if (absVal >= 1e15 || absVal < 1e-10) {
            return String.format(Locale.US, "%.8E", value)
                .replace(Regex("\\.?0+E"), "E")
                .replace("E+", "E")
        }
        return BigDecimal.valueOf(value)
            .setScale(12, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }

    companion object {
        private const val MAX_INPUT_DIGITS = 16
        private const val MAX_HISTORY_ITEMS = 50
    }
}
