package rs.lfdesigns.tripcalculator.trip

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Bottom
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Alignment.Companion.Top
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.common.injectedViewModel
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.theme.auxillaryText
import rs.lfdesigns.tripcalculator.theme.editText
import rs.lfdesigns.tripcalculator.theme.onSelectableDelegateActive
import rs.lfdesigns.tripcalculator.theme.onSelectableDelegateInactive
import rs.lfdesigns.tripcalculator.theme.priceText
import rs.lfdesigns.tripcalculator.theme.selectableDelegateActive
import rs.lfdesigns.tripcalculator.theme.selectableDelegateInactive
import rs.lfdesigns.tripcalculator.theme.standaloneButtonText
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.button_add
import tripcalculatorkmp.composeapp.generated.resources.icon_custom
import tripcalculatorkmp.composeapp.generated.resources.total_price
import tripcalculatorkmp.composeapp.generated.resources.trip_price
import tripcalculatorkmp.composeapp.generated.resources.trip_type_custom

@SingleIn(Trips::class)
@Composable
fun AddTripScreen(
    viewModel: AddTripViewModel =  injectedViewModel { addTripViewModelFactory.create() },
    onOperationComplete: () -> Unit,
    onAddClick: (Int) -> Unit = { price ->
        viewModel.addTrip(Trip(price))
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState == AddTripState.Added) {
        val operationComplete by rememberUpdatedState(onOperationComplete)

        LaunchedEffect(uiState) {
            operationComplete()
        }
    }

    AddTripScreenContents(onClick = onAddClick)
}

@Composable
fun AddTripScreenContents(onClick: (Int) -> Unit) {
    var currentType: TripType by rememberSaveable { mutableStateOf(TripType.Soko) }
    var tripPrice: Int by rememberSaveable { mutableIntStateOf(PriceSoko) }
    Surface(
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .selectableGroup()
        ) {
            tripTypes.map { type ->
                TripTypeDelegate(
                    type,
                    selected = currentType == type.type,
                    onSelected = {
                        currentType = it.type
                        tripPrice = it.price
                    })
                Spacer(modifier = Modifier.size(8.dp))
            }
            CustomTripDelegate(
                defaultValue = PriceDefaultCustom.toString(),
                selected = currentType == TripType.Custom,
                onSelected = { currentType = TripType.Custom },
                onValueChange = { price -> tripPrice = price })
            Spacer(modifier = Modifier.defaultMinSize(0.dp, 8.dp))
            Text(
                text = stringResource(Res.string.total_price, tripPrice),
                style = MaterialTheme.typography.auxillaryText,
                modifier = Modifier.align(End)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Button(
                onClick = { onClick(tripPrice) },
                modifier = Modifier
                    .wrapContentSize(unbounded = true)
                    .align(End),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = stringResource(Res.string.button_add),
                    style = MaterialTheme.typography.standaloneButtonText
                )
            }
        }
    }
}

@Composable
fun TripTypeDelegate(uiTrip: UITrip, selected: Boolean = false, onSelected: (UITrip) -> Unit) {
    TripTypeCommonDelegate(
        item = uiTrip,
        icon = rememberVectorPainter(vectorResource(uiTrip.iconResource)),
        description = stringResource(uiTrip.nameResource),
        selected = selected,
        itemText = {
            Text(
                text = stringResource(Res.string.trip_price, uiTrip.price),
                style = MaterialTheme.typography.priceText,
                modifier = Modifier
                    .padding(bottom = 8.dp, end = 8.dp)
                    .align(Bottom)
            )
        },
        onSelected = onSelected,
    )
}

