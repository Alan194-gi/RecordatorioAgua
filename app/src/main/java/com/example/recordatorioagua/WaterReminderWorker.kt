package com.example.recordatorioagua

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import android.util.Log


class WaterReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        return try {
            // Log para debug
            Log.d("WaterReminderWorker", "Ejecutando trabajo de recordatorio")

            // Mostrar la notificación
            NotificationHelper.showWaterReminderNotification(applicationContext)

            // Trabajo completado exitosamente
            Result.success()
        } catch (e: Exception) {
            // Si hay algún error, registrarlo y fallar el trabajo
            Log.e("WaterReminderWorker", "Error al ejecutar trabajo", e)
            Result.failure()
        }
    }
}