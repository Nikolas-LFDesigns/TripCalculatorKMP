package rs.lfdesigns.tripcalculator.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun TripCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

val ColorScheme.selectableDelegateActive: Color @Composable
    get() = if (!isSystemInDarkTheme()) DelegateBlue else DelegateBlueDark

val ColorScheme.selectableDelegateInactive: Color @Composable
    get() = if (!isSystemInDarkTheme()) DelegateBlueInactive else DelegateBlueDarkInactive

val ColorScheme.onSelectableDelegateActive: Color @Composable
get() = if (!isSystemInDarkTheme()) OnDelegateBlue else OnDelegateBlueDark

val ColorScheme.onSelectableDelegateInactive: Color @Composable
get() = if (!isSystemInDarkTheme()) OnDelegateBlueInactive else OnDelegateBlueDarkInactive

val ColorScheme.delegateRemoved: Color @Composable
get() = if (!isSystemInDarkTheme()) DelegateRemoved else DelegateRemovedDark

val ColorScheme.onDelegateRemoved: Color @Composable
get() = if (!isSystemInDarkTheme()) OnDelegateRemoved else OnDelegateRemovedDark