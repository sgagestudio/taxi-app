package com.taxicaja.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.taxicaja.app.data.local.entity.RentalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rental: RentalEntity)

    @Delete
    suspend fun delete(rental: RentalEntity)

    @Query("SELECT * FROM rentals ORDER BY dueDate ASC")
    fun getRentals(): Flow<List<RentalEntity>>
}
