
import androidx.compose.runtime.*
import org.cerion.symcalc.expression.ErrorExpr
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.number.Integer
import org.cerion.symcalc.number.RealBigDec
import org.cerion.symcalc.number.RealDouble

private const val EXPR_PLACEHOLDER = "<EXPR>"

// Input text of keys that insert a word like "Sin(" or "Pi", longest first so "Log10(" is checked before "Log("
private val multiCharInputs = Key.values()
    .filter { it.startsOperand }
    .map { it.inputValue() }
    .filter { it.length > 1 }
    .sortedByDescending { it.length }

class MainViewModel(initialDisplay: String = "") {
    private var _input by mutableStateOf<String>(initialDisplay)

    val display = derivedStateOf {
        val it = _input
        if (it.startsWith(EXPR_PLACEHOLDER)) {
            val remaining = it.replace(EXPR_PLACEHOLDER, "")
            exprToString(lastExpr!!) + remaining
        }
        else
            it
    }

    private var _preview by mutableStateOf("")
    val preview: State<String> = derivedStateOf {
        _preview
    }

    private var _mathText by mutableStateOf("")
    val mathText: State<String> = derivedStateOf {
        _mathText
    }

    private var lastExpr: Expr? = null

    init {
        if (initialDisplay.isNotEmpty()) {
            refreshDerivedText()
        }
    }

    fun clear() {
        _input = ""
        _preview = ""
        _mathText = ""
    }

    fun onKey(key: Key) {

        when(key) {
            Key.DEL -> {
                _input = when {
                    // Result is a single value, nothing to partially delete
                    _input == EXPR_PLACEHOLDER -> ""
                    _input.isEmpty() -> ""
                    else -> {
                        // "Sin(" and "Pi" are entered with one key so are removed as one
                        val token = multiCharInputs.firstOrNull { _input.endsWith(it) }
                        _input.dropLast(token?.length ?: 1)
                    }
                }
            }
            Key.CLEAR -> {
                clear()
            }
            Key.EVAL -> {
                val result = eval()

                if (result.isError)
                    _preview = result.toString()
                else {
                    lastExpr = result
                    _input = EXPR_PLACEHOLDER
                    _preview = ""
                }
            }
            Key.NOOP -> {
                // Nothing
            }
            else -> {
                // A value typed straight after a result starts a new calculation, an operator continues from it
                _input = if (_input == EXPR_PLACEHOLDER && key.startsOperand)
                    key.inputValue()
                else
                    _input + key.inputValue()
                //println("updated = " + _input)
            }
        }

        if (key != Key.EVAL) {
            refreshDerivedText()
        }
    }

    fun onTextInput(displayInput: String) {
        _input = if (_input.startsWith(EXPR_PLACEHOLDER) && lastExpr != null) {
            val exprText = exprToString(lastExpr!!)
            if (displayInput.startsWith(exprText))
                EXPR_PLACEHOLDER + displayInput.removePrefix(exprText)
            else
                displayInput
        } else {
            displayInput
        }

        refreshDerivedText()
    }

    fun directInput(input: String) {
        onKey(Key.CLEAR)
        _input = _input!! + input
        onKey(Key.NOOP)
    }

    private fun refreshDerivedText() {
        if (_input.isEmpty()) {
            _preview = ""
            _mathText = ""
            return
        }

        // On error the input is incomplete, keep showing the last valid preview
        val inputEval = eval()
        if (!inputEval.isError) {
            val previewStr = exprToString(inputEval)
            _mathText = parseInput().toLatex()
            // Nothing to preview when the input is already just the value
            _preview = if (previewStr != display.value) previewStr else ""
        }
    }

    private fun exprToString(expr: Expr): String {
        val e = when(expr) {
            is ErrorExpr -> expr
            is Integer -> expr
            else -> expr.eval(Expr.MachinePrecision)
        }

        return when (e) {
            is RealBigDec -> e.toString().split("`")[0]
            // Whole valued reals show as 4 rather than 4.0
            is RealDouble -> e.toString().removeSuffix(".0")
            else -> e.toString()
        }
    }

    private fun eval(): Expr = parseInput().eval()

    private fun parseInput(): Expr {
        val input = closeBrackets(_input)

        return if (input.startsWith(EXPR_PLACEHOLDER)) {
            val remaining = input.replace(EXPR_PLACEHOLDER, "")
            Expr.parse(lastExpr!!, remaining)
        }
        else {
            Expr.parse(input)
        }
    }

    /** Calculators allow brackets to be left open "(3+1" the parser does not, so add any that are missing */
    private fun closeBrackets(input: String): String {
        val missing = input.count { it == '(' } - input.count { it == ')' }
        return if (missing > 0) input + ")".repeat(missing) else input
    }
}
