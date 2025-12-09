package rs.lfdesigns.tripcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(appComponent())
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(appComponent())
}

@Composable
private fun appComponent() =
    (LocalContext.current.applicationContext as AppComponentProvider).component as AppComponent
