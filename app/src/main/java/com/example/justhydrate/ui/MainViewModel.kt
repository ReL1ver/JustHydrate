package com.example.justhydrate.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.justhydrate.data.AppDatabase
import com.example.justhydrate.data.entity.UserProfile
import com.example.justhydrate.data.entity.WaterRecord
import com.example.justhydrate.data.repository.WaterRepository
import com.example.justhydrate.notification.NotificationScheduler
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = WaterRepository(database.waterRecordDao())

    val userProfile: LiveData<UserProfile?> = liveData {
        emitSource(database.userProfileDao().getUserProfile().asLiveData())
    }

    val todayRecords: LiveData<List<WaterRecord>> = liveData {
        emitSource(repository.getTodayRecords().asLiveData())
    }

    private val _todayTotalWater = MutableLiveData(0)
    val todayTotalWater: LiveData<Int> = _todayTotalWater

    init {
        viewModelScope.launch {
            val profile = database.userProfileDao().getUserProfileSync()
            if (profile != null) {
                NotificationScheduler.schedule(getApplication())
            } else {
                database.userProfileDao().insertOrUpdateProfile(UserProfile())
                NotificationScheduler.schedule(getApplication())
            }
            refreshTotal()
        }
    }

    fun addWaterRecord(amountMl: Int) {
        viewModelScope.launch {
            repository.addWaterRecord(amountMl)
            refreshTotal()
        }
    }

    fun toggleWaterRecord(record: WaterRecord) {
        viewModelScope.launch {
            repository.toggleWaterRecord(record)
            refreshTotal()
        }
    }

    fun deleteRecord(record: WaterRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            refreshTotal()
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            database.userProfileDao().insertOrUpdateProfile(profile)
            NotificationScheduler.cancel(getApplication())
            NotificationScheduler.schedule(getApplication())
            refreshTotal()
        }
    }

    fun refreshTotal() {
        viewModelScope.launch {
            _todayTotalWater.value = repository.getTodayTotalWater()
        }
    }
}