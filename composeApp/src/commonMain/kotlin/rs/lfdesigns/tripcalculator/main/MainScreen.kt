package rs.lfdesigns.tripcalculator.main

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit.Companion.MONTH
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.common.ContentView
import rs.lfdesigns.tripcalculator.common.MaterialDatePickerDialog
import rs.lfdesigns.tripcalculator.common.PriceDelegate
import rs.lfdesigns.tripcalculator.common.SwipeToDismissItem
import rs.lfdesigns.tripcalculator.common.injectedViewModel
import rs.lfdesigns.tripcalculator.common.millis
import rs.lfdesigns.tripcalculator.main.DisplayableState.LoadingData
import rs.lfdesigns.tripcalculator.main.DisplayableState.Success
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.trip.tripTypes
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.no_trips
import tripcalculatorkmp.composeapp.generated.resources.trip_summary_price
import tripcalculatorkmp.composeapp.generated.resources.undo_action
import tripcalculatorkmp.composeapp.generated.resources.undo_title
import kotlin.time.ExperimentalTime

@SingleIn(Main::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = injectedViewModel { mainViewModelFactory.create() },
    onAddAction: () -> Unit
) {
    val state: DisplayableState by viewModel.state.collectAsStateWithLifecycle(lifecycleOwner = LocalLifecycleOwner.current, minActiveState = RESUMED)

    MainScreenContents(
        state = state,
        onAddAction = onAddAction,
        onStartDateChanged = { viewModel.setStartDate(it) },
        onEndDateChanged = { viewModel.setEndDate(it) },
        onTripRemoved = { viewModel.removeTrip(it) },
        onTripRestored = { viewModel.restoreTrip(it) }
    )
}

