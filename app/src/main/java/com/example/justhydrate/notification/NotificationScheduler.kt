package com.example.justhydrate.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.justhydrate.data.AppDatabase
import kotlinx.coroutines.*
import java.util.*

object NotificationScheduler {

    private const val ALARM_REQUEST_CODE = 1001

    fun schedule(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(context)
            val profile = db.userProfileDao().getUserProfileSync()
            val intervalMinutes = profile?.reminderIntervalMinutes ?: 60
            scheduleAlarm(context, intervalMinutes)
        }
    }

    fun reschedule(context: Context) {
        schedule(context)
    }

    private fun scheduleAlarm(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, ALARM_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L)
        Log.d("NotificationScheduler", "Next alarm in $intervalMinutes minutes")

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, ALARM_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    // Проверка, нужно ли показывать уведомление сейчас
    fun shouldShowNotification(context: Context): Boolean {
        val db = AppDatabase.getDatabase(context)
        val profile = runBlocking { db.userProfileDao().getUserProfileSync() }

        if (profile == null) return true

        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val currentTimeInMinutes = currentHour * 60 + currentMinute

        val wakeUpParts = profile.wakeUpTime.split(":")
        val sleepParts = profile.sleepTime.split(":")

        if (wakeUpParts.size < 2 || sleepParts.size < 2) return true

        val wakeUpTimeInMinutes = wakeUpParts[0].toInt() * 60 + wakeUpParts[1].toInt()
        val sleepTimeInMinutes = sleepParts[0].toInt() * 60 + sleepParts[1].toInt()

        return currentTimeInMinutes >= wakeUpTimeInMinutes && currentTimeInMinutes < sleepTimeInMinutes
    }
}