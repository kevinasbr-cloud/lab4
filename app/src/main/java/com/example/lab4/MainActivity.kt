package com.example.lab4

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private val engine = CalculatorEngine()
    private lateinit var historyAdapter: HistoryAdapter

    private lateinit var tvExpression: TextView
    private lateinit var tvDisplay: TextView
    private lateinit var btnMc: MaterialButton
    private lateinit var btnMr: MaterialButton
    private lateinit var historyOverlay: View
    private lateinit var historyPanel: MaterialCardView
    private lateinit var rvHistory: RecyclerView
    private lateinit var tvHistoryEmpty: TextView
    private lateinit var btnClearHistory: ImageButton

    private var isHistoryVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupHistory()
        setupButtons()
        setupBackNavigation()

        if (savedInstanceState != null) {
            restoreState(savedInstanceState)
        }

        render()
        updateHistoryVisibility()
    }

    private fun bindViews() {
        tvExpression = findViewById(R.id.tvExpression)
        tvDisplay = findViewById(R.id.tvDisplay)
        btnMc = findViewById(R.id.btnMc)
        btnMr = findViewById(R.id.btnMr)
        historyOverlay = findViewById(R.id.historyOverlay)
        historyPanel = findViewById(R.id.historyPanel)
        rvHistory = findViewById(R.id.rvHistory)
        tvHistoryEmpty = findViewById(R.id.tvHistoryEmpty)
        btnClearHistory = findViewById(R.id.btnClearHistory)
    }

    private fun setupHistory() {
        historyAdapter = HistoryAdapter { entry ->
            engine.loadHistoryResult(entry)
            isHistoryVisible = false
            render()
            updateHistoryVisibility()
        }
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = historyAdapter

        findViewById<ImageButton>(R.id.btnHistoryToggle).setOnClickListener {
            isHistoryVisible = !isHistoryVisible
            updateHistoryVisibility()
        }

        historyOverlay.setOnClickListener {
            isHistoryVisible = false
            updateHistoryVisibility()
        }

        historyPanel.setOnClickListener {
            // Consume clicks inside the panel so they don't dismiss the overlay.
        }

        btnClearHistory.setOnClickListener {
            engine.clearHistory()
            render()
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isHistoryVisible) {
                    isHistoryVisible = false
                    updateHistoryVisibility()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun setupButtons() {
        val digitMap = mapOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )
        for ((id, digit) in digitMap) {
            findViewById<MaterialButton>(id).setOnClickListener {
                engine.onDigit(digit)
                render()
            }
        }

        findViewById<MaterialButton>(R.id.btnDecimal).setOnClickListener {
            engine.onDecimal()
            render()
        }
        findViewById<MaterialButton>(R.id.btnNegate).setOnClickListener {
            engine.onNegate()
            render()
        }
        findViewById<MaterialButton>(R.id.btnBackspace).setOnClickListener {
            engine.onBackspace()
            render()
        }
        findViewById<MaterialButton>(R.id.btnCe).setOnClickListener {
            engine.onClearEntry()
            render()
        }
        findViewById<MaterialButton>(R.id.btnC).setOnClickListener {
            engine.clearAll()
            render()
        }

        // Binary operators
        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener {
            engine.onOperator(CalculatorEngine.Operator.ADD)
            render()
        }
        findViewById<MaterialButton>(R.id.btnSubtract).setOnClickListener {
            engine.onOperator(CalculatorEngine.Operator.SUBTRACT)
            render()
        }
        findViewById<MaterialButton>(R.id.btnMultiply).setOnClickListener {
            engine.onOperator(CalculatorEngine.Operator.MULTIPLY)
            render()
        }
        findViewById<MaterialButton>(R.id.btnDivide).setOnClickListener {
            engine.onOperator(CalculatorEngine.Operator.DIVIDE)
            render()
        }
        findViewById<MaterialButton>(R.id.btnEquals).setOnClickListener {
            engine.onEquals()
            render()
        }

        // Unary / scientific row
        findViewById<MaterialButton>(R.id.btnPercent).setOnClickListener {
            engine.onPercent()
            render()
        }
        findViewById<MaterialButton>(R.id.btnReciprocal).setOnClickListener {
            engine.onReciprocal()
            render()
        }
        findViewById<MaterialButton>(R.id.btnSquare).setOnClickListener {
            engine.onSquare()
            render()
        }
        findViewById<MaterialButton>(R.id.btnSqrt).setOnClickListener {
            engine.onSquareRoot()
            render()
        }

        // Memory row
        btnMc.setOnClickListener {
            engine.onMemoryClear()
            render()
        }
        btnMr.setOnClickListener {
            engine.onMemoryRecall()
            render()
        }
        findViewById<MaterialButton>(R.id.btnMPlus).setOnClickListener {
            engine.onMemoryAdd()
            render()
        }
        findViewById<MaterialButton>(R.id.btnMMinus).setOnClickListener {
            engine.onMemorySubtract()
            render()
        }
        findViewById<MaterialButton>(R.id.btnMs).setOnClickListener {
            engine.onMemoryStore()
            render()
        }
    }

    private fun render() {
        val state = engine.getState()
        tvExpression.text = state.expression
        tvDisplay.text = when (state.error) {
            CalculatorEngine.ErrorType.DIVIDE_BY_ZERO -> getString(R.string.error_divide_by_zero)
            CalculatorEngine.ErrorType.INVALID_INPUT -> getString(R.string.error_invalid_input)
            null -> state.display
        }

        btnMc.isEnabled = state.hasMemory
        btnMr.isEnabled = state.hasMemory

        historyAdapter.submitList(state.history)
        val hasHistory = state.history.isNotEmpty()
        tvHistoryEmpty.visibility = if (hasHistory) View.GONE else View.VISIBLE
        rvHistory.visibility = if (hasHistory) View.VISIBLE else View.GONE
        btnClearHistory.visibility = if (hasHistory) View.VISIBLE else View.INVISIBLE
    }

    private fun updateHistoryVisibility() {
        historyOverlay.visibility = if (isHistoryVisible) View.VISIBLE else View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val snap = engine.getSnapshot()
        outState.putString(KEY_CURRENT_INPUT, snap.currentInput)
        outState.putString(KEY_EXPRESSION, snap.expressionText)
        outState.putBoolean(KEY_HAS_STORED, snap.storedValue != null)
        snap.storedValue?.let { outState.putDouble(KEY_STORED_VALUE, it) }
        outState.putString(KEY_PENDING_OP, snap.pendingOperator?.name)
        outState.putString(KEY_LAST_OP, snap.lastOperator?.name)
        outState.putBoolean(KEY_HAS_LAST_OPERAND, snap.lastOperand != null)
        snap.lastOperand?.let { outState.putDouble(KEY_LAST_OPERAND, it) }
        outState.putBoolean(KEY_IS_NEW_ENTRY, snap.isNewEntry)
        outState.putString(KEY_ERROR, snap.error?.name)
        outState.putDouble(KEY_MEMORY_VALUE, snap.memoryValue)
        outState.putBoolean(KEY_HAS_MEMORY, snap.hasMemory)
        outState.putBoolean(KEY_JUST_EVALUATED, snap.justEvaluated)
        outState.putBoolean(KEY_HISTORY_VISIBLE, isHistoryVisible)

        outState.putStringArrayList(
            KEY_HISTORY_EXPRESSIONS,
            ArrayList(snap.history.map { it.expression })
        )
        outState.putStringArrayList(
            KEY_HISTORY_RESULTS,
            ArrayList(snap.history.map { it.result })
        )
    }

    private fun restoreState(savedInstanceState: Bundle) {
        val expressions = savedInstanceState.getStringArrayList(KEY_HISTORY_EXPRESSIONS).orEmpty()
        val results = savedInstanceState.getStringArrayList(KEY_HISTORY_RESULTS).orEmpty()
        val history = expressions.zip(results) { expr, res ->
            CalculatorEngine.HistoryEntry(expr, res)
        }

        val pendingOpName = savedInstanceState.getString(KEY_PENDING_OP)
        val lastOpName = savedInstanceState.getString(KEY_LAST_OP)
        val errorName = savedInstanceState.getString(KEY_ERROR)

        val snapshot = CalculatorEngine.Snapshot(
            currentInput = savedInstanceState.getString(KEY_CURRENT_INPUT, getString(R.string.default_display)),
            expressionText = savedInstanceState.getString(KEY_EXPRESSION, ""),
            storedValue = if (savedInstanceState.getBoolean(KEY_HAS_STORED, false)) {
                savedInstanceState.getDouble(KEY_STORED_VALUE)
            } else {
                null
            },
            pendingOperator = pendingOpName?.let { runCatching { CalculatorEngine.Operator.valueOf(it) }.getOrNull() },
            lastOperator = lastOpName?.let { runCatching { CalculatorEngine.Operator.valueOf(it) }.getOrNull() },
            lastOperand = if (savedInstanceState.getBoolean(KEY_HAS_LAST_OPERAND, false)) {
                savedInstanceState.getDouble(KEY_LAST_OPERAND)
            } else {
                null
            },
            isNewEntry = savedInstanceState.getBoolean(KEY_IS_NEW_ENTRY, true),
            error = errorName?.let { runCatching { CalculatorEngine.ErrorType.valueOf(it) }.getOrNull() },
            memoryValue = savedInstanceState.getDouble(KEY_MEMORY_VALUE, 0.0),
            hasMemory = savedInstanceState.getBoolean(KEY_HAS_MEMORY, false),
            justEvaluated = savedInstanceState.getBoolean(KEY_JUST_EVALUATED, false),
            history = history
        )
        engine.restoreSnapshot(snapshot)
        isHistoryVisible = savedInstanceState.getBoolean(KEY_HISTORY_VISIBLE, false)
    }

    companion object {
        private const val KEY_CURRENT_INPUT = "current_input"
        private const val KEY_EXPRESSION = "expression"
        private const val KEY_HAS_STORED = "has_stored"
        private const val KEY_STORED_VALUE = "stored_value"
        private const val KEY_PENDING_OP = "pending_op"
        private const val KEY_LAST_OP = "last_op"
        private const val KEY_HAS_LAST_OPERAND = "has_last_operand"
        private const val KEY_LAST_OPERAND = "last_operand"
        private const val KEY_IS_NEW_ENTRY = "is_new_entry"
        private const val KEY_ERROR = "error"
        private const val KEY_MEMORY_VALUE = "memory_value"
        private const val KEY_HAS_MEMORY = "has_memory"
        private const val KEY_JUST_EVALUATED = "just_evaluated"
        private const val KEY_HISTORY_VISIBLE = "history_visible"
        private const val KEY_HISTORY_EXPRESSIONS = "history_expressions"
        private const val KEY_HISTORY_RESULTS = "history_results"
    }
}
