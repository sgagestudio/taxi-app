package com.taxicaja.app.ui.screens.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxicaja.app.data.local.entity.DailySummaryEntity
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import java.time.format.DateTimeFormatter

@Composable
fun SummaryScreen(
    viewModel: TaxiViewModel,
    onBack: () -> Unit
) {
    val dailySummary by viewModel.dailySummary.collectAsState()
    val weeklySummaries by viewModel.weeklySummaries.collectAsState()
    val monthlySummaries by viewModel.monthlySummaries.collectAsState()
    val formatter = DateTimeFormatter.ofPattern("dd MMM")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Cierre del día", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        dailySummary?.let {
            SummaryCard(title = "Hoy", description = "Ganancia neta", amount = it.netProfit)
            SummaryCard(title = "Imp. a guardar", description = "Bolsa impuestos", amount = it.taxPocket)
            SummaryCard(title = "Mantenimiento", description = "Reserva diaria", amount = it.maintenancePocket)
            SummaryCard(title = "Ahorro", description = "Meta diaria", amount = it.savingsPocket)
        }

        Text(text = "Resumen semanal", style = MaterialTheme.typography.titleMedium)
        SummaryList(weeklySummaries, formatter)

        Text(text = "Resumen mensual", style = MaterialTheme.typography.titleMedium)
        SummaryList(monthlySummaries, formatter)

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Volver")
        }
    }
}

@Composable
private fun SummaryList(entries: List<DailySummaryEntity>, formatter: DateTimeFormatter) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        entries.take(7).forEach { summary ->
            SummaryCard(
                title = summary.date.format(formatter),
                description = "Ganancia",
                amount = summary.netProfit
            )
        }
    }
}

@Composable
private fun SummaryCard(title: String, description: String, amount: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold)
            Text(text = description, style = MaterialTheme.typography.bodySmall)
            Text(text = "$${String.format("%.2f", amount)}", style = MaterialTheme.typography.titleLarge)
        }
    }
}
