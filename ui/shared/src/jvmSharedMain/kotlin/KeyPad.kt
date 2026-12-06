
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

val ButtonColor = Color(0xFF111111)

// Vertical: Ext (4x3) stacked above Basic (4x5)
// Horizontal: Ext (3x4) to the left of Basic (5x4)
@Composable
fun KeyPad(horizontal: Boolean = false, onKeyPress: (key: Key) -> Unit) {
    if (horizontal) {
        Row {
            // Weighted by column count so all keys are the same width
            Box(Modifier.weight(3f)) {
                KeyPadExt(horizontal = true, onKeyPress = onKeyPress)
            }
            Box(Modifier.weight(5f)) {
                KeyPadBasic(horizontal = true, onKeyPress = onKeyPress)
            }
        }
    } else {
        Column {
            Row(Modifier.weight(0.3f)) {
                KeyPadExt(onKeyPress = onKeyPress)
            }
            Row(Modifier.weight(0.7f)) {
                KeyPadBasic(onKeyPress = onKeyPress)
            }
        }
    }
}

/*
    Vertical (4x5)          Horizontal (5x4)
    AC      (   )   ÷       7   8   9   AC  ×
    7       8   9   ×       4   5   6   (   −
    4       5   6   −       1   2   3   )   +
    1       2   3   +       0   .   ⌫   ÷   =
    0       .   ⌫   =

    The 3x4 NumPad block is shared, only the 8 surrounding keys move.
 */
@Composable
fun KeyPadBasic(horizontal: Boolean = false, onKeyPress: (key: Key) -> Unit) {
    if (horizontal) {
        Row {
            NumPad(Modifier.weight(3f), onKeyPress)
            Column(Modifier.weight(1f)) {
                Key("AC") { onKeyPress(Key.CLEAR) }
                Key("(") { onKeyPress(Key.BRACKET_LEFT) }
                Key(")") { onKeyPress(Key.BRACKET_RIGHT) }
                Key("÷") { onKeyPress(Key.DIVIDE) }
            }
            Column(Modifier.weight(1f)) {
                Key("×") { onKeyPress(Key.TIMES) }
                Key("−") { onKeyPress(Key.MINUS) }
                Key("+") { onKeyPress(Key.PLUS) }
                Key("=") { onKeyPress(Key.EVAL) }
            }
        }
    } else {
        Column {
            Row(Modifier.weight(1f)) {
                Key("AC") { onKeyPress(Key.CLEAR) }
                Key("(") { onKeyPress(Key.BRACKET_LEFT) }
                Key(")") { onKeyPress(Key.BRACKET_RIGHT) }
                Key("÷") { onKeyPress(Key.DIVIDE) }
            }
            Row(Modifier.weight(4f)) {
                NumPad(Modifier.weight(3f), onKeyPress)
                Column(Modifier.weight(1f)) {
                    Key("×") { onKeyPress(Key.TIMES) }
                    Key("−") { onKeyPress(Key.MINUS) }
                    Key("+") { onKeyPress(Key.PLUS) }
                    Key("=") { onKeyPress(Key.EVAL) }
                }
            }
        }
    }
}

// 3 columns x 4 rows, same shape in both orientations
@Composable
private fun NumPad(modifier: Modifier, onKeyPress: (key: Key) -> Unit) {
    Column(modifier) {
        Row(Modifier.weight(1f)) {
            Key("7") { onKeyPress(Key.NUM_7) }
            Key("8") { onKeyPress(Key.NUM_8) }
            Key("9") { onKeyPress(Key.NUM_9) }
        }
        Row(Modifier.weight(1f)) {
            Key("4") { onKeyPress(Key.NUM_4) }
            Key("5") { onKeyPress(Key.NUM_5) }
            Key("6") { onKeyPress(Key.NUM_6) }
        }
        Row(Modifier.weight(1f)) {
            Key("1") { onKeyPress(Key.NUM_1) }
            Key("2") { onKeyPress(Key.NUM_2) }
            Key("3") { onKeyPress(Key.NUM_3) }
        }
        Row(Modifier.weight(1f)) {
            Key("0") { onKeyPress(Key.NUM_0) }
            Key(".") { onKeyPress(Key.DOT) }
            Key("⌫") { onKeyPress(Key.DEL) }
        }
    }
}

/*
    Vertical (4x3)          Horizontal (3x4)
    √       π   x²  xʸ      √       x!  debug
    x!      sin cos tan     π       sin e
    debug   e   ln  log     x²      cos ln
                            xʸ      tan log

    Horizontal is the vertical layout transposed, each group becomes a column.
 */
private val extKeys = listOf(
    listOf("√" to Key.SQRT, "π" to Key.PI, "x²" to Key.SQUARE, "xʸ" to Key.POW),
    listOf("x!" to Key.FACTORIAL, "sin" to Key.SIN, "cos" to Key.COS, "tan" to Key.TAN),
    listOf("DEBUG" to Key.DEBUG, "e" to Key.E, "ln" to Key.LN, "log" to Key.LOG),
)

@Composable
fun KeyPadExt(horizontal: Boolean = false, onKeyPress: (key: Key) -> Unit) {
    if (horizontal) {
        Row {
            extKeys.forEach { group ->
                Column(
                    Modifier
                        .fillMaxHeight()
                        .background(ButtonColor)
                        .weight(1f)) {
                    group.forEach { (label, key) ->
                        Key(label) { onKeyPress(key) }
                    }
                }
            }
        }
    } else {
        Column {
            extKeys.forEach { group ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(ButtonColor)
                        .weight(1f)) {
                    group.forEach { (label, key) ->
                        Key(label) { onKeyPress(key) }
                    }
                }
            }
        }
    }
}

@Composable
fun ColumnScope.Key(label: String, onKeyPress:() -> Unit) {
    Button(onClick = { onKeyPress() },
        Modifier
            .fillMaxWidth()
            .weight(1f),
        colors = ButtonDefaults.buttonColors(backgroundColor = ButtonColor))
    {
        Text(text = label, color = Color.White)
    }
}

@Composable
fun RowScope.Key(label: String, onKeyPress:() -> Unit) {
    Button(onClick = { onKeyPress() },
        Modifier
            .fillMaxHeight()
            .weight(1f),
        colors = ButtonDefaults.buttonColors(backgroundColor = ButtonColor))
    {
        Text(text = label, color = Color.White)
    }
}
