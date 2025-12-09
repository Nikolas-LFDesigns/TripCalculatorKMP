package rs.lfdesigns.tripcalculator

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "TripCalculatorKMP",
    ) {
        App(appComponent())
    }
}

fun appComponent() = JvmAppComponent::class.create() as AppComponent