package rs.lfdesigns.tripcalculator.main

import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesSubcomponent
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@SingleIn(Main::class)
@ContributesSubcomponent(Main::class)
interface MainComponent {
    @ContributesSubcomponent.Factory(AppScope::class)
    interface Factory {
        fun createMainComponent(): MainComponent
    }
}
