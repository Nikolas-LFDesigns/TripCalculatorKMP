package rs.lfdesigns.tripcalculator.main

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.debug.printMokkeryDebug
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DateTimeUnit.Companion.MONTH
import kotlinx.datetime.DateTimeUnit.Companion.DAY
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import rs.lfdesigns.tripcalculator.common.fromMillis
import rs.lfdesigns.tripcalculator.common.millis
import rs.lfdesigns.tripcalculator.main.MainViewModel.Companion.firstDayInCurrentMonth
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.trip.TripRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tests for [MainViewModel]. */
class MainViewModelTest {

    val tripRepository = mock<TripRepository>{}

    private lateinit var mainViewModel: MainViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        everySuspend {
            tripRepository.getTrips(START_DATE, END_DATE.plus(1, DAY))
        } returns flowOf(TRIPS)
        everySuspend {
            tripRepository.getSummaryPrice(START_DATE, END_DATE.plus(1, DAY))
        } returns flowOf(PRICE)

        mainViewModel = MainViewModel(tripRepository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState() {
        assertEquals(
            DisplayableState.LoadingData(START_DATE, END_DATE),
            mainViewModel.state.value
        )
    }

    @Test
    fun setStartDate() = runTest {
        val newStartDate = START_DATE.minus(1, MONTH)

        everySuspend {
            tripRepository.getTrips(newStartDate, END_DATE.plus(1, DAY))
        } returns flowOf(TRIPS)
        everySuspend {
            tripRepository.getSummaryPrice(newStartDate, END_DATE.plus(1, DAY))
        } returns flowOf(PRICE)

        launchStateUpdates()

        mainViewModel.setStartDate(newStartDate)

        assertEquals(
            DisplayableState.Success(newStartDate, END_DATE, TRIPS, PRICE),
            mainViewModel.state.value
        )
    }

    @Test
    fun setStartDateRangeOverlap() = runTest {
        val newStartDate = END_DATE.plus(2, DAY)

        everySuspend {
            tripRepository.getTrips(newStartDate, newStartDate.plus(1, MONTH).plus(1, DAY))
        } returns flowOf(TRIPS)
        everySuspend {
            tripRepository.getSummaryPrice(newStartDate, newStartDate.plus(1, MONTH).plus(1, DAY))
        } returns flowOf(PRICE)

        launchStateUpdates()

        mainViewModel.setStartDate(newStartDate)

        assertEquals(
            DisplayableState.Success(newStartDate, newStartDate.plus(1, MONTH), TRIPS, PRICE),
            mainViewModel.state.value
        )
    }

    @Test
    fun setEndDate() = runTest {
        val newEndDate = END_DATE.minus(15, DAY)

        everySuspend {
            tripRepository.getTrips(START_DATE, newEndDate.plus(1, DAY))
        } returns flowOf(TRIPS)
        everySuspend {
            tripRepository.getSummaryPrice(START_DATE, newEndDate.plus(1, DAY))
        } returns flowOf(PRICE)

        launchStateUpdates()

        mainViewModel.setEndDate(newEndDate)

        assertEquals(
            DisplayableState.Success(START_DATE, newEndDate, TRIPS, PRICE),
            mainViewModel.state.value
        )
    }

    @Test
    fun setEndDateRangeOverlap() = runTest {
        val newEndDate = START_DATE.minus(15, DAY)

        everySuspend {
            tripRepository.getTrips(newEndDate.minus(1, MONTH), newEndDate.plus(1, DAY))
        } returns flowOf(TRIPS)
        everySuspend {
            tripRepository.getSummaryPrice(newEndDate.minus(1, MONTH), newEndDate.plus(1, DAY))
        } returns flowOf(PRICE)

        launchStateUpdates()

        mainViewModel.setEndDate(newEndDate)

        assertEquals(
            DisplayableState.Success(newEndDate.minus(1, MONTH), newEndDate, TRIPS, PRICE),
            mainViewModel.state.value
        )
    }

    @Test
    fun removeTrip() {
        everySuspend { tripRepository.removeTrip(TRIP) } calls { Job() }

        mainViewModel.removeTrip(TRIP)

        everySuspend { tripRepository.removeTrip(TRIP) }
    }

    @Test
    fun restoreTrip() {
        everySuspend { tripRepository.addTrip(TRIP) } calls { Job() }

        mainViewModel.restoreTrip(TRIP)

        everySuspend { tripRepository.addTrip(TRIP) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun TestScope.launchStateUpdates() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            mainViewModel.state.collect()
        }
    }

    companion object {
        val START_DATE: LocalDate = firstDayInCurrentMonth()
        val END_DATE: LocalDate = firstDayInCurrentMonth().plus(1, MONTH)
        val TRIPS = listOf(
            Trip(price = 100, timestamp = START_DATE.withTime(1000), id = 1),
            Trip(price = 200, timestamp = START_DATE.withTime(2000), id = 2)
        )
        const val PRICE = 300
        val TRIP = Trip(price = 100, timestamp = START_DATE.withTime(1000), id = 1)

        private fun LocalDate.withTime(instant: Long) = atTime(LocalTime.fromMillis(instant)).millis
    }
}