@Composable
fun MainScreenContents(
    state: DisplayableState,
    onAddAction: () -> Unit,
    onStartDateChanged: (LocalDate) -> Unit,
    onEndDateChanged: (LocalDate) -> Unit,
    onTripRemoved: (Trip) -> Unit,
    onTripRestored: (Trip) -> Unit
) {
    val screenScope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }
    // save current string state.
    val snackBarUndoTitle = stringResource(Res.string.undo_title)
    val snackBarUndoAction = stringResource(Res.string.undo_action)

    ContentView(
        floatingActionButton = {
            FloatingButton(
                onAddAction = onAddAction
            )
        },
        snackBarHost = {
            SnackbarHost(hostState = snackBarHostState)
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.surface
        ) {
            ScreenContents(
                state, onStartDateChanged,
                onEndDateChanged,
                tripRemoved = { trip ->
                    screenScope.launch {
                        // delete as usual.
                        onTripRemoved(trip)
                        // restore if undone.
                        snackBarWithVisuals(
                            actionLabel = snackBarUndoAction,
                            message = snackBarUndoTitle,
                            duration = SnackbarDuration.Long
                        ).showWithAction(snackBarHostState) {
                            onTripRestored(trip)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun FloatingButton(onAddAction: () -> Unit) {
    FloatingActionButton(
        onClick = onAddAction,
        containerColor = MaterialTheme.colorScheme.secondary,
        shape = CircleShape
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            tint = Color.White,
            contentDescription = "Add"
        )
    }
}

@Composable
fun ScreenContents(
    state: DisplayableState,
    onStartDateChanged: (LocalDate) -> Unit,
    onEndDateChanged: (LocalDate) -> Unit,
    tripRemoved: (Trip) -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PickerButton((state as BasicData).startDate, onStartDateChanged)
                PickerButton((state as BasicData).endDate, onEndDateChanged)
            }
            Spacer(modifier = Modifier.size(8.dp))
            ContentFromState(
                state = state,
                modifier = Modifier.fillMaxSize(),
                tripRemoved = tripRemoved
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerButton(date: LocalDate, onDateChanged: (LocalDate) -> Unit) {
    var dialogOpened by remember { mutableStateOf(false) }
    val datePickerState =
        date.millis.let { dateMillis ->
            rememberDatePickerState(
                initialSelectedDateMillis = dateMillis,
                initialDisplayedMonthMillis = dateMillis,
                yearRange = DatePickerDefaults.YearRange
            ).also {
                it.updateWithActualDates(dateMillis)
            }
        }

    OutlinedCard(
        modifier = Modifier
            .wrapContentSize()
            .clickable {
                dialogOpened = true
            }) {
        Text(
            text = date.format(LocalDate.Format { day(); char('.'); monthNumber(); char('.'); year() }),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
    if (dialogOpened) {
        MaterialDatePickerDialog(
            datePickerState = datePickerState,
            onDismissRequest = { dialogOpened = false },
            onDateChanged = onDateChanged
        )
    }
}

@Composable
fun ContentFromState(
    state: DisplayableState,
    modifier: Modifier = Modifier,
    tripRemoved: (Trip) -> Unit
) {
    Crossfade(targetState = state, label = "Indicator to spent money") {
        Box(modifier = Modifier.fillMaxSize()) {
            when (it) {
                is LoadingData ->
                    CircularProgressIndicator(
                        strokeWidth = 8.dp,
                        modifier = Modifier
                            .size(64.dp)
                            .align(Center)
                    )

                is Success -> {
                    Column {
                        Text(
                            text = stringResource(
                                resource = Res.string.trip_summary_price,
                                it.summaryPrice
                            ),
                            modifier = Modifier.align(End)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        if (it.trips.isEmpty()) {
                            EmptyMessage(modifier)
                        } else {
                            ElementsList(it.trips, modifier, tripRemoved)
                        }
                    }
                }

                else -> {

                }
            }
        }
    }
}

@Composable
internal fun ElementsList(
    items: List<Trip>,
    modifier: Modifier = Modifier,
    itemRemoved: (Trip) -> Unit
) {
    LazyColumn(modifier = modifier) {
        items.mapIndexed { index, trip ->
            item {
                Column(modifier = modifier) {
                    SwipeToDismissItem(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics {
                                customActions = listOf(
                                    CustomAccessibilityAction("Remove") {
                                        itemRemoved(trip)
                                        true
                                    }
                                )
                            },
                        value = trip,
                        itemRemoved = itemRemoved
                    ) {
                        PriceDelegate(trip)
                    }
                    if (index != items.size - 1) {
                        Spacer(Modifier.size(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyMessage(modifier: Modifier) {
    Box(modifier) {
        Text(text = stringResource(Res.string.no_trips), modifier = Modifier.align(Center))
    }
}

fun snackBarWithVisuals(
    actionLabel: String? = null,
    message: String = "",
    duration: SnackbarDuration = SnackbarDuration.Indefinite,
    withDismissAction: Boolean = false
): SnackbarVisuals =
    object : SnackbarVisuals {
        override val actionLabel = actionLabel
        override val message = message
        override val duration = duration
        override val withDismissAction = withDismissAction
    }

suspend fun SnackbarVisuals.showWithAction(
    snackBarHostState: SnackbarHostState,
    action: (() -> Unit) = {}
) {
    snackBarHostState.showSnackbar(visuals = this)
        .takeIf { it == SnackbarResult.ActionPerformed }
        ?.run {
            action()
        }
}

@OptIn(ExperimentalTime::class)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    TripCalculatorTheme {
        val startDate = LocalDate(2023, 1, 1)
        MainScreenContents(
            Success(
                startDate = startDate,
                endDate = startDate.plus(1, MONTH),
                generateContent(),
                summaryPrice = 600
            ),
            onAddAction = {},
            onStartDateChanged = {},
            onEndDateChanged = {},
            onTripRemoved = {},
            onTripRestored = {}
        )
    }
}

@OptIn(ExperimentalTime::class)
@Preview(showBackground = true)
@Composable
fun LoadingPreview() {
    TripCalculatorTheme {
        val startDate = LocalDate(2023, 1, 1)
        MainScreenContents(
            LoadingData(
                startDate = startDate,
                endDate = startDate.plus(1, MONTH)
            ), onAddAction = {},
            onStartDateChanged = {},
            onEndDateChanged = {}, onTripRemoved = {},
            onTripRestored = {})
    }
}

@Preview(showBackground = true)
@Composable
fun ListPreview() {
    TripCalculatorTheme {
        ElementsList(generateContent(), itemRemoved = {})
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyMessagePreview() {
    TripCalculatorTheme {
        EmptyMessage(modifier = Modifier.fillMaxSize())
    }
}

fun generateContent() = tripTypes.map { Trip(price = it.price, timestamp = 0) }

/**
 *  Update selected date whenever it's updated externally
 *  (e.g. when date range is updated in viewmodel due to range inconsistency).
 */
@OptIn(ExperimentalMaterial3Api::class)
fun DatePickerState.updateWithActualDates(dateMillis: Long) {
    selectedDateMillis = dateMillis
    displayedMonthMillis = dateMillis
}
