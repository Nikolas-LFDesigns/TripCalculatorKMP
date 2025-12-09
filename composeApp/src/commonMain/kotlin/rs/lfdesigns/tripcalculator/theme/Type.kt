package rs.lfdesigns.tripcalculator.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

/** Text style used for top bar title. */
val Typography.topBarTitle: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Thin,
            fontSize = 32.sp,
            letterSpacing = 1.sp
        )
    }

/** Text style used for list item main text. */
val Typography.listItemText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            letterSpacing = 0.5.sp
        )
    }

/** Text style used for list item secondary text. */
val Typography.listItemSecondaryText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Light,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            letterSpacing = 0.75.sp
        )
    }

/** Text style used for list item main text. */
val Typography.editText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            letterSpacing = 0.75.sp
        )
    }

/** Text style used for indicating a price in a delegate. */
val Typography.priceText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            letterSpacing = 0.75.sp
        )
    }

/** Text style used for indicating a price in a delegate. */
val Typography.auxillaryText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

/** Text style used for text in out-of-group button. */
val Typography.standaloneButtonText: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 20.sp,
            letterSpacing = 0.5.sp
        )
    }

/** Text style used for remove swipeable. */
val Typography.swipeableRemove: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            letterSpacing = 0.5.sp
        )
    }

/** Text style used for top bar title. */
val Typography.calendarTitle: TextStyle
    @Composable
    get() {
        return TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Thin,
            fontSize = 20.sp,
            letterSpacing = 1.sp
        )
    }
