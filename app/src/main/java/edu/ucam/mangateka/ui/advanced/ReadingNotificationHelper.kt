package edu.ucam.mangateka.ui.advanced

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object ReadingNotificationHelper {
    private const val CHANNEL_ID = "mangateka_reading_reminders"
    private const val NOTIFICATION_ID = 1001

    fun showTestReminder(context: Context): Boolean {
        createChannel(context)

        val notifications = NotificationManagerCompat.from(context)
        if (!notifications.areNotificationsEnabled()) return false

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Mangateka")
            .setContentText("Es un buen momento para retomar tu lectura.")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        return try {
            notifications.notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de lectura",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos de prueba y recordatorios de Mangateka"
        }

        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}
