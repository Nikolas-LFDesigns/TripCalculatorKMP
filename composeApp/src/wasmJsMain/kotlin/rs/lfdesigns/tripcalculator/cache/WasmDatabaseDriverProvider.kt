package rs.lfdesigns.tripcalculator.cache

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import me.tatarka.inject.annotations.Inject
import org.w3c.dom.Worker
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesBinding
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@OptIn(ExperimentalWasmJsInterop::class)
private fun worker(): String = js("""new URL("sqlite.worker.js", import.meta.url)""")

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class WasmDatabaseDriverProvider() : DatabaseDriverProvider {

    override suspend fun provide(schema: SqlSchema<QueryResult.AsyncValue<Unit>>): SqlDriver =
        with(Worker(worker())) {
            return WebWorkerDriver(this)
        }
}
