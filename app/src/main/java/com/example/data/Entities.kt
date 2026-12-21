package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val customerId: String,
    val name: String,
    val address: String,
    val lastBillAmount: Int,
    val lastCollectionDate: String, // yyyy-MM-dd
    val nextCollectionDate: String, // yyyy-MM-dd
    val nextReminderDate: String,   // yyyy-MM-dd
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bills",
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["collectionDate"]),
        Index(value = ["year", "month"])
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: String,
    val customerName: String,
    val customerAddress: String,
    val previousBillAmount: Int,
    val currentBillAmount: Int,
    val previousPaymentPaid: Boolean, // true = হ্যাঁ (Yes), false = না (No)
    val collectionDate: String,       // yyyy-MM-dd
    val collectionTime: String,       // hh:mm a
    val year: Int,
    val month: Int,                   // 1..12
    val isDuplicate: Boolean = false,
    val officeHandover: Boolean = false,
    val officeHandoverTimestamp: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionType: String, // "EDIT" or "DELETE"
    val billId: Long,
    val customerId: String,
    val customerName: String,
    val previousDataSummary: String,
    val newDataSummary: String,
    val timestamp: Long = System.currentTimeMillis(),
    val dateFormatted: String,
    val timeFormatted: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val customerId: String, // Guarantees one active reminder per customer (no duplicates)
    val customerName: String,
    val customerAddress: String,
    val amount: Int,
    val lastCollectionDate: String, // yyyy-MM-dd
    val nextCollectionDate: String, // yyyy-MM-dd
    val reminderDate: String,       // yyyy-MM-dd (1 day before nextCollectionDate)
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val scheduledAtMillis: Long = 0L,
    val isEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)
