package com.taxicaja.app.ui.screens.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxicaja.app.data.local.entity.MaintenanceEntity
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MaintenanceScreen(
    viewModel: TaxiViewModel,
    onBack: () -> Unit
) {
    val maintenanceItems = viewModel.maintenance.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val serviceState = remember { mutableStateOf("") }
    val costState = remember { mutableStateOf("") }
    val kmState = remember { mutableStateOf("") }
    val formatter = DateTimeFormatter.ofPattern("dd MMM")

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Mantenimiento", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = serviceState.value,
            onValueChange = { serviceState.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Servicio") }
        )

        OutlinedTextField(
            value = costState.value,
            onValueChange = { costState.value = it.filter { char -> char.isDigit() || char == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Costo") }
        )

        OutlinedTextField(
            value = kmState.value,
            onValueChange = { kmState.value = it.filter { char -> char.isDigit() } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Kilometraje actual") }
        )

        Button(
            onClick = {
                val cost = costState.value.toDoubleOrNull() ?: return@Button
                val km = kmState.value.toIntOrNull() ?: return@Button
                val maintenance = MaintenanceEntity(
                    vehicleId = "default",
                    service = serviceState.value,
                    cost = cost,
                    km = km,
                    nextDueDate = LocalDate.now().plusDays(30),
                    nextDueKm = km + 5000
                )
                coroutineScope.launch { viewModel.saveMaintenance(maintenance) }
                serviceState.value = ""
                costState.value = ""
                kmState.value = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guardar recordatorio")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(maintenanceItems.value) { item ->
                MaintenanceCard(item = item, formatter = formatter)
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Volver")
        }
    }
}

@Composable
private fun MaintenanceCard(item: MaintenanceEntity, formatter: DateTimeFormatter) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = item.service, fontWeight = FontWeight.Bold)
            Text(text = "Costo: $${String.format("%.2f", item.cost)}")
            item.nextDueDate?.let { Text(text = "Próximo: ${it.format(formatter)}") }
            item.nextDueKm?.let { Text(text = "Próximo Km: $it") }
        }
    }
}
