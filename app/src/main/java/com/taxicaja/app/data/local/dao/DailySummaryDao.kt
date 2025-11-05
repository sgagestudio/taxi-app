package com.taxicaja.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.taxicaja.app.data.local.entity.DailySummaryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailySummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(summary: DailySummaryEntity)

    @Query("SELECT * FROM daily_summaries WHERE date = :date")
    fun getSummaryByDate(date: LocalDate): Flow<DailySummaryEntity?>

    @Query("SELECT * FROM daily_summaries WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun getSummariesBetween(start: LocalDate, end: LocalDate): Flow<List<DailySummaryEntity>>

    @Query("SELECT * FROM daily_summaries ORDER BY date DESC LIMIT 14")
    fun getRecentSummaries(): Flow<List<DailySummaryEntity>>
}
