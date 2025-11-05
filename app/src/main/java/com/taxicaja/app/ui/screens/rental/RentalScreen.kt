package com.taxicaja.app.ui.screens.rental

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
import com.taxicaja.app.data.local.entity.RentalEntity
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun RentalScreen(
    viewModel: TaxiViewModel,
    onBack: () -> Unit
) {
    val rentals = viewModel.rentals.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val driverNameState = remember { mutableStateOf("") }
    val amountState = remember { mutableStateOf("") }
    val dueDateFormatter = DateTimeFormatter.ofPattern("dd/MM")

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Control de alquiler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = driverNameState.value,
            onValueChange = { driverNameState.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Conductor") }
        )

        OutlinedTextField(
            value = amountState.value,
            onValueChange = { amountState.value = it.filter { char -> char.isDigit() || char == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Monto diario") }
        )

        Button(
            onClick = {
                val amount = amountState.value.toDoubleOrNull() ?: return@Button
                val rental = RentalEntity(
                    driverName = driverNameState.value,
                    amount = amount,
                    dueDate = LocalDate.now().plusDays(1),
                    status = "pending"
                )
                coroutineScope.launch { viewModel.saveRental(rental) }
                driverNameState.value = ""
                amountState.value = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Registrar pago")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(rentals.value) { rentalItem ->
                RentalCard(rental = rentalItem, formatter = dueDateFormatter)
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Volver")
        }
    }
}

@Composable
private fun RentalCard(rental: RentalEntity, formatter: DateTimeFormatter) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = rental.driverName, fontWeight = FontWeight.Bold)
            Text(text = "Monto: $${String.format("%.2f", rental.amount)}")
            Text(text = "Vence: ${rental.dueDate.format(formatter)}")
            Text(text = "Estado: ${rental.status}")
        }
    }
}
