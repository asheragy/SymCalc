import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Drives MainViewModel through onKey the same way the keypad does and checks what ends up on screen.
 * Only valid input is covered here, no error cases.
 *
 * Expected values are what a calculator user would expect to see, not necessarily what the
 * current implementation produces, so failures here are a mix of bugs and undecided behavior.
 */
class MainViewModelTest {

    @Test
    fun basicArithmetic() {
        assertResult("5", "5")
        assertResult("1234567890", "1234567890")
        assertResult("3", "1+2")
        assertResult("5", "8-3")
        assertResult("-1", "2-3")
        assertResult("42", "6*7")
        assertResult("2", "6/3")
        assertResult("1000", "999+1")
        assertResult("0", "123*0")
    }

    @Test
    fun orderOfOperations() {
        assertResult("14", "2+3*4")
        assertResult("10", "2*3+4")
        assertResult("7", "10-6/2")
        assertResult("5", "10-2-3")
        assertResult("1", "8/4/2")
        assertResult("20", "100/10*2")
        assertResult("3", "2*6/4")
        assertResult("6", "10-5+1")
        assertResult("5", "1+2*3-4/2")
        assertResult("18", "2*3^2")
        assertResult("18", "3^2*2")
        assertResult("2", "8/2^2")
        assertResult("50", "2+3*4^2")
        assertResult("512", "2^3^2")
        assertResult("256", "2^2^3")
        assertResult("18", "2*3^2", Key.NUM_2, Key.TIMES, Key.NUM_3, Key.SQUARE)
        assertResult("10", "3^2+1")
        assertResult("7", "3!+1")
        assertResult("12", "2*3!")
        assertResult("36", "3!^2")
        assertResult("64", "2^3!")
        assertResult("20", "5!/3!")
        assertResult("720", "3!!") // (3!)! not double factorial
    }

    @Test
    fun brackets() {
        assertResult("20", "(2+3)*4")
        assertResult("20", "4*(2+3)")
        assertResult("98", "2*(3+4)^2")
        assertResult("32", "2^(2+3)")
        assertResult("9", "10-(2-1)")
        assertResult("4", "8/(4/2)")
        assertResult("81", "((1+2)*3)^2")
        assertResult("5", "((5))")
        assertResult("120", "(2+3)!")
        assertResult("21", "(1+2)*(3+4)")
    }

    // Calculators normally close any open brackets when = is pressed
    @Test
    fun autoCloseBrackets() {
        assertResult("4", "(3+1")
        assertResult("14", "2*(3+(2*2")
        assertResult("4", "Sqrt(16")
    }

    @Test
    fun unaryMinus() {
        assertResult("-5", "-5")
        assertResult("-2", "-5+3")
        assertResult("-6", "2*-3")
        assertResult("-3", "6/-2")
        assertResult("5", "2--3")
        assertResult("-1", "2+-3")
        assertResult("-5", "-(2+3)")
        assertResult("4", "(-2)^2")
        assertResult("-9", "-3^2") // -(3^2)
        assertResult("1", "10-3^2")
        assertResult("0.5", "2^-1")
        assertResult("-6", "-3!")
        assertResult("6", "-2*-3")
    }

    @Test
    fun implicitMultiplication() {
        assertResult("14", "2(3+4)")
        assertResult("21", "(1+2)(3+4)")
        assertResult("14", "(3+4)2")
        assertResult("6.28318530717959", "2Pi")
        assertResult("6", "2Sqrt(9)")
        assertResult("6", "Sqrt(4)Sqrt(9)")
        assertResult("19", "1+2(3+4)^2/7+4")
    }

    @Test
    fun decimals() {
        assertResult("4", "1.5+2.5")
        assertResult("0.3", "0.1+0.2")
        assertResult("3.05", "8.05-5")
        assertResult("3", "1.5*2")
        assertResult("0.02", "0.1*0.2")
        assertResult("1", ".5+.5")
        assertResult("6", "5.+1")
        assertResult("3.14", "3.14")
        assertResult("0.125", "0.125")
    }

