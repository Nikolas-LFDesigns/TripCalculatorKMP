package rs.lfdesigns.tripcalculator.cache

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.ApplicationCoroutineScope
import rs.lfdesigns.tripcalculator.common.OpenForTest
import rs.lfdesigns.tripcalculator.common.millis

@Inject
@OpenForTest
class Database(
    private val dbQuery: Deferred<AppDatabaseQueries>,
    private val coroutineScope: ApplicationCoroutineScope
) {

    private suspend fun dataAccess() = dbQuery.await()

    suspend fun getHistory(startDate: LocalDate, endDate: LocalDate) =
        dataAccess().selectTripsForDates(startDate.millis, endDate.millis).asFlow()
            .mapToList(coroutineScope.coroutineContext)

    suspend fun getSummaryPrice(startDate: LocalDate, endDate: LocalDate): Flow<Int?> =
        dataAccess().selectSummaryPriceForDates(startDate.millis, endDate.millis).asFlow()
            .mapToOne(coroutineScope.coroutineContext).map { it.SUM?.toInt() }

    suspend fun insert(trip: StoredTrip) {
        dataAccess().insertTrip(trip)
    }

    suspend fun remove(trip: StoredTrip) {
        dataAccess().deleteTrip(trip.id)
    }
}
