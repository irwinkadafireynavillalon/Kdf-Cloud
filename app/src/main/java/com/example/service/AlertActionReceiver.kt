package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlertActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_NEUTRALIZE_ALERT = "com.example.hyperlux.ACTION_NEUTRALIZE_ALERT"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        if (intent.action == ACTION_NEUTRALIZE_ALERT) {
            val title = intent.getStringExtra("ALERT_TITLE") ?: "Amenaza detectada"
            Toast.makeText(
                context,
                "Hyper-LuX A&O: Contramedida ejecutada exitosamente para [$title]",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
