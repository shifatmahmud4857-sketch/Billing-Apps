package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val customerId = intent.getStringExtra(ReminderScheduler.EXTRA_CUSTOMER_ID) ?: return
        val customerName = intent.getStringExtra(ReminderScheduler.EXTRA_CUSTOMER_NAME) ?: ""
        val customerAddress = intent.getStringExtra(ReminderScheduler.EXTRA_CUSTOMER_ADDRESS) ?: ""
        val amount = intent.getIntExtra(ReminderScheduler.EXTRA_AMOUNT, 0)
        val nextDate = intent.getStringExtra(ReminderScheduler.EXTRA_NEXT_DATE) ?: ""

        ReminderScheduler.showReminderNotification(
            context = context,
            customerId = customerId,
            customerName = customerName,
            customerAddress = customerAddress,
            amount = amount,
            nextCollectionDateIso = nextDate
        )
    }
}
