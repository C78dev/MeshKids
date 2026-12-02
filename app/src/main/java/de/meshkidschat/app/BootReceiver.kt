package de.meshkidschat.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Startet nach dem Neustart des Smartphones den Verbindungs-Service, damit die Verbindung
 * zum Funkgerät (BLE oder WLAN) ohne manuelles Öffnen der App wiederhergestellt wird.
 *
 * Der Service legt den MeshCoreBleManager an, dessen Reconnect-Watchdog die Verbindung
 * automatisch (wieder) aufbaut, sobald Bluetooth bzw. das Netzwerk bereit ist.
 * Wurde zuvor bewusst "Trennen" gewählt oder ist kein Ziel gespeichert, passiert nichts.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != ACTION_QUICKBOOT_POWERON) return

        try {
            val manager = MeshCoreForegroundService.getOrCreateSharedManager(context)
            if (manager.isManualDisconnect()) {
                Log.i(TAG, "Boot: Verbindung wurde manuell getrennt, kein Autostart")
                return
            }
            if (!manager.hasSavedConnectionTarget()) {
                Log.i(TAG, "Boot: kein gespeichertes Funkgerät / kein WLAN-Ziel, kein Autostart")
                return
            }
            Log.i(TAG, "Boot: starte Verbindungs-Service")
            MeshCoreForegroundService.startService(context, fromBoot = true)
        } catch (e: Exception) {
            Log.w(TAG, "Autostart nach Neustart fehlgeschlagen", e)
        }
    }

    private companion object {
        const val TAG = "MeshKidsBootReceiver"
        const val ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    }
}
