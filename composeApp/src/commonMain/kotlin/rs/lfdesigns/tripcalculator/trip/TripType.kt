package rs.lfdesigns.tripcalculator.trip

import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.icon_soko
import tripcalculatorkmp.composeapp.generated.resources.icon_train
import tripcalculatorkmp.composeapp.generated.resources.trip_type_soko
import tripcalculatorkmp.composeapp.generated.resources.trip_type_train

const val PriceSoko = 430
const val PriceTrain = 373
const val PriceDefaultCustom = 573

enum class TripType {
    Soko,
    Train,
    Custom
}

val tripTypes: List<UITrip>
    get() =
        listOf(
            UITrip(TripType.Soko, Res.string.trip_type_soko, Res.drawable.icon_soko, PriceSoko),
            UITrip(TripType.Train, Res.string.trip_type_train, Res.drawable.icon_train, PriceTrain)
        )