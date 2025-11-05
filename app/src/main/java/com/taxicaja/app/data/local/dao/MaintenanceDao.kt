package com.taxicaja.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.taxicaja.app.data.local.entity.MaintenanceEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MaintenanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(maintenance: MaintenanceEntity)

    @Delete
    suspend fun delete(maintenance: MaintenanceEntity)

    @Query("SELECT * FROM maintenance ORDER BY nextDueDate ASC")
    fun getUpcomingMaintenance(): Flow<List<MaintenanceEntity>>

    @Query("SELECT * FROM maintenance WHERE nextDueDate <= :date")
    fun getMaintenanceDueByDate(date: LocalDate): Flow<List<MaintenanceEntity>>
}
