package rs.lfdesigns.tripcalculator.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.theme.calendarTitle
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.cancel
import tripcalculatorkmp.composeapp.generated.resources.choose_date
import tripcalculatorkmp.composeapp.generated.resources.ok


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDatePickerDialog(
    modifier: Modifier = Modifier,
    datePickerState: DatePickerState,
    onDismissRequest: () -> Unit,
    onDateChanged: (LocalDate) -> Unit
) {
    DatePickerDialog(
        modifier = modifier,
        onDismissRequest = { onDismissRequest() },
        confirmButton = {
            DialogButton(
                text = stringResource(Res.string.ok),
                onClick = {
                    onDismissRequest()
                    onDateChanged(
                        LocalDate.fromMillis(datePickerState.selectedDateMillis ?: 0)
                    )
                })
        }, dismissButton = {
            DialogButton(text = stringResource(Res.string.cancel), onClick = { onDismissRequest() })
        }) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = stringResource(Res.string.choose_date),
                    style = MaterialTheme.typography.calendarTitle,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                )
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun DatePickerDialogPreview() {
    TripCalculatorTheme {
        val state =
            rememberDatePickerState(LocalDate.now().millis)
        MaterialDatePickerDialog(modifier = Modifier, state, {}, {})
    }
}
