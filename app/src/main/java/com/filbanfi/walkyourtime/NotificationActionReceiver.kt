package com.filbanfi.walkyourtime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receiver per le azioni delle notifiche permanenti.
 *
 * Gestisce l'azione "Ferma" dalla notifica del contapassi:
 * ferma StepCounterService e rimuove la notifica.
 */
class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_STOP_SERVICE = "com.filbanfi.walkyourtime.ACTION_STOP_SERVICE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_STOP_SERVICE -> {
                context.stopService(Intent(context, StepCounterService::class.java))
            }
        }
    }
}
