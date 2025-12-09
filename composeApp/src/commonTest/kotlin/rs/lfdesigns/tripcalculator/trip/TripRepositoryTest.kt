package trip

import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import rs.lfdesigns.tripcalculator.cache.Database
import rs.lfdesigns.tripcalculator.cache.StoredTrip
import rs.lfdesigns.tripcalculator.common.fromMillis
import rs.lfdesigns.tripcalculator.common.millis
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.trip.TripRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** Tests for [TripRepository]. */
class TripRepositoryTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = UnconfinedTestDispatcher()

    private val applicationDatabase = mock<Database>(MockMode.autoUnit)

    private lateinit var tripRepository: TripRepository

    @OptIn(ExperimentalCoroutinesApi::class)
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        tripRepository = TripRepository(
            applicationDatabase,
            CoroutineScope(testDispatcher),
            testDispatcher
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun getTrips() = runTest {
        everySuspend { applicationDatabase.getHistory(START_DATE, END_DATE) } returns
                flowOf(
                    listOf(
                        StoredTrip(price = 100, timestamp = START_DATE.withTime(1000), id = 1),
                        StoredTrip(price = 200, timestamp = START_DATE.withTime(2000), id = 2),
                        StoredTrip(price = 300, timestamp = START_DATE.withTime(3000), id = 3)
                    )
                )

        assertContentEquals(
            listOf(
                Trip(price = 100, timestamp = START_DATE.withTime(1000), id = 1),
                Trip(price = 200, timestamp = START_DATE.withTime(2000), id = 2),
                Trip(price = 300, timestamp = START_DATE.withTime(3000), id = 3)
            ),
            tripRepository.getTrips(START_DATE, END_DATE).first()
        )
    }

    @Test
    fun getSummaryPrice() = runTest {
        everySuspend {
            applicationDatabase.getSummaryPrice(START_DATE, END_DATE)
        } returns flowOf(PRICE)

        assertEquals(PRICE, tripRepository.getSummaryPrice(START_DATE, END_DATE).first())
    }

    @Test
    fun getSummaryPriceNone() = runTest {
        everySuspend {
            applicationDatabase.getSummaryPrice(START_DATE, END_DATE)
        } returns flowOf(null)

        assertEquals(0, tripRepository.getSummaryPrice(START_DATE, END_DATE).first())
    }

    @Test
    fun addTrip() = runTest {
        tripRepository.addTrip(TRIP)

        verifySuspend { applicationDatabase.insert(TRIP.asStored()) }
    }

    @Test
    fun removeTrip() = runTest {
        tripRepository.removeTrip(TRIP)

        verifySuspend { applicationDatabase.remove(TRIP.asStored()) }
    }

    companion object {

        private const val PRICE = 300
        private val TRIP = Trip(price = PRICE, timestamp = 1000, id = 1)
        private val START_DATE = LocalDate(2024, 4, 26)
        private val END_DATE = LocalDate(2024, 4, 27)

        private fun LocalDate.withTime(instant: Long) = atTime(LocalTime.fromMillis(instant)).millis
        private fun Trip.asStored(): StoredTrip = StoredTrip(id, price.toLong(), timestamp)
    }
}
