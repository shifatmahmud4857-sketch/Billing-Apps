package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.BillCollectDatabase
import com.example.data.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = BillCollectDatabase.getInstance(context)
                val prefs = PreferencesManager(context).getSettingsSnapshot()
                if (prefs.remindersEnabled) {
                    val reminders = db.reminderDao().getAllRemindersSnapshot()
                    ReminderScheduler.rescheduleAll(context, reminders, true)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
