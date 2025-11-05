package com.taxicaja.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taxicaja.app.data.datastore.UserPreferences
import com.taxicaja.app.data.repository.TaxiRepository
import com.taxicaja.app.data.local.entity.MaintenanceEntity
import com.taxicaja.app.data.local.entity.RentalEntity
import com.taxicaja.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TaxiViewModel(private val repository: TaxiRepository) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences("driver", 10, 5, 5, "default", true)
        )

    val dailyTransactions = selectedDate
        .flatMapLatest { date -> repository.transactionsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dailySummary = selectedDate
        .flatMapLatest { date -> repository.dailySummary(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val weeklySummaries = selectedDate
        .flatMapLatest { date -> repository.weeklySummaries(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthlySummaries = selectedDate
        .flatMapLatest { date -> repository.monthlySummaries(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val rentals = repository.rentals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val maintenance = repository.maintenanceReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val missingEntryAlert = selectedDate
        .flatMapLatest { date -> repository.alertForMissingEntries(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val expenseSpikeAlert = selectedDate
        .flatMapLatest { date -> repository.expenseAlert(date.minusDays(6), date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(transaction)
            repository.updateDailySummary(transaction.date)
        }
    }

    fun saveRental(rental: RentalEntity) {
        viewModelScope.launch {
            repository.saveRental(rental)
        }
    }

    fun saveMaintenance(maintenance: MaintenanceEntity) {
        viewModelScope.launch {
            repository.saveMaintenance(maintenance)
        }
    }

    fun updateRole(role: String) {
        viewModelScope.launch {
            repository.updateRole(role)
        }
    }

    fun updatePocketPercentages(tax: Int, maintenance: Int, savings: Int) {
        viewModelScope.launch {
            repository.updatePercentages(tax, maintenance, savings)
        }
    }

    fun updateDailyReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateDailyReminder(enabled)
        }
    }
}

class TaxiViewModelFactory(private val repository: TaxiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaxiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaxiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
