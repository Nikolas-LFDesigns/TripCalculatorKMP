package rs.lfdesigns.tripcalculator.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Bottom
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.theme.listItemSecondaryText
import rs.lfdesigns.tripcalculator.theme.listItemText
import rs.lfdesigns.tripcalculator.trip.Trip
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.trip_price

@Composable
fun PriceDelegate(trip: Trip) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier.semantics(mergeDescendants = true) {}
    ) {
        Row(
            modifier = Modifier
                .height(64.dp)
                .padding(8.dp)
        ) {
            Text(
                text = LocalDateTime.fromMillis(trip.timestamp)
                    .format(LocalDateTime.Format { day(); char('.'); monthNumber(); char('.'); year() }),
                style = MaterialTheme.typography.listItemSecondaryText,
                modifier = Modifier.align(Bottom)
            )
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Text(
                text = stringResource(Res.string.trip_price, trip.price),
                style = MaterialTheme.typography.listItemText,
                modifier = Modifier.align(CenterVertically)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PriceDelegatePreview() {
    TripCalculatorTheme {
        PriceDelegate(Trip(373, timestamp = 0))
    }
}