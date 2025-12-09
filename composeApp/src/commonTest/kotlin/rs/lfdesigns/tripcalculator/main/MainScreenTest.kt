package rs.lfdesigns.tripcalculator.main

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.ProgressBarRangeInfo.Companion.Indeterminate
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onChild
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.number
import org.jetbrains.compose.resources.getString
import rs.lfdesigns.tripcalculator.common.millis
import rs.lfdesigns.tripcalculator.main.DisplayableState.LoadingData
import rs.lfdesigns.tripcalculator.main.DisplayableState.Success
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.trip.Trip
import rs.lfdesigns.tripcalculator.testing.TestLifecycleOwner
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.no_trips
import tripcalculatorkmp.composeapp.generated.resources.trip_summary_price
import tripcalculatorkmp.composeapp.generated.resources.undo_action
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/** Tests for [MainScreen]. */
class MainScreenTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val coroutineScope = CoroutineScope(UnconfinedTestDispatcher())

    private val viewModel = mock<MainViewModel>(MockMode.autoUnit)


    @OptIn(ExperimentalCoroutinesApi::class)
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainScreenLoading() = runComposeUiTest {
        every { viewModel.state } returns flowOf(LoadingData(START_DATE, END_DATE)).stateIn(
            coroutineScope
        )

        setContent {
            TripCalculatorTheme {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides TestLifecycleOwner()
                ) {
                    MainScreen(viewModel = viewModel, onAddAction = {})
                }
            }
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainScreenSuccess() = runComposeUiTest {
        every { viewModel.state } returns flowOf(
            Success(
                START_DATE,
                END_DATE,
                trips = listOf(),
                summaryPrice = 0
            )
        ).stateIn(coroutineScope)

        setContent {
            TripCalculatorTheme {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides TestLifecycleOwner()
                ) {
                    MainScreen(viewModel = viewModel, onAddAction = {})
                }
            }
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainScreenContentsAddAction() = runComposeUiTest {
        val onAddAction = mock<() -> Unit>(MockMode.autoUnit)

        setContent {
            TripCalculatorTheme {
                MainScreenContents(
                    state = Success(
                        START_DATE,
                        END_DATE,
                        trips = listOf(),
                        summaryPrice = 0
                    ),
                    onAddAction = onAddAction,
                    onStartDateChanged = {},
                    onEndDateChanged = {},
                    onTripRemoved = {},
                    onTripRestored = {},
                )
            }
        }

        onNodeWithContentDescription("Add").performClick()

        verify { onAddAction() }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainScreenContentsTripRemoved() = runComposeUiTest {
        val onTripRemoved = mock<(Trip) -> Unit>(MockMode.autoUnit)
        val trip = Trip(TRIP_PRICE, TRIP_TIME, id = 1)

        setContent {
            TripCalculatorTheme {
                MainScreenContents(
                    state = Success(
                        START_DATE,
                        END_DATE,
                        trips = listOf(trip),
                        summaryPrice = TRIP_PRICE
                    ),
                    onAddAction = {},
                    onStartDateChanged = {},
                    onEndDateChanged = {},
                    onTripRemoved = onTripRemoved,
                    onTripRestored = {},
                )
            }
        }

        onNode(hasScrollToIndexAction()).onChild()
            .performCustomAccessibilityActionWithLabel("Remove")

        verify { onTripRemoved(trip) }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainScreenContentsTripRemovedRestored() = runComposeUiTest {
        val onTripRestored = mock<(Trip) -> Unit>(MockMode.autoUnit)
        val trip = Trip(TRIP_PRICE, TRIP_TIME, id = 1)

        setContent {
            TripCalculatorTheme {
                MainScreenContents(
                    state = Success(
                        START_DATE,
                        END_DATE,
                        trips = listOf(trip),
                        summaryPrice = TRIP_PRICE
                    ),
                    onAddAction = {},
                    onStartDateChanged = {},
                    onEndDateChanged = {},
                    onTripRemoved = {},
                    onTripRestored = onTripRestored,
                )
            }
        }

        onNode(hasScrollToIndexAction()).onChild()
            .performCustomAccessibilityActionWithLabel("Remove")
        onNodeWithText(getString(Res.string.undo_action)).performClick()

        verify { onTripRestored(trip) }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun screenContents() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                ScreenContents(
                    state = LoadingData(
                        START_DATE,
                        END_DATE
                    ), onStartDateChanged = {}, onEndDateChanged = {}, tripRemoved = {}
                )
            }
        }

        onNode(hasDateText(START_DATE) and hasClickAction()).assertExists()
        onNode(hasDateText(END_DATE) and hasClickAction()).assertExists()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun pickerButton() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                PickerButton(date = DATE, onDateChanged = {})
            }
        }

        onNodeWithText(DATE.format(LocalDate.Format { day(); char('.'); monthNumber(); char('.'); year() })).assertExists()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun pickerButtonClick() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                PickerButton(date = DATE, onDateChanged = {})
            }
        }

        onNode(isDialog()).assertDoesNotExist()
        onNode(hasClickAction()).performClick()
        onNode(isDialog()).assertExists()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun contentFromStateLoading() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                ContentFromState(
                    state = LoadingData(
                        START_DATE,
                        END_DATE
                    ), tripRemoved = {}
                )
            }
        }

        onNode(hasIndeterminateProgress()).assertExists()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun contentFromState() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                ContentFromState(
                    state = Success(
                        START_DATE,
                        END_DATE,
                        trips = listOf(Trip(TRIP_PRICE, TRIP_TIME)),
                        summaryPrice = TRIP_PRICE
                    ), tripRemoved = {}
                )
            }
        }

        onNodeWithText(getString(Res.string.trip_summary_price, TRIP_PRICE))
            .assertExists()
        onNode(hasScrollToIndexAction()).onChildren().assertCountEquals(1)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun contentFromStateEmpty() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                ContentFromState(
                    state = Success(
                        START_DATE,
                        END_DATE,
                        trips = listOf(),
                        summaryPrice = 0
                    ), tripRemoved = {}
                )
            }
        }

        onNodeWithText(getString(Res.string.trip_summary_price, 0))
            .assertExists()
        onNode(hasScrollToIndexAction()).assertDoesNotExist()
        onNodeWithText(getString(Res.string.no_trips)).assertExists()
    }

    companion object {
        private val START_DATE =
            LocalDate(/*year=*/ 2025, /*monthOfYear=*/ 12, /* dayOfMonth = */ 1)
        private val END_DATE = LocalDate(/*year=*/ 2026, /*monthOfYear=*/ 1, /* dayOfMonth = */ 1)
        private val TRIP_TIME =
            LocalDate(/*year=*/ 2025, /*monthOfYear=*/5, /* dayOfMonth = */1).millis
        private const val TRIP_PRICE = 100
        private val DATE = LocalDate(/*year=*/ 2025, /*monthOfYear=*/ 5, /* dayOfMonth = */ 1)

        private fun hasDateText(date: LocalDate): SemanticsMatcher =
            date.let {
                hasText(it.day.toString(), substring = true) and
                        hasText(it.month.number.toString(), substring = true) and
                        hasText(it.year.toString(), substring = true)
            }

        private fun hasIndeterminateProgress(): SemanticsMatcher =
            hasProgressBarRangeInfo(Indeterminate)
    }
}
