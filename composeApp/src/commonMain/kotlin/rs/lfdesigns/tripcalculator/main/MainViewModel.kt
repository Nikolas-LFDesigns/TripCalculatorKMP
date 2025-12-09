package rs.lfdesigns.tripcalculator.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit.Companion.DAY
import kotlinx.datetime.DateTimeUnit.Companion.MONTH
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateRange
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.common.OpenForTest
import rs.lfdesigns.tripcalculator.common.now
import rs.lfdesigns.tripcalculator.common.withDayOfMonth
import rs.lfdesigns.tripcalculator.main.MainViewModel.Companion.component1
import rs.lfdesigns.tripcalculator.main.MainViewModel.Companion.component2
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.trip.TripRepository
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@Inject
@SingleIn(Main::class)
@OpenForTest
class MainViewModel(private val tripRepository: TripRepository) : ViewModel() {

    private val currentDatesRange =
        MutableStateFlow(firstDayInCurrentMonth().let { it..it.plus(1, MONTH) })

    @OptIn(ExperimentalCoroutinesApi::class)
    private val trips: Flow<List<Trip>> =
        currentDatesRange.flatMapLatest { (start, end) ->
            // count in "end inclusive" without updating visible date
            tripRepository.getTrips(start, end.plus(1, DAY))
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val summaryPrice: Flow<Int> =
        currentDatesRange.flatMapLatest { (start, end) ->
            // count in "end inclusive" without updating visible date
            tripRepository.getSummaryPrice(start, end.plus(1, DAY))
        }

    val state: StateFlow<DisplayableState> =
        combine(
            currentDatesRange,
            trips,
            summaryPrice
        ) { (start, endInclusive), trips: List<Trip>, price: Int ->
            DisplayableState.Success(start, endInclusive, trips, price)
        }.asStateFlow(
            currentDatesRange.value.let { dates ->
                DisplayableState.LoadingData(dates.start, dates.endInclusive)
            }
        )

    fun setStartDate(date: LocalDate) {
        currentDatesRange.value =
            (date..currentDatesRange.value.endInclusive).takeIfValid()
                ?: date..date.plus(1, MONTH)
    }

    fun setEndDate(date: LocalDate) {
        currentDatesRange.value = (currentDatesRange.value.start..date).takeIfValid()
            ?: date.minus(1, MONTH)..date
    }

    fun removeTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepository.removeTrip(trip)
        }
    }

    /** Restores a trip already removed from the items. */
    fun restoreTrip(trip: Trip) {
        viewModelScope.launch {
            tripRepository.addTrip(trip)
        }
    }

    private fun <T> Flow<T>.asStateFlow(initialValue: T): StateFlow<T> =
        this
            .stateIn(
                scope = viewModelScope,
                started = WhileSubscribed(1000),
                initialValue = initialValue
            )

    companion object {
        fun firstDayInCurrentMonth(): LocalDate =
            LocalDate.now().withDayOfMonth(1)

        private operator fun LocalDateRange.component1() = first
        private operator fun LocalDateRange.component2() = last

        private fun LocalDateRange.isNotEmpty(): Boolean = !this.isEmpty()

        private fun LocalDateRange.takeIfValid() = takeIf { it.isNotEmpty() }
    }
}

interface BasicData {
    val startDate: LocalDate
    val endDate: LocalDate
}

sealed interface DisplayableState {
    data class LoadingData(
        override val startDate: LocalDate,
        override val endDate: LocalDate
    ) : DisplayableState, BasicData

    data class Error(
        private val basicData: BasicData,
        val loadingError: Throwable
    ) : DisplayableState, BasicData by basicData

    data class Success(
        private val basicData: BasicData,
        val trips: List<Trip>,
        val summaryPrice: Int
    ) : DisplayableState, BasicData by basicData {
        constructor(
            startDate: LocalDate,
            endDate: LocalDate,
            trips: List<Trip>,
            summaryPrice: Int
        ) : this(LoadingData(startDate, endDate), trips, summaryPrice)
    }
}
