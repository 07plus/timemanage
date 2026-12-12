package com.example.timemanage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return


        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "待办提醒"


        val notificationHelper = NotificationHelper(context)
        notificationHelper.createNotificationChannel()
        notificationHelper.showNotification("待办即将截止！", "任务：$taskTitle 马上就要到期了，快去完成吧！")
    }
}