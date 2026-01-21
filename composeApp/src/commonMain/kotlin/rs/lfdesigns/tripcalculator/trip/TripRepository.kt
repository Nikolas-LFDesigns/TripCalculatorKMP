package rs.lfdesigns.tripcalculator.trip

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.cache.Database
import rs.lfdesigns.tripcalculator.cache.StoredTrip
import rs.lfdesigns.tripcalculator.common.OpenForTest
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn
import kotlin.coroutines.CoroutineContext

@Inject
@SingleIn(AppScope::class)
@OpenForTest
class TripRepository(
    private val database: Database,
    private val dispatcher: CoroutineContext = Dispatchers.Default
) {

    suspend fun getTrips(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Trip>> =
        database.getHistory(startDate, endDate).map(::fromStoredTripList)
            .flowOn(dispatcher)

    suspend fun getSummaryPrice(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Int> =
        database.getSummaryPrice(startDate, endDate).map { it ?: 0 }
            .flowOn(dispatcher)

    suspend fun addTrip(trip: Trip) = withContext(dispatcher) {
        database.insert(trip.asStoredTrip())
    }

    suspend fun removeTrip(trip: Trip) = withContext(dispatcher) {
        database.remove(trip.asStoredTrip())
    }

    companion object {
        private fun fromStoredTripList(stored: List<StoredTrip>): List<Trip> =
            stored.map { it.asTrip() }

        private fun Trip.asStoredTrip() = StoredTrip(id, price.toLong(), timestamp)

        private fun StoredTrip.asTrip() = Trip(price.toInt(), timestamp, id)
    }
}