    // Integer division that isn't exact shows a decimal, not a fraction and not padded with zeros
    @Test
    fun divisionToDecimal() {
        assertResult("2.5", "10/4")
        assertResult("0.5", "1/2")
        assertResult("0.333333333333333", "1/3")
        assertResult("0.666666666666667", "2/3")
        assertResult("3.5", "7/2")
        assertResult("7", "7/2*2")
        assertResult("1", "1/3*3")
        assertResult("1", "1/2+1/3+1/6")
        assertResult("0.25", "0.5/2")
    }

    @Test
    fun largeAndSmallValues() {
        assertResult("1267650600228229401496703205376", "2^100")
        assertResult("2432902008176640000", "20!")
        assertResult("121932631112635269", "123456789*987654321")
        assertResult("1", "0!")
        assertResult("1", "5^0")
        assertResult("0.001", "10^-3")
    }

    @Test
    fun powersAndRoots() {
        assertResult("9", "3^2", Key.NUM_3, Key.SQUARE)
        assertResult("81", "3^2^2", Key.NUM_3, Key.SQUARE, Key.SQUARE)
        assertResult("25", "(2+3)^2")
        assertResult("4", "Sqrt(16)")
        assertResult("1.4142135623731", "Sqrt(2)")
        assertResult("5", "Sqrt(9+16)")
        assertResult("5", "Sqrt(16)+1")
        assertResult("2", "Sqrt(2)^2")
        assertResult("2", "Sqrt(2)*Sqrt(2)")
        assertResult("2", "Sqrt(Sqrt(16))")
        assertResult("0.5", "Sqrt(0.25)")
        assertResult("2", "4^(1/2)")
        assertResult("2", "4^0.5")
        assertResult("1.4142135623731", "2^0.5")
        assertResult("3", "27^(1/3)")
    }

    @Test
    fun constants() {
        assertResult("3.14159265358979", "Pi")
        assertResult("2.71828182845905", "E")
        assertResult("6.28318530717959", "2*Pi")
        assertResult("4.14159265358979", "Pi+1")
        assertResult("9.86960440108936", "Pi^2")
        assertResult("1", "Pi/Pi")
        assertResult("7.38905609893065", "E^2")
        assertResult("1", "E^0")
    }

    @Test
    fun trig() {
        assertResult("0", "Sin(0)")
        assertResult("1", "Cos(0)")
        assertResult("0", "Tan(0)")
        assertResult("0", "Sin(Pi)")
        assertResult("-1", "Cos(Pi)")
        assertResult("1", "Sin(Pi/2)")
        assertResult("0", "Cos(Pi/2)")
        assertResult("1", "Tan(Pi/4)")
        assertResult("0.5", "Sin(Pi/6)")
        assertResult("0.5", "Cos(Pi/3)")
        assertResult("0.707106781186548", "Sin(Pi/4)")
        assertResult("0.841470984807897", "Sin(1)")
        assertResult("0.877582561890373", "Cos(0.5)")
        assertResult("1", "Sin(1)^2+Cos(1)^2")
        assertResult("3", "1+2*Cos(0)")
        assertResult("1", "Cos(Sin(0))")
    }

    @Test
    fun logs() {
        assertResult("1", "Log(E)")
        assertResult("0", "Log(1)")
        assertResult("0.693147180559945", "Log(2)")
        assertResult("3", "Log(E^3)")
        assertResult("5", "E^Log(5)")
        assertResult("2", "Log10(100)")
        assertResult("3", "Log10(1000)")
        assertResult("0", "Log10(1)")
        assertResult("0.301029995663981", "Log10(2)")
        assertResult("-1", "Log10(0.1)")
        assertResult("5", "Log10(100)+3")
    }

    @Test
    fun previewUpdatesWhileTyping() {
        val vm = MainViewModel()
        vm.type("1+2")
        assertEquals("1+2", vm.display.value)
        assertEquals("3", vm.preview.value)

        vm.type("*4")
        assertEquals("1+2*4", vm.display.value)
        assertEquals("9", vm.preview.value)
    }

    @Test
    fun previewEmptyForPlainNumber() {
        val vm = MainViewModel()
        vm.type("42")
        assertEquals("42", vm.display.value)
        assertEquals("", vm.preview.value)
    }

