package rs.lfdesigns.tripcalculator.cache

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema

interface DatabaseDriverProvider {
    suspend fun provide(schema: SqlSchema<QueryResult.AsyncValue<Unit>>): SqlDriver
}
