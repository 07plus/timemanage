package com.example.timemanage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    // 闹钟到点时系统调用
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        // 取出创建闹钟时放进 Intent 的任务标题
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "待办提醒"

        // 创建渠道并发送提醒通知
        val notificationHelper = NotificationHelper(context)
        notificationHelper.createNotificationChannel()
        notificationHelper.showNotification("待办即将截止！", "任务：$taskTitle 马上就要到期了，快去完成吧！")
    }
}