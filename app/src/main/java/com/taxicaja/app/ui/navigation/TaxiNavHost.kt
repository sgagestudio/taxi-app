package com.taxicaja.app.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.taxicaja.app.ui.screens.home.HomeScreen
import com.taxicaja.app.ui.screens.maintenance.MaintenanceScreen
import com.taxicaja.app.ui.screens.rental.RentalScreen
import com.taxicaja.app.ui.screens.settings.SettingsScreen
import com.taxicaja.app.ui.screens.summary.SummaryScreen
import com.taxicaja.app.ui.screens.transaction.TransactionScreen
import com.taxicaja.app.ui.viewmodel.TaxiViewModel

@Composable
fun TaxiNavHost(
    navController: NavHostController,
    viewModel: TaxiViewModel,
    paddingValues: PaddingValues,
    snackbarHostState: SnackbarHostState
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.HOME.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(NavRoutes.HOME.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigate = { navController.navigate(it.route) },
                paddingValues = paddingValues,
                snackbarHostState = snackbarHostState
            )
        }
        composable(NavRoutes.TRANSACTION.route) {
            TransactionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                snackbarHostState = snackbarHostState
            )
        }
        composable(NavRoutes.SUMMARY.route) {
            SummaryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.RENTAL.route) {
            RentalScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.MAINTENANCE.route) {
            MaintenanceScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.SETTINGS.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
