package com.example.justhydrate.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val dailyGoalMl: Int = 2000,
    val reminderIntervalMinutes: Int = 60,
    val wakeUpTime: String = "08:00",
    val sleepTime: String = "22:00",
    val glassSizeMl: Int = 250
)