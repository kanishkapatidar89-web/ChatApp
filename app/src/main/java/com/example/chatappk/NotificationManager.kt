package com.example.chatappk

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class ChatNotificationManager(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "chat_messages"
        private const val CHANNEL_NAME = "Chat Messages"
        private const val CHANNEL_DESCRIPTION = "Notifications for new chat messages"
        private const val NOTIFICATION_ID_BASE = 1000
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showMessageNotification(
        senderName: String,
        message: String,
        chatId: String,
        receiverId: String
    ) {
        // Create intent to open the specific chat
        val intent = Intent(context, ChatActivity::class.java).apply {
            putExtra("receiverId", receiverId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            chatId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // You can create a custom icon
            .setContentTitle("New message from $senderName")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 300, 100, 300))
            .build()

        val notificationManager = NotificationManagerCompat.from(context)
        
        // Use chatId hash to ensure unique notification IDs for different chats
        val notificationId = NOTIFICATION_ID_BASE + chatId.hashCode().mod(1000)
        
        try {
            notificationManager.notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Handle case where notification permission is not granted
            // You might want to request permission here
        }
    }

    fun cancelNotification(chatId: String) {
        val notificationManager = NotificationManagerCompat.from(context)
        val notificationId = NOTIFICATION_ID_BASE + chatId.hashCode().mod(1000)
        notificationManager.cancel(notificationId)
    }

    fun cancelAllNotifications() {
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancelAll()
    }
}
