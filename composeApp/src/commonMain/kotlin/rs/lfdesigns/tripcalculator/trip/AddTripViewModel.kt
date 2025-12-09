package rs.lfdesigns.tripcalculator.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Inject
import rs.lfdesigns.tripcalculator.common.OpenForTest
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@Inject
@SingleIn(Trips::class)
@OpenForTest
class AddTripViewModel(private val tripRepository: TripRepository) :
    ViewModel() {

    private val _uiState: MutableStateFlow<AddTripState> = MutableStateFlow(AddTripState.Normal)
    val uiState: StateFlow<AddTripState> = _uiState.asStateFlow()

    fun addTrip(trip: Trip) {
        viewModelScope.launch {
            _uiState.value = AddTripState.Loading
            tripRepository.addTrip(trip)
            _uiState.value = AddTripState.Added
        }
    }
}

sealed interface AddTripState {
    object Normal : AddTripState
    object Loading : AddTripState
    object Added : AddTripState
}
