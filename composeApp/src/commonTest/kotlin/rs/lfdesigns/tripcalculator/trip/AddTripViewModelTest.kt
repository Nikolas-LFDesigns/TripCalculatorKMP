package trip

import dev.mokkery.annotations.DelicateMokkeryApi
import dev.mokkery.answering.Answer
import dev.mokkery.answering.CallArgs
import dev.mokkery.answering.SuspendAnsweringScope
import dev.mokkery.answering.SuspendCallDefinitionScope
import dev.mokkery.answering.calls
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import rs.lfdesigns.tripcalculator.trip.AddTripState
import rs.lfdesigns.tripcalculator.trip.AddTripViewModel
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.trip.TripRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tests for [AddTripViewModel]. */
class AddTripViewModelTest {

    val tripRepository = mock<TripRepository> {}

    private lateinit var viewModel: AddTripViewModel

    @OptIn(ExperimentalCoroutinesApi::class)
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        viewModel = AddTripViewModel(tripRepository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addTrip() = runTest {
        everySuspend { tripRepository.addTrip(TRIP) } calls  {
            assertEquals(AddTripState.Loading, viewModel.uiState.value)
            Job() // just do something instead of actual call.
        }

        viewModel.addTrip(TRIP)

        verifySuspend { tripRepository.addTrip(TRIP) }
        assertEquals(AddTripState.Added, viewModel.uiState.value)
    }

    companion object {
        private val TRIP = Trip(price = 100, timestamp = 1000, id = 1)
    }
}
