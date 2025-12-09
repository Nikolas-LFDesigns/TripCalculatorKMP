package rs.lfdesigns.tripcalculator

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.dialog
import rs.lfdesigns.tripcalculator.main.MainScreen
import rs.lfdesigns.tripcalculator.trip.AddTripScreen

enum class ScreenMapping(val value: String) {
    MainScreen("MainScreen"),
    AddTripScreen("AddTripScreen")
}

@OptIn(ExperimentalMaterial3Api::class)
fun NavGraphBuilder.bottomSheet(
    route: String,
    navController: NavController,
    content: @Composable (NavBackStackEntry) -> Unit
) {
    dialog(
        route = route,
        dialogProperties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) { backStackEntry ->
        val sheetState = rememberModalBottomSheetState()

        ModalBottomSheet(
            onDismissRequest = { navController.popBackStack() },
            sheetState = sheetState,
            shape = MaterialTheme.shapes.large.copy(
                topStart = CornerSize(8.dp),
                topEnd = CornerSize(8.dp)
            )
        ) {
            content(backStackEntry)
        }
    }
}

/** Central navigation router. */
@Composable
fun MainNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = ScreenMapping.MainScreen.value) {
        composable(ScreenMapping.MainScreen.value) {
            MainScreen(onAddAction = {
                navController.navigate(ScreenMapping.AddTripScreen.value)
            })
        }
        bottomSheet(ScreenMapping.AddTripScreen.value, navController) {
            AddTripScreen(onOperationComplete = {
                navController.popBackStack()
            })
        }
    }
}
