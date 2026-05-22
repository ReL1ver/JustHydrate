package com.example.justhydrate.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarm triggered!")

        // Показываем уведомление только если пользователь не спит
        if (NotificationScheduler.shouldShowNotification(context)) {
            NotificationHelper(context).showWaterReminder()
            Log.d("AlarmReceiver", "Notification shown - user is awake")
        } else {
            Log.d("AlarmReceiver", "User is sleeping - skipping notification")
        }

        // Всегда перезапускаем будильник
        NotificationScheduler.reschedule(context)
    }
}