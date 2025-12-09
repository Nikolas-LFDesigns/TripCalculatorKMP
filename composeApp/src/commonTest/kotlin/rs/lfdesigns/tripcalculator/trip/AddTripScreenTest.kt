package rs.lfdesigns.tripcalculator.trip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.resetCalls
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verify.VerifyMode.Companion.order
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.jetbrains.compose.resources.getString
import rs.lfdesigns.tripcalculator.testing.TestLifecycleOwner
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.trip.TripType.Soko
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.button_add
import tripcalculatorkmp.composeapp.generated.resources.icon_soko
import tripcalculatorkmp.composeapp.generated.resources.total_price
import tripcalculatorkmp.composeapp.generated.resources.trip_price
import tripcalculatorkmp.composeapp.generated.resources.trip_type_custom
import tripcalculatorkmp.composeapp.generated.resources.trip_type_soko
import tripcalculatorkmp.composeapp.generated.resources.trip_type_train
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

/** Tests for [AddTripScreen]. */
class AddTripScreenTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val coroutineScope = CoroutineScope(UnconfinedTestDispatcher())

    private val viewModel = mock<AddTripViewModel>(MockMode.autoUnit)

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

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreen() = runComposeUiTest {
        every { viewModel.uiState } returns flowOf(AddTripState.Normal).stateIn(coroutineScope)

        setContent {
            TripCalculatorTheme {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides TestLifecycleOwner()
                ) {
                    AddTripScreen(viewModel = viewModel, onOperationComplete = {})
                }
            }
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreenOperationComplete() = runComposeUiTest {
        val onOperationComplete = mock<() -> Unit>(MockMode.autoUnit)

        every { viewModel.uiState } returns flowOf(AddTripState.Added).stateIn(coroutineScope)

        setContent {
            TripCalculatorTheme {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides TestLifecycleOwner()
                ) {
                    AddTripScreen(viewModel = viewModel, onOperationComplete)
                }
            }
        }

        verify { onOperationComplete() }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreenContents() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                AddTripScreenContents {}
            }
        }

        listOf(
            getString(Res.string.trip_type_soko),
            getString(Res.string.trip_type_train),
            getString(Res.string.trip_type_custom)
        ).forEach { text ->
            onNodeWithText(text)
                .assertExists(errorMessageOnFail = "Did not find a control for train type")
        }

        listOf(
            PriceSoko,
            PriceTrain,
            PriceDefaultCustom
        ).forEach { price ->
            onNodeWithText(getString(Res.string.trip_price, price))
                .assertExists(errorMessageOnFail = "Did not find a control for price")
        }

        onNode(isSelected()).assertTextEquals(
            getString(Res.string.trip_type_soko),
            getString(Res.string.trip_price, PriceSoko)
        )
        getString(Res.string.total_price, PriceSoko).let { text ->
            onNodeWithText(text)
                .assertExists(errorMessageOnFail = "Selected control does not match!")
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreenContentsSelectSibling() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                AddTripScreenContents {}
            }
        }

        onNode(
            hasTextExactly(
                getString(Res.string.trip_type_train),
                getString(Res.string.trip_price, PriceTrain)
            )
        ).performClick()

        onNode(isSelected()).assertTextEquals(
            getString(Res.string.trip_type_train),
            getString(Res.string.trip_price, PriceTrain)
        )
        getString(Res.string.total_price, PriceTrain).let { text ->
            onNodeWithText(text)
                .assertExists(errorMessageOnFail = "Selected control does not match!")
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreenContentsSelectCustom() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                AddTripScreenContents {}
            }
        }

        onNode(
            hasTextExactly(
                getString(Res.string.trip_type_custom),
                getString(Res.string.trip_price, PriceDefaultCustom)
            )
        ).performClick()

        onNode(isSelected()).assertTextEquals(
            getString(Res.string.trip_type_custom)
        )
        getString(Res.string.total_price, PriceDefaultCustom).let { text ->
            onNodeWithText(text)
                .assertExists(errorMessageOnFail = "Selected control does not match!")
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun addTripScreenContentsAddClicked() = runComposeUiTest {
        val onAddClick = mock<(Int) -> Unit>(MockMode.autoUnit)

        setContent {
            TripCalculatorTheme {
                AddTripScreenContents(onAddClick)
            }
        }

        onNode(isSelected()).assertTextEquals(
            getString(Res.string.trip_type_soko),
            getString(Res.string.trip_price, PriceSoko)
        )

        onNodeWithText(getString(Res.string.button_add)).performClick()

        verify { onAddClick.invoke(PriceSoko) }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun tripTypeCommonDelegate() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                TripTypeCommonDelegate(
                    item = Unit,
                    icon = ColorPainter(Color.Red),
                    description = DELEGATE_DESCRIPTION,
                    selected = false,
                    itemText = {}, onSelected = {}
                )
            }
        }

        onNodeWithText(DELEGATE_DESCRIPTION)
            .assertExists("Provided description doesn't match!")
        // TODO: test icon, text and unselected background color
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun tripTypeCommonDelegateSelected() = runComposeUiTest {
        val onSelected = mock<(Int) -> Unit>(MockMode.autoUnit)
        val item = 1

        setContent {
            var selectedState by remember { mutableStateOf(false) }

            TripCalculatorTheme {
                TripTypeCommonDelegate(
                    item = item,
                    icon = ColorPainter(Color.Red),
                    description = "",
                    selected = selectedState,
                    itemText = {}, onSelected = {
                        selectedState = !selectedState
                        onSelected(item)
                    }
                )
            }
        }

        onNode(isSelectable()).performClick()

        verify { onSelected(item) }

        // TODO: test selected background color
    }


    @Test
    @OptIn(ExperimentalTestApi::class)
    fun tripTypeCommonDelegateSelectUnselect() = runComposeUiTest {
        val onSelected = mock<(Int) -> Unit>(MockMode.autoUnit)
        val item = 1

        setContent {
            var selectedState by remember { mutableStateOf(false) }

            TripCalculatorTheme {
                TripTypeCommonDelegate(
                    item = item,
                    icon = ColorPainter(Color.Red),
                    description = "",
                    selected = selectedState,
                    itemText = {}, onSelected = {
                        selectedState = !selectedState
                        onSelected(item)
                    }
                )
            }
        }

        with(onNode(isSelectable())) {
            performClick()
            verify { onSelected(item) }

            resetCalls(onSelected)
            performClick()
            verify(exactly(0)) { onSelected(any()) }
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun tripTypeDelegate() = runComposeUiTest {
        val tripDescription = UITrip(
            type = Soko,
            nameResource = Res.string.trip_type_soko,
            iconResource = Res.drawable.icon_soko,
            price = PriceSoko
        )

        setContent {
            TripCalculatorTheme {
                TripTypeDelegate(tripDescription, onSelected = {})
            }
        }

        getString(tripDescription.nameResource).let { text ->
            onNodeWithText(text).assertExists("Provided description doesn't match!")
        }
        getString(Res.string.trip_price, tripDescription.price).let { text ->
            onNodeWithText(text).assertExists("Provided price doesn't match!")
        }
        // TODO: test icon is applied.
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun customTripDelegate() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                CustomTripDelegate(
                    defaultValue = PriceSoko.toString(),
                    onSelected = {},
                    onValueChange = {}
                )
            }
        }
        getString(Res.string.trip_price, PriceSoko).let { text ->
            onNodeWithText(text).assertExists("Provided price doesn't match!")
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun customTripDelegateValueChangeOnSelected() = runComposeUiTest {
        val onSelected = mock<() -> Unit>(MockMode.autoUnit)
        val onValueChange = mock<(Int) -> Unit>(MockMode.autoUnit)

        setContent {
            var selectedState by remember { mutableStateOf(false) }

            TripCalculatorTheme {
                CustomTripDelegate(
                    defaultValue = PriceSoko.toString(),
                    selected = selectedState,
                    onSelected = {
                        selectedState = !selectedState
                        onSelected()
                    },
                    onValueChange = onValueChange
                )
            }
        }

        onNode(isSelectable()).performClick()
        waitForIdle()

        verify(order) {
            onValueChange(PriceSoko)
            onSelected()
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun customTripDelegateValueChangeOnEdited() = runComposeUiTest {
        val onSelected = mock<() -> Unit>(MockMode.autoUnit)
        val onValueChange = mock<(Int) -> Unit>(MockMode.autoUnit)

        setContent {
            var selectedState by remember { mutableStateOf(false) }

            TripCalculatorTheme {
                CustomTripDelegate(
                    defaultValue = PriceSoko.toString(),
                    selected = selectedState,
                    onSelected = {
                        selectedState = !selectedState
                        onSelected()
                    },
                    onValueChange = onValueChange
                )
            }
        }

        onNode(isSelectable()).performClick()
        waitForIdle()

        val newPrice = 300
        onNodeWithText(PriceSoko.toString())
            .performTextReplacement(newPrice.toString())

        verify { onValueChange(newPrice) }
        onNodeWithText(newPrice.toString()).assertExists()
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun delegateCrossFadeFiller() = runComposeUiTest {
        setContent {
            TripCalculatorTheme {
                DelegateCrossFadeFiller {
                    Spacer(
                        modifier = Modifier
                            .testTag("testBox")
                            .background(Color.Red) // debug display.
                            .matchParentSize()
                    )
                }
            }
        }

        onRoot().getBoundsInRoot().height.let { rootHeight ->
            onNodeWithTag("testBox")
                .assertWidthIsEqualTo(64.dp)
                .assertHeightIsEqualTo(rootHeight)
        }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun numberTextField() = runComposeUiTest {
        val value = "3000"

        setContent {
            TripCalculatorTheme {
                NumberTextField(text = value, modifier = Modifier)
            }
        }

        onNodeWithText(value)
            .assertExists()
            .assertIsFocused()
            .also { interaction ->
                with(interaction.fetchSemanticsNode().config[TextSelectionRange]) {
                    assertTrue { min == value.length }
                    assertTrue { max == value.length }
                }
            }
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun numberTextFieldValueChanged() = runComposeUiTest {
        val onValueChange = mock<(String) -> Unit>(MockMode.autoUnit)
        val value = "3000"

        setContent {
            var text by remember { mutableStateOf(value) }

            TripCalculatorTheme {
                NumberTextField(text = text, modifier = Modifier, onValueChange = {
                    text = it
                    onValueChange(it)
                })
            }
        }

        val newValue = "200"
        onNodeWithText(value).performTextReplacement(newValue)

        verify { onValueChange(newValue) }
        onNodeWithText(newValue).assertExists()
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun numberTextFieldValueNotNumberBlocked() = runComposeUiTest {
        val onValueChange = mock<(String) -> Unit>(MockMode.autoUnit)
        val value = "3000"

        setContent {
            var text by remember { mutableStateOf(value) }

            TripCalculatorTheme {
                NumberTextField(text = text, modifier = Modifier, onValueChange = {
                    text = it
                    onValueChange(it)
                })
            }
        }

        val newValue = "abc"
        onNodeWithText(value).performTextInput(newValue)

        verify(exactly(0)) { onValueChange(any()) }
        onNodeWithText(value + newValue).assertDoesNotExist()
    }

    companion object {
        private const val PriceSoko = 430
        private const val PriceTrain = 373
        private const val PriceDefaultCustom = 573
        private const val DELEGATE_DESCRIPTION = "delegate"
    }
}
