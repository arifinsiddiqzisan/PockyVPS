package app.pockyvps.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restarts scripts that have auto-start on boot enabled.
 * The script registry lookup is added with the script manager; for the
 * prototype this receiver only records that the boot event arrived.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // TODO: start every script whose auto-start-on-boot setting is on.
    }
}
