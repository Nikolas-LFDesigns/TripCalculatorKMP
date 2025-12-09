package rs.lfdesigns.tripcalculator.trip

import rs.lfdesigns.tripcalculator.main.Main
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesSubcomponent
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@SingleIn(Trips::class)
@ContributesSubcomponent(Trips::class)
interface TripsComponent {
    @ContributesSubcomponent.Factory(AppScope::class)
    interface Factory {
        fun createTripsComponent(): TripsComponent
    }
}
