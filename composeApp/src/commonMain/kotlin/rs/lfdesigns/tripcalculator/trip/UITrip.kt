package rs.lfdesigns.tripcalculator.trip

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class UITrip(
    val type: TripType,
    val nameResource: StringResource,
    val iconResource: DrawableResource,
    val price: Int
)
