package rs.lfdesigns.tripcalculator.common

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme

@Composable
fun DialogButton(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(text = text)
    }
}

@Preview
@Composable
private fun DialogButtonPreview() {
    TripCalculatorTheme {
        DialogButton(text = "OK", onClick = {})
    }
}
