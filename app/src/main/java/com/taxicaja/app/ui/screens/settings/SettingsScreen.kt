package com.taxicaja.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taxicaja.app.data.datastore.UserRole
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: TaxiViewModel,
    onBack: () -> Unit
) {
    val preferences = viewModel.preferences.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val taxPercent = remember { mutableIntStateOf(preferences.value.taxPercent) }
    val maintenancePercent = remember { mutableIntStateOf(preferences.value.maintenancePercent) }
    val savingsPercent = remember { mutableIntStateOf(preferences.value.savingsPercent) }
    val selectedRole = remember { mutableStateOf(preferences.value.role) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Configuración", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Tu rol")
                RoleOption(
                    label = "Conductor",
                    value = UserRole.DRIVER,
                    selectedValue = selectedRole.value,
                    onSelect = { selectedRole.value = it }
                )
                RoleOption(
                    label = "Dueño",
                    value = UserRole.OWNER,
                    selectedValue = selectedRole.value,
                    onSelect = { selectedRole.value = it }
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Porcentajes de bolsillos")
                PercentField(label = "Impuestos", value = taxPercent)
                PercentField(label = "Mantenimiento", value = maintenancePercent)
                PercentField(label = "Ahorro", value = savingsPercent)
            }
        }

        Button(
            onClick = {
                coroutineScope.launch {
                    viewModel.updateRole(selectedRole.value)
                    viewModel.updatePocketPercentages(
                        taxPercent.intValue,
                        maintenancePercent.intValue,
                        savingsPercent.intValue
                    )
                }
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guardar")
        }
    }
}

@Composable
private fun RoleOption(label: String, value: String, selectedValue: String, onSelect: (String) -> Unit) {
    RowWithRadio(label = label, selected = selectedValue == value, onSelect = { onSelect(value) })
}

@Composable
private fun PercentField(label: String, value: MutableIntState) {
    OutlinedTextField(
        value = value.intValue.toString(),
        onValueChange = {
            val newValue = it.filter { char -> char.isDigit() }
                .takeIf { text -> text.isNotEmpty() }
                ?.toInt() ?: 0
            value.intValue = newValue
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("$label (%)") }
    )
}

@Composable
private fun RowWithRadio(label: String, selected: Boolean, onSelect: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label)
        RadioButton(selected = selected, onClick = onSelect)
    }
}
