package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

data class BackupPayload(
    val customers: List<CustomerEntity>,
    val bills: List<BillEntity>,
    val auditLogs: List<AuditLogEntity>,
    val reminders: List<ReminderEntity>
)

class BillCollectRepository(
    private val database: BillCollectDatabase
) {
    private val customerDao = database.customerDao()
    private val billDao = database.billDao()
    private val auditLogDao = database.auditLogDao()
    private val reminderDao = database.reminderDao()

    val allCustomers: Flow<List<CustomerEntity>> = customerDao.getAllCustomers()
    val allBills: Flow<List<BillEntity>> = billDao.getAllBills()
    val allAuditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getAllLogs()
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    suspend fun getCustomerById(customerId: String): CustomerEntity? =
        customerDao.getCustomerById(customerId)

    suspend fun hasBillInSameMonth(customerId: String, dateIso: String): Boolean {
        val parts = DateUtils.parseIso(dateIso)
        return billDao.countBillsForCustomerInMonth(customerId, parts.year, parts.month) > 0
    }

    /**
     * Atomically saves a new bill, upserts the customer profile, and replaces the customer's
     * active reminder with the newly calculated next-month-minus-1-day reminder.
     */
    suspend fun saveNewBill(
        customerId: String,
        customerName: String,
        customerAddress: String,
        previousBillAmount: Int,
        currentBillAmount: Int,
        previousPaymentPaid: Boolean,
        collectionDate: String,
        collectionTime: String,
        isDuplicate: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        remindersEnabled: Boolean
    ): ReminderEntity {
        val dateParts = DateUtils.parseIso(collectionDate)
        val now = System.currentTimeMillis()
        val bill = BillEntity(
            customerId = customerId,
            customerName = customerName.trim(),
            customerAddress = customerAddress.trim(),
            previousBillAmount = previousBillAmount,
            currentBillAmount = currentBillAmount,
            previousPaymentPaid = previousPaymentPaid,
            collectionDate = collectionDate,
            collectionTime = collectionTime,
            year = dateParts.year,
            month = dateParts.month,
            isDuplicate = isDuplicate,
            officeHandover = false,
            officeHandoverTimestamp = null,
            createdAt = now,
            updatedAt = now
        )

        return database.withTransaction {
            billDao.insertBill(bill)
            syncCustomerAndReminder(
                customerId = customerId,
                fallbackName = customerName.trim(),
                fallbackAddress = customerAddress.trim(),
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                remindersEnabled = remindersEnabled
            )!!
        }
    }

    /**
     * Updates an existing bill, writes an EDIT AuditLog entry, and updates the customer &
     * reminder schedule if needed.
     */
    suspend fun updateBill(
        original: BillEntity,
        newName: String,
        newAddress: String,
        newAmount: Int,
        newPreviousPaymentPaid: Boolean,
        newCollectionDate: String,
        newOfficeHandover: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        remindersEnabled: Boolean
    ): ReminderEntity? {
        val parts = DateUtils.parseIso(newCollectionDate)
        val now = System.currentTimeMillis()
        val updated = original.copy(
            customerName = newName.trim(),
            customerAddress = newAddress.trim(),
            currentBillAmount = newAmount,
            previousPaymentPaid = newPreviousPaymentPaid,
            collectionDate = newCollectionDate,
            year = parts.year,
            month = parts.month,
            officeHandover = newOfficeHandover,
            officeHandoverTimestamp = when {
                newOfficeHandover && !original.officeHandover -> now
                !newOfficeHandover -> null
                else -> original.officeHandoverTimestamp
            },
            updatedAt = now
        )

        val prevSummary = buildBillSummary(original)
        val newSummary = buildBillSummary(updated)

        val log = AuditLogEntity(
            actionType = "EDIT",
            billId = original.id,
            customerId = original.customerId,
            customerName = updated.customerName,
            previousDataSummary = prevSummary,
            newDataSummary = newSummary,
            timestamp = now,
            dateFormatted = DateUtils.formatMillisDate(now),
            timeFormatted = DateUtils.formatMillisTime(now)
        )

        return database.withTransaction {
            billDao.updateBill(updated)
            auditLogDao.insertLog(log)
            syncCustomerAndReminder(
                customerId = original.customerId,
                fallbackName = updated.customerName,
                fallbackAddress = updated.customerAddress,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                remindersEnabled = remindersEnabled
            )
        }
    }

    /**
     * Deletes a bill after recording a full snapshot in AuditLog, then recalculates
     * the customer's reminder (or removes the reminder if no bills remain).
     */
    suspend fun deleteBill(
        bill: BillEntity,
        reminderHour: Int,
        reminderMinute: Int,
        remindersEnabled: Boolean
    ): ReminderEntity? {
        val now = System.currentTimeMillis()
        val log = AuditLogEntity(
            actionType = "DELETE",
            billId = bill.id,
            customerId = bill.customerId,
            customerName = bill.customerName,
            previousDataSummary = buildBillSummary(bill),
            newDataSummary = "DELETED",
            timestamp = now,
            dateFormatted = DateUtils.formatMillisDate(now),
            timeFormatted = DateUtils.formatMillisTime(now)
        )

        return database.withTransaction {
            auditLogDao.insertLog(log)
            billDao.deleteBillById(bill.id)
            syncCustomerAndReminder(
                customerId = bill.customerId,
                fallbackName = bill.customerName,
                fallbackAddress = bill.customerAddress,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                remindersEnabled = remindersEnabled
            )
        }
    }

    suspend fun toggleOfficeHandover(billId: Long, handedOver: Boolean) {
        val now = System.currentTimeMillis()
        billDao.updateHandoverStatus(
            billId = billId,
            handedOver = handedOver,
            timestamp = if (handedOver) now else null,
            updatedAt = now
        )
    }

    suspend fun updateAllRemindersSchedule(
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): List<ReminderEntity> {
        val existing = reminderDao.getAllRemindersSnapshot()
        val updated = existing.map { r ->
            r.copy(
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                scheduledAtMillis = DateUtils.computeScheduledMillis(r.reminderDate, reminderHour, reminderMinute),
                isEnabled = remindersEnabled,
                updatedAt = System.currentTimeMillis()
            )
        }
        reminderDao.upsertAll(updated)
        return updated
    }

    suspend fun getAllRemindersSnapshot(): List<ReminderEntity> = reminderDao.getAllRemindersSnapshot()

    suspend fun getAllBillsSnapshot(): List<BillEntity> = billDao.getAllBillsSnapshot()

    suspend fun exportBackupPayload(): BackupPayload = BackupPayload(
        customers = customerDao.getAllCustomersSnapshot(),
        bills = billDao.getAllBillsSnapshot(),
        auditLogs = auditLogDao.getAllLogsSnapshot(),
        reminders = reminderDao.getAllRemindersSnapshot()
    )

    suspend fun restoreBackupPayload(payload: BackupPayload, replaceExisting: Boolean) {
        database.withTransaction {
            if (replaceExisting) {
                billDao.clearAll()
                customerDao.clearAll()
                auditLogDao.clearAll()
                reminderDao.clearAll()
            }
            if (payload.customers.isNotEmpty()) customerDao.upsertAll(payload.customers)
            if (payload.bills.isNotEmpty()) billDao.insertAll(payload.bills)
            if (payload.auditLogs.isNotEmpty()) auditLogDao.insertAll(payload.auditLogs)
            if (payload.reminders.isNotEmpty()) reminderDao.upsertAll(payload.reminders)
        }
    }

    private suspend fun syncCustomerAndReminder(
        customerId: String,
        fallbackName: String,
        fallbackAddress: String,
        reminderHour: Int,
        reminderMinute: Int,
        remindersEnabled: Boolean
    ): ReminderEntity? {
        val latest = billDao.getLatestBillForCustomer(customerId)
        val now = System.currentTimeMillis()
        if (latest == null) {
            reminderDao.deleteReminderForCustomer(customerId)
            customerDao.deleteCustomerById(customerId)
            return null
        }

        val dates = DateUtils.computeNextCollectionAndReminder(latest.collectionDate)
        val scheduledMillis = DateUtils.computeScheduledMillis(dates.reminderDateIso, reminderHour, reminderMinute)

        val customer = CustomerEntity(
            customerId = customerId,
            name = latest.customerName.ifBlank { fallbackName },
            address = latest.customerAddress.ifBlank { fallbackAddress },
            lastBillAmount = latest.currentBillAmount,
            lastCollectionDate = latest.collectionDate,
            nextCollectionDate = dates.nextCollectionDateIso,
            nextReminderDate = dates.reminderDateIso,
            updatedAt = now
        )
        customerDao.upsertCustomer(customer)

        val reminder = ReminderEntity(
            customerId = customerId,
            customerName = customer.name,
            customerAddress = customer.address,
            amount = customer.lastBillAmount,
            lastCollectionDate = customer.lastCollectionDate,
            nextCollectionDate = customer.nextCollectionDate,
            reminderDate = customer.nextReminderDate,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            scheduledAtMillis = scheduledMillis,
            isEnabled = remindersEnabled,
            updatedAt = now
        )
        reminderDao.upsertReminder(reminder)
        return reminder
    }

    private fun buildBillSummary(bill: BillEntity): String {
        val prevPay = if (bill.previousPaymentPaid) "Paid" else "Unpaid"
        val handover = if (bill.officeHandover) "Handed Over" else "Pending"
        return "Name: ${bill.customerName} | Addr: ${bill.customerAddress} | Amt: ${bill.currentBillAmount} Tk | Prev: $prevPay | Date: ${bill.collectionDate} | Handover: $handover"
    }
}
