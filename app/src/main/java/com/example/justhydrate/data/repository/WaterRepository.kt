package com.example.justhydrate.data.repository

import com.example.justhydrate.data.dao.WaterRecordDao
import com.example.justhydrate.data.entity.WaterRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class WaterRepository(private val waterRecordDao: WaterRecordDao) {

    fun getTodayRecords(): Flow<List<WaterRecord>> {
        val today = getTodayDate()
        return waterRecordDao.getRecordsForDate(today)
    }

    suspend fun addWaterRecord(amountMl: Int): Long {
        val record = WaterRecord(
            date = getTodayDate(),
            timestamp = System.currentTimeMillis(),
            amountMl = amountMl,
            isCompleted = true
        )
        return waterRecordDao.insertRecord(record)
    }

    suspend fun toggleWaterRecord(record: WaterRecord) {
        val updatedRecord = record.copy(isCompleted = !record.isCompleted)
        waterRecordDao.updateRecord(updatedRecord)
    }

    suspend fun getTodayTotalWater(): Int {
        val today = getTodayDate()
        return waterRecordDao.getTotalWaterForDate(today)
    }

    suspend fun deleteRecord(record: WaterRecord) {
        waterRecordDao.deleteRecord(record)
    }

    private fun getTodayDate(): String {
        return try {
            val currentDate = LocalDate.now()
            currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            val calendar = java.util.Calendar.getInstance()
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = String.format("%02d", calendar.get(java.util.Calendar.MONTH) + 1)
            val day = String.format("%02d", calendar.get(java.util.Calendar.DAY_OF_MONTH))
            "$year-$month-$day"
        }
    }
}