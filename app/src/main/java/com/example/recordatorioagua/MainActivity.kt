package com.example.recordatorioagua

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var btnActivateReminder: Button
    private lateinit var btnCancelReminder: Button
    private lateinit var tvStatus: TextView

    companion object {
        private const val WORK_NAME = "water_reminder_work"
    }

    // Launcher para solicitar permisos de notificación (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Permiso de notificaciones concedido", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        btnActivateReminder = findViewById(R.id.btnActivateReminder)
        btnCancelReminder = findViewById(R.id.btnCancelReminder)
        tvStatus = findViewById(R.id.tvStatus)

        // Crear canal de notificaciones
        NotificationHelper.createNotificationChannel(this)

        // Solicitar permiso de notificaciones en Android 13+
        requestNotificationPermission()

        // Configurar listeners de botones
        setupButtonListeners()

        // Actualizar estado inicial
        updateStatus()
    }

    /**
     * Solicita permiso de notificaciones si es necesario (Android 13+)
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /**
     * Configura los listeners de los botones
     */
    private fun setupButtonListeners() {
        btnActivateReminder.setOnClickListener {
            scheduleWaterReminder()
        }

        btnCancelReminder.setOnClickListener {
            cancelWaterReminder()
        }
    }

    /**
     * Programa el recordatorio de agua usando WorkManager
     */
    private fun scheduleWaterReminder() {
        // Crear constraints (restricciones) para el trabajo
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED) // No requiere internet
            .setRequiresBatteryNotLow(false) // No espera batería alta
            .build()

        // Crear el trabajo periódico
        // Nota: El intervalo mínimo es 15 minutos para PeriodicWorkRequest
        val waterReminderWork = PeriodicWorkRequestBuilder<WaterReminderWorker>(
            15, // Intervalo: 15 minutos (mínimo permitido)
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.MINUTES) // Espera 1 minuto antes de la primera ejecución
            .build()

        // Programar el trabajo con WorkManager
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE, // Reemplaza si ya existe
            waterReminderWork
        )

        Toast.makeText(
            this,
            "Recordatorio activado. Primera notificación en 1 minuto.",
            Toast.LENGTH_LONG
        ).show()

        updateStatus()
    }

    /**
     * Cancela el recordatorio de agua
     */
    private fun cancelWaterReminder() {
        WorkManager.getInstance(applicationContext).cancelUniqueWork(WORK_NAME)

        Toast.makeText(
            this,
            "Recordatorio cancelado",
            Toast.LENGTH_SHORT
        ).show()

        updateStatus()
    }

    /**
     * Actualiza el TextView de estado según si hay trabajo programado
     */
    private fun updateStatus() {
        val workInfos = WorkManager.getInstance(applicationContext)
            .getWorkInfosForUniqueWork(WORK_NAME)
            .get()

        if (workInfos.isNotEmpty() && workInfos[0].state == WorkInfo.State.ENQUEUED) {
            tvStatus.text = "Estado: ✅ Activo"
            tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
        } else {
            tvStatus.text = "Estado: ❌ Inactivo"
            tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        }
    }
}