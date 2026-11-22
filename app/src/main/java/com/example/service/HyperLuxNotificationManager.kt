package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.model.SecurityAlertEvent
import com.example.model.ThreatSeverity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object HyperLuxNotificationManager {

    const val ALERT_CHANNEL_ID = "hyperlux_security_alerts_channel"
    private var alertIdCounter = 2000

    private val _alertsHistory = MutableStateFlow<List<SecurityAlertEvent>>(
        listOf(
            SecurityAlertEvent(
                id = "init_alert_1",
                title = "Monitoreo de Señal Celular Activo",
                message = "El escudo analiza constantemente torres GSM para neutralizar IMSI Catchers y ataques SS7.",
                severity = ThreatSeverity.LOW,
                vector = "Defensa de Señal RF",
                isInterference = true
            )
        )
    )
    val alertsHistory: StateFlow<List<SecurityAlertEvent>> = _alertsHistory.asStateFlow()

    fun initChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Hyper-LuX: Alertas de Hackeo & Señal",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones urgentes por interferencia de señal, SIM swap o intrusiones de red"
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFFD4AF37.toInt()
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun dispatchSecurityAlert(context: Context, alert: SecurityAlertEvent) {
        initChannel(context)

        _alertsHistory.update { listOf(alert) + it }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_ALERTS_TAB", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            alert.id.hashCode(),
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Remediation Action Intent
        val neutralizeIntent = Intent(context, AlertActionReceiver::class.java).apply {
            action = AlertActionReceiver.ACTION_NEUTRALIZE_ALERT
            putExtra("ALERT_ID", alert.id)
            putExtra("ALERT_TITLE", alert.title)
        }
        val neutralizePendingIntent = PendingIntent.getBroadcast(
            context,
            alert.id.hashCode() + 1,
            neutralizeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(alert.title)
            .setContentText(alert.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${alert.message}\n\nVector: ${alert.vector}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_shield_check, "Inspeccionar", pendingIntent)
            .addAction(R.drawable.ic_bug_hunt, "Neutralizar", neutralizePendingIntent)
            .setColor(0xFFD4AF37.toInt())
            .build()

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(alertIdCounter++, notification)
        } catch (e: SecurityException) {
            // Notification permission might be pending
        }
    }

    fun clearAlerts() {
        _alertsHistory.value = emptyList()
    }
}
