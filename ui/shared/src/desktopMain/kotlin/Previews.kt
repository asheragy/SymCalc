
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable


@Preview
@Composable
fun Preview() {
    Calculator()
}



@Preview
@Composable
fun KeypadHorizontal() {
    KeyPad(horizontal = true, onKeyPress = {})
}


@Preview
@Composable
fun KeypadVertical() {
    KeyPad(horizontal = false, onKeyPress = {})
}

