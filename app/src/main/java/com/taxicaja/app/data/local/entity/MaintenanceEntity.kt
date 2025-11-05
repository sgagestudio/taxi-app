package com.taxicaja.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "maintenance")
data class MaintenanceEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val vehicleId: String,
    val service: String,
    val cost: Double,
    val km: Int,
    val nextDueDate: LocalDate?,
    val nextDueKm: Int?
)
