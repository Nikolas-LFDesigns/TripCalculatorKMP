package rs.lfdesigns.tripcalculator.common

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * JodaTime-style shorthand for Clock.System.now()
 * Result is given in current system timezone.
 */
@OptIn(ExperimentalTime::class)
fun LocalDateTime.Companion.now() =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

/**
 * JodaTime-style converter of milliseconds since epoch.
 * Result is given in current system timezone.
 */
@OptIn(ExperimentalTime::class)
fun LocalDateTime.Companion.fromMillis(millis: Long) =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.currentSystemDefault())

/**
 * JodaTime-style converter of LocalDateTime
 * which strips out local timezone effectively turning LocalDateTime to JodaTime DateTime-like entity.
 */
@OptIn(ExperimentalTime::class)
fun LocalDateTime.toDateTime() = this.toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.UTC)

/**
 * A shorthand way to receive milliseconds since epoch out of current LocalDateTime.
 * The result is stripped out of current timezone.
 */
@OptIn(ExperimentalTime::class)
val LocalDateTime.millis: Long
    get() = this.toInstant(TimeZone.UTC).toEpochMilliseconds()

/**
 * JodaTime-style shorthand for Clock.System.now()
 * Result is given in current system timezone.
 */
@OptIn(ExperimentalTime::class)
fun LocalDate.Companion.now() = LocalDateTime.now().date

/**
 * JodaTime-style converter of milliseconds since epoch.
 * Result is given in current system timezone.
 */
@OptIn(ExperimentalTime::class)
fun LocalDate.Companion.fromMillis(millis: Long) =
    LocalDateTime.fromMillis(millis).date

/**
 * A shorthand way to receive milliseconds since epoch out of current LocalDate.
 * The result is stripped out of current timezone.
 */
@OptIn(ExperimentalTime::class)
val LocalDate.millis: Long
    get() = this.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

/**
 * Constructs new LocalDate with the specified day, leaving all other fields intact.
 */
@OptIn(ExperimentalTime::class)
fun LocalDate.withDayOfMonth(day: Int) = LocalDate(this.year, this.month, day)

/**
 * JodaTime-style converter of milliseconds since epoch.
 * Result is given in current system timezone.
 */
@OptIn(ExperimentalTime::class)
fun LocalTime.Companion.fromMillis(millis: Long) =
    LocalDateTime.fromMillis(millis).time
