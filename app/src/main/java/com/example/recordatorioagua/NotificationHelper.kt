package com.example.recordatorioagua

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationHelper {

    private const val CHANNEL_ID = "water_reminder_channel"
    private const val CHANNEL_NAME = "Recordatorio de Agua"
    private const val CHANNEL_DESCRIPTION = "Notificaciones para recordarte beber agua"
    const val NOTIFICATION_ID = 1

    /**
     * Crea el canal de notificaciones (necesario para Android 8.0+)
     */
    fun createNotificationChannel(context: Context) {
        // Los canales solo son necesarios en Android 8.0 (API 26) o superior
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                importance
            ).apply {
                description = CHANNEL_DESCRIPTION
            }

            // Registrar el canal en el sistema
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Muestra la notificación de recordatorio
     */
    fun showWaterReminderNotification(context: Context) {
        // Construir la notificación
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Icono de sistema
            .setContentTitle("💧 Recordatorio de Agua")
            .setContentText("¡Es hora de beber agua!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // Se cierra al hacer clic
            .build()

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID, notification)
        }
    }
}