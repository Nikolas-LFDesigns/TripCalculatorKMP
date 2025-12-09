package rs.lfdesigns.tripcalculator.main

import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.trip.TripRepository
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@Inject
@SingleIn(AppScope::class)
class MainViewModelFactory(
    private val repository: TripRepository
) {
    fun create(): MainViewModel = MainViewModel(repository)
}
