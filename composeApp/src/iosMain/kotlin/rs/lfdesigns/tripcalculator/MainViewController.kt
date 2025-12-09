package rs.lfdesigns.tripcalculator

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController { App(appComponent()) }

fun appComponent() = IosAppComponent::class.createComponent() as AppComponent
