package com.taxicaja.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.taxicaja.app.ui.navigation.TaxiNavHost
import com.taxicaja.app.ui.viewmodel.TaxiViewModel

@Composable
fun TaxiCajaApp(viewModel: TaxiViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        TaxiNavHost(
            navController = navController,
            viewModel = viewModel,
            paddingValues = paddingValues,
            snackbarHostState = snackbarHostState
        )
    }
}
