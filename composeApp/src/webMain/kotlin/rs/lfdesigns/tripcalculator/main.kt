package rs.lfdesigns.tripcalculator

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        App(appComponent())
    }
}

fun appComponent() = JsAppComponent::class.createComponent() as AppComponent
