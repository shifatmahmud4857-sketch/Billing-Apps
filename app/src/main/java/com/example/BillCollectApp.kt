package com.example

import android.app.Application
import com.example.data.BillCollectDatabase
import com.example.data.BillCollectRepository
import com.example.data.PreferencesManager
import com.example.notifications.ReminderScheduler

class BillCollectApp : Application() {
    lateinit var database: BillCollectDatabase
        private set
    lateinit var repository: BillCollectRepository
        private set
    lateinit var preferencesManager: PreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = BillCollectDatabase.getInstance(this)
        repository = BillCollectRepository(database)
        preferencesManager = PreferencesManager(this)
        ReminderScheduler.createNotificationChannel(this)
    }
}
