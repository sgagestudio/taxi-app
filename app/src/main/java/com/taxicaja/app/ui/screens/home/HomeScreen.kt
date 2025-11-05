package com.taxicaja.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaxiAlert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxicaja.app.ui.navigation.NavRoutes
import com.taxicaja.app.ui.viewmodel.TaxiViewModel

@Composable
fun HomeScreen(
    viewModel: TaxiViewModel,
    onNavigate: (NavRoutes) -> Unit,
    paddingValues: PaddingValues,
    snackbarHostState: SnackbarHostState
) {
    val summary by viewModel.dailySummary.collectAsState()
    val alertMissing by viewModel.missingEntryAlert.collectAsState()
    val alertExpenses by viewModel.expenseSpikeAlert.collectAsState()

    LaunchedEffect(alertMissing, alertExpenses) {
        val message = when {
            alertMissing -> "No registraste movimientos hoy."
            alertExpenses -> "Tus gastos superan el promedio."
            else -> null
        }
        if (message != null) {
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Resumen de hoy",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        summary?.let {
            DailySummaryCard(
                income = it.totalIncome,
                expense = it.totalExpense,
                rental = it.totalRental,
                net = it.netProfit,
                tax = it.taxPocket,
                maintenance = it.maintenancePocket,
                savings = it.savingsPocket
            )
        } ?: PlaceholderSummary()

        Button(
            onClick = { onNavigate(NavRoutes.TRANSACTION) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Registrar ingreso o gasto")
        }

        Text(
            text = "Acciones rápidas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                QuickActionCard(
                    title = "Cierre del día",
                    description = "Consulta tu ganancia neta",
                    icon = Icons.Default.Dashboard,
                    onClick = { onNavigate(NavRoutes.SUMMARY) }
                )
            }
            item {
                QuickActionCard(
                    title = "Pagos alquiler",
                    description = "Controla cobros y atrasos",
                    icon = Icons.Default.TaxiAlert,
                    onClick = { onNavigate(NavRoutes.RENTAL) }
                )
            }
            item {
                QuickActionCard(
                    title = "Mantenimiento",
                    description = "Revisa servicios pendientes",
                    icon = Icons.Default.Build,
                    onClick = { onNavigate(NavRoutes.MAINTENANCE) }
                )
            }
            item {
                QuickActionCard(
                    title = "Ajustes",
                    description = "Configura bolsillos y recordatorios",
                    icon = Icons.Default.Settings,
                    onClick = { onNavigate(NavRoutes.SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun DailySummaryCard(
    income: Double,
    expense: Double,
    rental: Double,
    net: Double,
    tax: Double,
    maintenance: Double,
    savings: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryRow("Ingresos", income)
            SummaryRow("Gastos", expense)
            SummaryRow("Alquiler", rental)
            SummaryRow("Ganancia neta", net, highlight = true)
            SummaryRow("Imp. / Bolsillo", tax)
            SummaryRow("Mantenimiento", maintenance)
            SummaryRow("Ahorro", savings)
        }
    }
}

@Composable
private fun PlaceholderSummary() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Todavía no hay registros hoy.")
            Text(text = "Toca el botón para registrar tu primer movimiento.")
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: Double, highlight: Boolean = false) {
    val color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Text(
        text = "$label: $${String.format("%.2f", value)}",
        color = color
    )
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Text(text = title, fontWeight = FontWeight.SemiBold)
            Text(text = description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