@Composable
fun CustomTripDelegate(
    defaultValue: String,
    selected: Boolean = false,
    onSelected: () -> Unit,
    onValueChange: (Int) -> Unit
) {
    var text by remember { mutableStateOf(defaultValue) }

    TripTypeCommonDelegate(
        item = defaultValue,
        icon = rememberVectorPainter(vectorResource(Res.drawable.icon_custom)),
        description = stringResource(Res.string.trip_type_custom),
        selected = selected,
        itemText = {
            Column(
                Modifier
                    .align(Bottom)
                    .wrapContentWidth(unbounded = true)
                    .padding(bottom = 8.dp, end = 8.dp)
            ) {
                Crossfade(targetState = selected, label = "From unselected to selected") { state ->
                    if (state) {
                        DelegateCrossFadeFiller {
                            NumberTextField(text,
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .align(BottomEnd),
                                onValueChange = {
                                    text = it
                                    onValueChange(text.toValue())
                                })
                        }
                    } else {
                        DelegateCrossFadeFiller {
                            Text(
                                text = stringResource(
                                    Res.string.trip_price,
                                    text.toValue()
                                ),
                                modifier = Modifier.align(BottomEnd),
                                style = MaterialTheme.typography.priceText
                            )
                        }
                    }
                }
            }
        },
        onSelected = {
            onValueChange(text.toValue())
            onSelected()
        },
    )
}

@Composable
fun <T> TripTypeCommonDelegate(
    item: T,
    icon: Painter,
    description: String,
    itemText: @Composable (RowScope.() -> Unit),
    selected: Boolean,
    onSelected: (T) -> Unit
) {
    val buttonColor =
        if (selected) MaterialTheme.colorScheme.selectableDelegateActive else MaterialTheme.colorScheme.selectableDelegateInactive
    val buttonTextColor =
        if (selected) MaterialTheme.colorScheme.onSelectableDelegateActive else MaterialTheme.colorScheme.onSelectableDelegateInactive

    Card(
        modifier = Modifier
            .selectable(selected) {
                if (!selected) {
                    onSelected(item)
                }
            }
            .fillMaxWidth()
            .height(64.dp),
        colors = CardDefaults.cardColors(
            containerColor = buttonColor,
            contentColor = buttonTextColor
        ),
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .padding(top = 8.dp, start = 8.dp)
                    .align(Top)
            ) {
                Icon(
                    painter = icon,
                    tint = Color.White,
                    contentDescription = "Trip type",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = description)
            }
            Spacer(modifier = Modifier.weight(1f))
            itemText()
        }
    }
}

private fun String.toValue(): Int = toIntOrNull() ?: 0

@Composable
fun DelegateCrossFadeFiller(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(64.dp), content = content
    )
}

@Composable
fun NumberTextField(
    text: String,
    modifier: Modifier,
    onValueChange: (String) -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    var textFieldValueState by remember {
        mutableStateOf(
            TextFieldValue(
                text = text,
                selection = TextRange(text.length)
            )
        )
    }
    BasicTextField(
        value = textFieldValueState,
        onValueChange = {
            if (it.text.isDigitsOnly()) {
                textFieldValueState = it
                onValueChange(it.text)
            }
        },
        modifier = modifier.focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        textStyle = MaterialTheme.typography.editText.copy(textAlign = TextAlign.End),
        decorationBox = { innerTextField ->
            Card(
                modifier = Modifier
                    .wrapContentHeight(unbounded = true),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.align(Center)) {
                        innerTextField()
                    }
                }
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Preview(showBackground = true)
@Composable
fun AddTripScreenPreview() {
    TripCalculatorTheme {
        AddTripScreenContents(onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun TripTypeDelegateSelectedPreview() {
    TripCalculatorTheme {
        TripTypeDelegate(tripTypes.first(), selected = true, onSelected = {})
    }
}

@Preview(showBackground = true)
@Composable
fun TripTypeDelegatePreview() {
    TripCalculatorTheme {
        TripTypeDelegate(tripTypes.first(), onSelected = {})
    }
}

@Preview(showBackground = true)
@Composable
fun CustomTripDelegateEditablePreview() {
    TripCalculatorTheme {
        CustomTripDelegate(
            PriceDefaultCustom.toString(),
            selected = true,
            onSelected = {},
            onValueChange = {})
    }
}

@Preview(showBackground = true)
@Composable
fun CustomTripDelegatePreview() {
    TripCalculatorTheme {
        CustomTripDelegate(PriceDefaultCustom.toString(), onSelected = {}, onValueChange = {})
    }
}

private fun String.isDigitsOnly(): Boolean = runCatching { toInt() }.fold({ true }, { false })
