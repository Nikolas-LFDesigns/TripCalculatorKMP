package rs.lfdesigns.tripcalculator.trip

import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.main.MainViewModel
import rs.lfdesigns.tripcalculator.trip.TripRepository
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@Inject
@SingleIn(AppScope::class)
class AddTripViewModelFactory(
    private val repository: TripRepository
) {
    fun create(): AddTripViewModel = AddTripViewModel(repository)
}
