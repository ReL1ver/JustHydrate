package com.example.justhydrate.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_records")
data class WaterRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val timestamp: Long = System.currentTimeMillis(),
    val amountMl: Int = 250,
    val isCompleted: Boolean = false
)