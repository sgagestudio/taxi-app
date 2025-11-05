package com.taxicaja.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val driverName: String,
    val amount: Double,
    val dueDate: LocalDate,
    val status: String
)
