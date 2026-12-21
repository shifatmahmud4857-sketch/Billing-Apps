package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppConstants
import com.example.data.DateUtils
import com.example.data.ReminderEntity

object ReminderScheduler {

    const val EXTRA_CUSTOMER_ID = "extra_customer_id"
    const val EXTRA_CUSTOMER_NAME = "extra_customer_name"
    const val EXTRA_CUSTOMER_ADDRESS = "extra_customer_address"
    const val EXTRA_AMOUNT = "extra_amount"
    const val EXTRA_NEXT_DATE = "extra_next_date"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                AppConstants.REMINDER_CHANNEL_ID,
                AppConstants.REMINDER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Next-month WiFi/ISP bill collection reminders"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun scheduleReminder(context: Context, reminder: ReminderEntity) {
        cancelReminder(context, reminder.customerId)
        if (!reminder.isEnabled) return

        val triggerAtMillis = DateUtils.computeScheduledMillis(
            reminder.reminderDate,
            reminder.reminderHour,
            reminder.reminderMinute
        )
        // Only schedule future alarms (or slightly overdue today within 1 hour -> trigger in 10 sec)
        val now = System.currentTimeMillis()
        val finalTrigger = when {
            triggerAtMillis > now -> triggerAtMillis
            now - triggerAtMillis < 3_600_000L -> now + 10_000L
            else -> return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, reminder)

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                finalTrigger,
                pendingIntent
            )
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, finalTrigger, pendingIntent)
        }
    }

    fun cancelReminder(context: Context, customerId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val requestCode = customerId.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun rescheduleAll(context: Context, reminders: List<ReminderEntity>, globalEnabled: Boolean) {
        for (reminder in reminders) {
            if (globalEnabled && reminder.isEnabled) {
                scheduleReminder(context, reminder)
            } else {
                cancelReminder(context, reminder.customerId)
            }
        }
    }

    fun showReminderNotification(
        context: Context,
        customerId: String,
        customerName: String,
        customerAddress: String,
        amount: Int,
        nextCollectionDateIso: String
    ) {
        createNotificationChannel(context)
        if (!hasNotificationPermission(context)) return

        val nextDateFormatted = DateUtils.formatDisplayDateEn(nextCollectionDateIso)
        val contentText = "Customer: $customerName ($customerId) • $amount Tk"
        val bigText = buildString {
            appendLine("Customer: $customerName")
            appendLine("Customer ID: $customerId")
            if (customerAddress.isNotBlank()) {
                appendLine("Address: $customerAddress")
            }
            appendLine("Amount: $amount Tk")
            appendLine("Next Collection Date: $nextDateFormatted")
            append("আগামীকাল এই গ্রাহকের বিল আদায়ের নির্ধারিত তারিখ।")
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            customerId.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, AppConstants.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Bill Collect Reminder")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(customerId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify
        }
    }

    private fun buildPendingIntent(context: Context, reminder: ReminderEntity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_CUSTOMER_ID, reminder.customerId)
            putExtra(EXTRA_CUSTOMER_NAME, reminder.customerName)
            putExtra(EXTRA_CUSTOMER_ADDRESS, reminder.customerAddress)
            putExtra(EXTRA_AMOUNT, reminder.amount)
            putExtra(EXTRA_NEXT_DATE, reminder.nextCollectionDate)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.customerId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
