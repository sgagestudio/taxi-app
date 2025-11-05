package com.taxicaja.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val type: String,
    val category: String,
    val amount: Double,
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String,
    val notes: String?,
    val date: LocalDate,
    val photo: String?
)
