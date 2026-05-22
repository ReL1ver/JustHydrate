package com.example.justhydrate.data.dao

import androidx.room.*
import com.example.justhydrate.data.entity.WaterRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterRecordDao {
    @Query("SELECT * FROM water_records WHERE date = :date ORDER BY timestamp DESC")
    fun getRecordsForDate(date: String): Flow<List<WaterRecord>>

    @Query("SELECT * FROM water_records WHERE date = :date")
    suspend fun getRecordsForDateList(date: String): List<WaterRecord>

    @Insert
    suspend fun insertRecord(record: WaterRecord): Long

    @Update
    suspend fun updateRecord(record: WaterRecord)

    @Delete
    suspend fun deleteRecord(record: WaterRecord)

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_records WHERE date = :date AND isCompleted = 1")
    suspend fun getTotalWaterForDate(date: String): Int
}