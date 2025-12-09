package rs.lfdesigns.tripcalculator.trip

import kotlinx.datetime.LocalDateTime
import rs.lfdesigns.tripcalculator.common.millis
import rs.lfdesigns.tripcalculator.common.now
import rs.lfdesigns.tripcalculator.common.toDateTime


data class Trip(val price: Int, val timestamp: Long = LocalDateTime.now().toDateTime().millis, internal val id: Long = 0)
