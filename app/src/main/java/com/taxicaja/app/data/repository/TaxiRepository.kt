package com.taxicaja.app.data.repository

import android.content.Context
import com.taxicaja.app.data.datastore.UserPreferences
import com.taxicaja.app.data.datastore.UserPreferencesDataStore
import com.taxicaja.app.data.local.AppDatabase
import com.taxicaja.app.data.local.entity.DailySummaryEntity
import com.taxicaja.app.data.local.entity.MaintenanceEntity
import com.taxicaja.app.data.local.entity.RentalEntity
import com.taxicaja.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

class TaxiRepository(
    private val database: AppDatabase,
    context: Context
) {
    private val preferencesDataStore = UserPreferencesDataStore(context)

    val preferences: Flow<UserPreferences> = preferencesDataStore.preferencesFlow

    fun transactionsForDate(date: LocalDate) = database.transactionDao().getTransactionsByDate(date)

    fun rentals(): Flow<List<RentalEntity>> = database.rentalDao().getRentals()

    fun maintenanceReminders(): Flow<List<MaintenanceEntity>> = database.maintenanceDao().getUpcomingMaintenance()

    fun dailySummary(date: LocalDate): Flow<DailySummaryEntity?> = database.dailySummaryDao().getSummaryByDate(date)

    fun weeklySummaries(endDate: LocalDate): Flow<List<DailySummaryEntity>> {
        val start = endDate.minusDays(6)
        return database.dailySummaryDao().getSummariesBetween(start, endDate)
    }

    fun monthlySummaries(endDate: LocalDate): Flow<List<DailySummaryEntity>> {
        val start = endDate.minusDays(29)
        return database.dailySummaryDao().getSummariesBetween(start, endDate)
    }

    fun alertForMissingEntries(date: LocalDate): Flow<Boolean> {
        return database.transactionDao().countTransactionsForDate(date).map { it == 0 }
    }

    fun expenseAlert(start: LocalDate, end: LocalDate): Flow<Boolean> {
        val expenseFlow = database.transactionDao().getSumByTypeAndRange("expense", start, end)
        val previous = database.transactionDao().getSumByTypeAndRange("expense", start.minusDays(7), end.minusDays(7))
        return expenseFlow.combine(previous) { current, previousWeek ->
            if (current == null || previousWeek == null || previousWeek == 0.0) return@combine false
            current > previousWeek * 1.2
        }
    }

    suspend fun saveTransaction(transaction: TransactionEntity) {
        withContext(Dispatchers.IO) {
            database.transactionDao().upsert(transaction)
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        withContext(Dispatchers.IO) {
            database.transactionDao().delete(transaction)
        }
    }

    suspend fun saveRental(rental: RentalEntity) {
        withContext(Dispatchers.IO) {
            database.rentalDao().upsert(rental)
        }
    }

    suspend fun saveMaintenance(maintenance: MaintenanceEntity) {
        withContext(Dispatchers.IO) {
            database.maintenanceDao().upsert(maintenance)
        }
    }

    suspend fun updateDailySummary(date: LocalDate) {
        withContext(Dispatchers.IO) {
            val income = database.transactionDao().getSumByTypeAndRange("income", date, date).first() ?: 0.0
            val expense = database.transactionDao().getSumByTypeAndRange("expense", date, date).first() ?: 0.0
            val rentals = database.transactionDao().getSumByTypeAndRange("rental", date, date).first() ?: 0.0
            val prefs = preferences.first()
            val net = income - expense - rentals
            val taxPocket = income * prefs.taxPercent / 100.0
            val maintenancePocket = income * prefs.maintenancePercent / 100.0
            val savingsPocket = income * prefs.savingsPercent / 100.0
            database.dailySummaryDao().upsert(
                DailySummaryEntity(
                    date = date,
                    totalIncome = income,
                    totalExpense = expense,
                    totalRental = rentals,
                    netProfit = net,
                    taxPocket = taxPocket,
                    savingsPocket = savingsPocket,
                    maintenancePocket = maintenancePocket
                )
            )
        }
    }

    suspend fun updateRole(role: String) {
        preferencesDataStore.updateRole(role)
    }

    suspend fun updatePercentages(tax: Int, maintenance: Int, savings: Int) {
        preferencesDataStore.updatePercentages(tax, maintenance, savings)
    }

    suspend fun updateDailyReminder(enabled: Boolean) {
        preferencesDataStore.updateDailyReminder(enabled)
    }
}
