package rs.lfdesigns.tripcalculator.common

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import rs.lfdesigns.tripcalculator.AppComponent
import rs.lfdesigns.tripcalculator.LocalAppComponent

@Composable
inline fun <reified VM : ViewModel> injectedViewModel(
    crossinline factory: AppComponent.() -> VM
): VM {
    val component = LocalAppComponent.current
    return viewModel { component.factory() }
}