    @Test
    fun previewKeepsLastValidResultWhileIncomplete() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.type("*")
        assertEquals("1+2*", vm.display.value)
        assertEquals("3", vm.preview.value)
    }

    @Test
    fun previewUsesDecimalFormat() {
        val vm = MainViewModel()
        vm.type("1/2")
        assertEquals("0.5", vm.preview.value)
    }

    @Test
    fun previewForFunctionOnceClosed() {
        val vm = MainViewModel()
        vm.type("Sqrt(16")
        vm.type(")")
        assertEquals("Sqrt(16)", vm.display.value)
        assertEquals("4", vm.preview.value)
    }

    @Test
    fun previewClearedAfterEval() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.onKey(Key.EVAL)
        assertEquals("3", vm.display.value)
        assertEquals("", vm.preview.value)
    }

    // Initial text goes through the same formatting as typed input
    @Test
    fun initialDisplayPreview() {
        val vm = MainViewModel("2 + 1/2")
        assertEquals("2 + 1/2", vm.display.value)
        assertEquals("2.5", vm.preview.value)
    }

    @Test
    fun initialDisplayEval() {
        val vm = MainViewModel("2+3*4")
        vm.onKey(Key.EVAL)
        assertEquals("14", vm.display.value)
    }

    @Test
    fun continueWithOperator() {
        val vm = evaluated("1+2")
        vm.type("+3")
        assertEquals("3+3", vm.display.value)
        assertEquals("6", vm.preview.value)
        vm.onKey(Key.EVAL)
        assertEquals("6", vm.display.value)
    }

    // Result is used as a single value, not spliced in as text: (1+2)*3 not 1+2*3
    @Test
    fun continueWithHigherPrecedenceOperator() {
        val vm = evaluated("1+2")
        vm.type("*3")
        vm.onKey(Key.EVAL)
        assertEquals("9", vm.display.value)
    }

    @Test
    fun continueNegativeResultSquared() {
        val vm = evaluated("2-5")
        vm.onKey(Key.SQUARE)
        vm.onKey(Key.EVAL)
        assertEquals("9", vm.display.value) // (-3)^2 not -(3^2)
    }

    @Test
    fun continueNegativeResultPower() {
        val vm = evaluated("2-4")
        vm.type("^3")
        vm.onKey(Key.EVAL)
        assertEquals("-8", vm.display.value)
    }

    @Test
    fun continueFractionResultSquared() {
        val vm = evaluated("1/2")
        vm.onKey(Key.SQUARE)
        vm.onKey(Key.EVAL)
        assertEquals("0.25", vm.display.value) // same value either way, next test tells (a/b)^n from a/(b^n)
    }

    @Test
    fun continueFractionResultPower() {
        val vm = evaluated("2/3")
        vm.type("^-1")
        vm.onKey(Key.EVAL)
        assertEquals("1.5", vm.display.value) // (2/3)^-1 not 2/(3^-1) = 6
    }

    @Test
    fun continueWithFactorial() {
        val vm = evaluated("1+2")
        vm.onKey(Key.FACTORIAL)
        vm.onKey(Key.EVAL)
        assertEquals("6", vm.display.value)
    }

    // Exact value is carried forward, not the rounded display text
    @Test
    fun continueKeepsExactValue() {
        val vm = evaluated("1/3")
        vm.type("*3")
        vm.onKey(Key.EVAL)
        assertEquals("1", vm.display.value)
    }

    @Test
    fun continueKeepsExactValue_irrational() {
        val vm = evaluated("Sqrt(2)")
        vm.onKey(Key.SQUARE)
        vm.onKey(Key.EVAL)
        assertEquals("2", vm.display.value)
    }

    @Test
    fun continueMultipleTimes() {
        val vm = evaluated("2*3")
        vm.type("+4")
        vm.onKey(Key.EVAL)
        vm.type("/5")
        vm.onKey(Key.EVAL)
        vm.type("^3")
        vm.onKey(Key.EVAL)
        assertEquals("8", vm.display.value)
    }

    @Test
    fun evalTwiceKeepsResult() {
        val vm = evaluated("1+2")
        vm.onKey(Key.EVAL)
        assertEquals("3", vm.display.value)
    }

    // Typing a number after a result starts a new calculation rather than appending to the result
    @Test
    fun digitAfterResultStartsNewInput() {
        val vm = evaluated("1+2")
        vm.type("5")
        assertEquals("5", vm.display.value)
        vm.type("*2")
        vm.onKey(Key.EVAL)
        assertEquals("10", vm.display.value)
    }

    @Test
    fun functionAfterResultStartsNewInput() {
        val vm = evaluated("1+2")
        vm.type("Sqrt(16)")
        vm.onKey(Key.EVAL)
        assertEquals("4", vm.display.value)
    }

    @Test
    fun delRemovesLastDigit() {
        val vm = MainViewModel()
        vm.type("123")
        vm.onKey(Key.DEL)
        assertEquals("12", vm.display.value)
    }

    @Test
    fun delThenContinue() {
        val vm = MainViewModel()
        vm.type("12")
        vm.onKey(Key.DEL)
        vm.type("+3")
        vm.onKey(Key.EVAL)
        assertEquals("4", vm.display.value)
    }

    @Test
    fun delRemovesOperand() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.onKey(Key.DEL)
        assertEquals("1+", vm.display.value)
        vm.type("3")
        assertEquals("1+3", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("4", vm.display.value)
    }

    @Test
    fun delRemovesOperator() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.onKey(Key.DEL)
        vm.onKey(Key.DEL)
        assertEquals("1", vm.display.value)
        vm.type("*5")
        vm.onKey(Key.EVAL)
        assertEquals("5", vm.display.value)
    }

    @Test
    fun delUpdatesPreview() {
        val vm = MainViewModel()
        vm.type("2*34")
        assertEquals("68", vm.preview.value)
        vm.onKey(Key.DEL)
        assertEquals("2*3", vm.display.value)
        assertEquals("6", vm.preview.value)
    }

    // Preview should not keep showing the result of an expression that is no longer on screen
    @Test
    fun delBackToPlainNumberClearsPreview() {
        val vm = MainViewModel()
        vm.type("2*3")
        vm.onKey(Key.DEL)
        vm.onKey(Key.DEL)
        assertEquals("2", vm.display.value)
        assertEquals("", vm.preview.value)
    }

    @Test
    fun delEverything() {
        val vm = MainViewModel()
        vm.type("1+2")
        repeat(3) { vm.onKey(Key.DEL) }
        assertEquals("", vm.display.value)
        assertEquals("", vm.preview.value)
    }

    @Test
    fun delOnEmptyInput() {
        val vm = MainViewModel()
        vm.onKey(Key.DEL)
        assertEquals("", vm.display.value)
        vm.type("7")
        vm.onKey(Key.EVAL)
        assertEquals("7", vm.display.value)
    }

    // A function key inserts "Sin(" as one unit so DEL should remove it as one unit
    @Test
    fun delRemovesWholeFunction() {
        val vm = MainViewModel()
        vm.type("2+")
        vm.onKey(Key.SIN)
        vm.onKey(Key.DEL)
        assertEquals("2+", vm.display.value)
    }

    @Test
    fun delRemovesWholeConstant() {
        val vm = MainViewModel()
        vm.type("2*")
        vm.onKey(Key.PI)
        vm.onKey(Key.DEL)
        assertEquals("2*", vm.display.value)
    }

    @Test
    fun delAfterContinuingFromResult() {
        val vm = evaluated("1+2")
        vm.type("+45")
        vm.onKey(Key.DEL)
        assertEquals("3+4", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("7", vm.display.value)
    }

    @Test
    fun clearResetsEverything() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.onKey(Key.CLEAR)
        assertEquals("", vm.display.value)
        assertEquals("", vm.preview.value)
        assertEquals("", vm.mathText.value)
    }

    @Test
    fun clearThenNewInput() {
        val vm = MainViewModel()
        vm.type("1+2")
        vm.onKey(Key.CLEAR)
        vm.type("4*5")
        assertEquals("4*5", vm.display.value)
        assertEquals("20", vm.preview.value)
        vm.onKey(Key.EVAL)
        assertEquals("20", vm.display.value)
    }

    @Test
    fun clearAfterResult() {
        val vm = evaluated("1+2")
        vm.onKey(Key.CLEAR)
        assertEquals("", vm.display.value)
        vm.type("4+5")
        vm.onKey(Key.EVAL)
        assertEquals("9", vm.display.value)
    }

    @Test
    fun clearInitialDisplay() {
        val vm = MainViewModel("2 + 1/2")
        vm.onKey(Key.CLEAR)
        assertEquals("", vm.display.value)
        assertEquals("", vm.preview.value)
    }

    @Test
    fun textInput() {
        val vm = MainViewModel()
        vm.onTextInput("2+3*4")
        assertEquals("2+3*4", vm.display.value)
        assertEquals("14", vm.preview.value)
        vm.onKey(Key.EVAL)
        assertEquals("14", vm.display.value)
    }

    @Test
    fun textInputWithSpaces() {
        val vm = MainViewModel()
        vm.onTextInput("2 + 3 * 4")
        assertEquals("2 + 3 * 4", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("14", vm.display.value)
    }

    @Test
    fun textInputThenKeys() {
        val vm = MainViewModel()
        vm.onTextInput("2+3")
        vm.type("*4")
        assertEquals("2+3*4", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("14", vm.display.value)
    }

    @Test
    fun textInputAppendedToResult() {
        val vm = evaluated("1+2")
        vm.onTextInput("3*4")
        assertEquals("3*4", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("12", vm.display.value)
    }

    @Test
    fun textInputReplacesResult() {
        val vm = evaluated("1+2")
        vm.onTextInput("7+1")
        assertEquals("7+1", vm.display.value)
        vm.onKey(Key.EVAL)
        assertEquals("8", vm.display.value)
    }

    // Result edited in the text field, "0.5" -> "0.52"
    @Test
    fun textInputEditsDecimalResult() {
        val vm = evaluated("1/2")
        val shown = vm.display.value
        vm.onTextInput(shown + "*4")
        vm.onKey(Key.EVAL)
        assertEquals("2", vm.display.value)
    }

    @Test
    fun directInput() {
        val vm = MainViewModel()
        vm.type("9*9")
        vm.directInput("2+3*4")
        assertEquals("2+3*4", vm.display.value)
        assertEquals("14", vm.preview.value)
    }

    /** Presses the keys for [input] followed by =, then checks the display */
    private fun assertResult(expected: String, input: String) {
        val vm = evaluated(input)
        assertEquals(expected, vm.display.value, "Result of $input")
    }

    /** Same but with explicit keys, [input] is what the display should read before = */
    private fun assertResult(expected: String, input: String, vararg keys: Key) {
        val vm = MainViewModel()
        keys.forEach { vm.onKey(it) }
        assertEquals(input, vm.display.value, "Display before =")
        vm.onKey(Key.EVAL)
        assertEquals(expected, vm.display.value, "Result of $input")
    }

    private fun evaluated(input: String): MainViewModel {
        val vm = MainViewModel()
        vm.type(input)
        assertEquals(input, vm.display.value, "Display before =")
        vm.onKey(Key.EVAL)
        return vm
    }

    /** Presses the keypad keys that produce [input], "Sin(Pi/2)" = SIN, PI, DIVIDE, NUM_2, BRACKET_RIGHT */
    private fun MainViewModel.type(input: String) {
        var remaining = input
        while (remaining.isNotEmpty()) {
            val (text, key) = inputKeys.firstOrNull { remaining.startsWith(it.first) }
                ?: throw IllegalArgumentException("No key for '$remaining'")
            onKey(key)
            remaining = remaining.removePrefix(text)
        }
    }

    // Longest first so "Log10(" is matched before "Log("
    private val inputKeys: List<Pair<String, Key>> = Key.entries
        .filter { it !in listOf(Key.DEL, Key.EVAL, Key.CLEAR, Key.DEBUG, Key.NOOP, Key.SQUARE) }
        .map { it.inputValue() to it }
        .sortedByDescending { it.first.length }
}
