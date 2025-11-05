package com.taxicaja.app.ui.screens.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxicaja.app.data.local.entity.TransactionEntity
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    viewModel: TaxiViewModel,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val coroutineScope = rememberCoroutineScope()

    val amountState = remember { mutableStateOf("") }
    val notesState = remember { mutableStateOf("") }
    val typeState = remember { mutableStateOf("income") }
    val categoryState = remember { mutableStateOf("gasolina") }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Registrar movimiento",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = typeState.value == "income",
                onClick = { typeState.value = "income" },
                label = { Text("Ingreso") }
            )
            SegmentedButton(
                selected = typeState.value == "expense",
                onClick = { typeState.value = "expense" },
                label = { Text("Gasto") }
            )
            SegmentedButton(
                selected = typeState.value == "rental",
                onClick = { typeState.value = "rental" },
                label = { Text("Alquiler") }
            )
        }

        OutlinedTextField(
            value = amountState.value,
            onValueChange = { amountState.value = it.filter { char -> char.isDigit() || char == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Monto") }
        )

        OutlinedTextField(
            value = categoryState.value,
            onValueChange = { categoryState.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Categoría") }
        )

        OutlinedTextField(
            value = notesState.value,
            onValueChange = { notesState.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Notas") }
        )

        Button(
            onClick = {
                val amount = amountState.value.toDoubleOrNull()
                if (amount == null) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Ingresa un monto válido")
                    }
                    return@Button
                }
                val transaction = TransactionEntity(
                    type = typeState.value,
                    category = categoryState.value,
                    amount = amount,
                    paymentMethod = "efectivo",
                    notes = notesState.value.ifBlank { null },
                    date = LocalDate.now(),
                    photo = null
                )
                viewModel.saveTransaction(transaction)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Movimiento guardado")
                }
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guardar")
        }
    }
}
