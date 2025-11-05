package com.taxicaja.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_summaries")
data class DailySummaryEntity(
    @PrimaryKey
    val date: LocalDate,
    val totalIncome: Double,
    val totalExpense: Double,
    val totalRental: Double,
    val netProfit: Double,
    val taxPocket: Double,
    val savingsPocket: Double,
    val maintenancePocket: Double
)
