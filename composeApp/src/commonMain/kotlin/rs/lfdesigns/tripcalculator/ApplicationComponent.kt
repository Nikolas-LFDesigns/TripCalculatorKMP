package rs.lfdesigns.tripcalculator

import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import me.tatarka.inject.annotations.Provides
import rs.lfdesigns.tripcalculator.cache.AppDatabase
import rs.lfdesigns.tripcalculator.cache.DatabaseDriverProvider
import rs.lfdesigns.tripcalculator.main.MainViewModelFactory
import rs.lfdesigns.tripcalculator.trip.AddTripViewModelFactory
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

typealias ApplicationCoroutineScope = CoroutineScope

@ContributesTo(AppScope::class)
interface AppComponent {
    val mainViewModelFactory: MainViewModelFactory
    val addTripViewModelFactory: AddTripViewModelFactory

    @Provides
    @SingleIn(AppScope::class)
    fun sqlDriver(
        coroutineScope: ApplicationCoroutineScope,
        databaseDriver: DatabaseDriverProvider
    ): Deferred<SqlDriver> =
        coroutineScope.async(start = CoroutineStart.LAZY) { databaseDriver.provide(AppDatabase.Schema) }

    @Provides
    @SingleIn(AppScope::class)
    fun database(
        coroutineScope: ApplicationCoroutineScope, driver: Deferred<SqlDriver>
    ): Deferred<AppDatabase> =
        coroutineScope.async(start = CoroutineStart.LAZY) { AppDatabase(driver.await()) }

    @Provides
    @SingleIn(AppScope::class)
    fun dbQuery(
        coroutineScope: ApplicationCoroutineScope,
        database: Deferred<AppDatabase>
    ) = coroutineScope.async(start = CoroutineStart.LAZY) { database.await().appDatabaseQueries }

    /**
     * Application-wide scope to launch globally runnable coroutines
     * (not bound to the scope they are run with).
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideApplicationScope(): ApplicationCoroutineScope = CoroutineScope(SupervisorJob())
}
