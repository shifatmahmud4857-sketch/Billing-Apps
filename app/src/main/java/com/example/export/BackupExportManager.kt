package com.example.export

import android.content.Context
import android.net.Uri
import com.example.data.AppSettings
import com.example.data.AuditLogEntity
import com.example.data.BackupPayload
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import com.example.data.DateUtils
import com.example.data.ReminderEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ParsedBackup(
    val payload: BackupPayload,
    val settings: BackupSettings?
)

data class BackupSettings(
    val language: String,
    val remindersEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val autoLockMinutes: Int,
    val lockOnBackground: Boolean,
    val darkMode: Boolean
)

object BackupExportManager {

    fun buildBackupJson(payload: BackupPayload, settings: AppSettings): String {
        val root = JSONObject()
        root.put("app", "Bill Collect")
        root.put("version", 1)
        root.put("exportedAt", "${DateUtils.todayIso()} ${DateUtils.nowTimeFormatted()}")

        val settingsObj = JSONObject().apply {
            put("language", settings.language)
            put("remindersEnabled", settings.remindersEnabled)
            put("reminderHour", settings.reminderHour)
            put("reminderMinute", settings.reminderMinute)
            put("autoLockMinutes", settings.autoLockMinutes)
            put("lockOnBackground", settings.lockOnBackground)
            put("darkMode", settings.darkMode)
        }
        root.put("settings", settingsObj)

        val customersArr = JSONArray()
        payload.customers.forEach { c ->
            customersArr.put(JSONObject().apply {
                put("customerId", c.customerId)
                put("name", c.name)
                put("address", c.address)
                put("lastBillAmount", c.lastBillAmount)
                put("lastCollectionDate", c.lastCollectionDate)
                put("nextCollectionDate", c.nextCollectionDate)
                put("nextReminderDate", c.nextReminderDate)
                put("updatedAt", c.updatedAt)
            })
        }
        root.put("customers", customersArr)

        val billsArr = JSONArray()
        payload.bills.forEach { b ->
            billsArr.put(JSONObject().apply {
                put("id", b.id)
                put("customerId", b.customerId)
                put("customerName", b.customerName)
                put("customerAddress", b.customerAddress)
                put("previousBillAmount", b.previousBillAmount)
                put("currentBillAmount", b.currentBillAmount)
                put("previousPaymentPaid", b.previousPaymentPaid)
                put("collectionDate", b.collectionDate)
                put("collectionTime", b.collectionTime)
                put("year", b.year)
                put("month", b.month)
                put("isDuplicate", b.isDuplicate)
                put("officeHandover", b.officeHandover)
                if (b.officeHandoverTimestamp != null) put("officeHandoverTimestamp", b.officeHandoverTimestamp)
                put("createdAt", b.createdAt)
                put("updatedAt", b.updatedAt)
            })
        }
        root.put("bills", billsArr)

        val logsArr = JSONArray()
        payload.auditLogs.forEach { l ->
            logsArr.put(JSONObject().apply {
                put("id", l.id)
                put("actionType", l.actionType)
                put("billId", l.billId)
                put("customerId", l.customerId)
                put("customerName", l.customerName)
                put("previousDataSummary", l.previousDataSummary)
                put("newDataSummary", l.newDataSummary)
                put("timestamp", l.timestamp)
                put("dateFormatted", l.dateFormatted)
                put("timeFormatted", l.timeFormatted)
            })
        }
        root.put("auditLogs", logsArr)

        val remArr = JSONArray()
        payload.reminders.forEach { r ->
            remArr.put(JSONObject().apply {
                put("customerId", r.customerId)
                put("customerName", r.customerName)
                put("customerAddress", r.customerAddress)
                put("amount", r.amount)
                put("lastCollectionDate", r.lastCollectionDate)
                put("nextCollectionDate", r.nextCollectionDate)
                put("reminderDate", r.reminderDate)
                put("reminderHour", r.reminderHour)
                put("reminderMinute", r.reminderMinute)
                put("scheduledAtMillis", r.scheduledAtMillis)
                put("isEnabled", r.isEnabled)
                put("updatedAt", r.updatedAt)
            })
        }
        root.put("reminders", remArr)

        return root.toString(2)
    }

    fun parseBackupJson(jsonString: String): ParsedBackup {
        val root = JSONObject(jsonString)

        val customers = mutableListOf<CustomerEntity>()
        root.optJSONArray("customers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                customers.add(
                    CustomerEntity(
                        customerId = o.getString("customerId"),
                        name = o.optString("name", ""),
                        address = o.optString("address", ""),
                        lastBillAmount = o.optInt("lastBillAmount", 0),
                        lastCollectionDate = o.optString("lastCollectionDate", DateUtils.todayIso()),
                        nextCollectionDate = o.optString("nextCollectionDate", DateUtils.todayIso()),
                        nextReminderDate = o.optString("nextReminderDate", DateUtils.todayIso()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val bills = mutableListOf<BillEntity>()
        root.optJSONArray("bills")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                bills.add(
                    BillEntity(
                        id = o.optLong("id", 0L),
                        customerId = o.getString("customerId"),
                        customerName = o.optString("customerName", ""),
                        customerAddress = o.optString("customerAddress", ""),
                        previousBillAmount = o.optInt("previousBillAmount", 0),
                        currentBillAmount = o.optInt("currentBillAmount", 0),
                        previousPaymentPaid = o.optBoolean("previousPaymentPaid", true),
                        collectionDate = o.optString("collectionDate", DateUtils.todayIso()),
                        collectionTime = o.optString("collectionTime", "09:00 AM"),
                        year = o.optInt("year", DateUtils.currentYearMonth().first),
                        month = o.optInt("month", DateUtils.currentYearMonth().second),
                        isDuplicate = o.optBoolean("isDuplicate", false),
                        officeHandover = o.optBoolean("officeHandover", false),
                        officeHandoverTimestamp = if (o.has("officeHandoverTimestamp")) o.optLong("officeHandoverTimestamp") else null,
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val logs = mutableListOf<AuditLogEntity>()
        root.optJSONArray("auditLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                logs.add(
                    AuditLogEntity(
                        id = o.optLong("id", 0L),
                        actionType = o.optString("actionType", "EDIT"),
                        billId = o.optLong("billId", 0L),
                        customerId = o.optString("customerId", ""),
                        customerName = o.optString("customerName", ""),
                        previousDataSummary = o.optString("previousDataSummary", ""),
                        newDataSummary = o.optString("newDataSummary", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        dateFormatted = o.optString("dateFormatted", DateUtils.todayIso()),
                        timeFormatted = o.optString("timeFormatted", "09:00 AM")
                    )
                )
            }
        }

        val reminders = mutableListOf<ReminderEntity>()
        root.optJSONArray("reminders")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                reminders.add(
                    ReminderEntity(
                        customerId = o.getString("customerId"),
                        customerName = o.optString("customerName", ""),
                        customerAddress = o.optString("customerAddress", ""),
                        amount = o.optInt("amount", 0),
                        lastCollectionDate = o.optString("lastCollectionDate", DateUtils.todayIso()),
                        nextCollectionDate = o.optString("nextCollectionDate", DateUtils.todayIso()),
                        reminderDate = o.optString("reminderDate", DateUtils.todayIso()),
                        reminderHour = o.optInt("reminderHour", 9),
                        reminderMinute = o.optInt("reminderMinute", 0),
                        scheduledAtMillis = o.optLong("scheduledAtMillis", 0L),
                        isEnabled = o.optBoolean("isEnabled", true),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }

        val parsedSettings = root.optJSONObject("settings")?.let { s ->
            BackupSettings(
                language = s.optString("language", "bn"),
                remindersEnabled = s.optBoolean("remindersEnabled", true),
                reminderHour = s.optInt("reminderHour", 9),
                reminderMinute = s.optInt("reminderMinute", 0),
                autoLockMinutes = s.optInt("autoLockMinutes", 15),
                lockOnBackground = s.optBoolean("lockOnBackground", false),
                darkMode = s.optBoolean("darkMode", false)
            )
        }

        return ParsedBackup(
            payload = BackupPayload(customers, bills, logs, reminders),
            settings = parsedSettings
        )
    }

    /**
     * Builds UTF-8 with BOM CSV so Microsoft Excel opens Bengali customer names & addresses cleanly.
     */
    fun buildBillsCsv(bills: List<BillEntity>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("Bill ID,Customer ID,Customer Name,Address,Previous Bill (Tk),Current Bill (Tk),Previous Payment Status,Collection Date,Collection Time,Year,Month,Duplicate,Office Handover")
        for (b in bills) {
            sb.append(b.id).append(',')
            sb.append(csvEscape(b.customerId)).append(',')
            sb.append(csvEscape(b.customerName)).append(',')
            sb.append(csvEscape(b.customerAddress)).append(',')
            sb.append(b.previousBillAmount).append(',')
            sb.append(b.currentBillAmount).append(',')
            sb.append(csvEscape(if (b.previousPaymentPaid) "Yes (হ্যাঁ)" else "No (না)")).append(',')
            sb.append(csvEscape(b.collectionDate)).append(',')
            sb.append(csvEscape(b.collectionTime)).append(',')
            sb.append(b.year).append(',')
            sb.append(b.month).append(',')
            sb.append(if (b.isDuplicate) "Duplicate" else "Normal").append(',')
            sb.appendLine(if (b.officeHandover) "Handed Over" else "Pending")
        }
        return sb.toString()
    }

    fun writeTextToUri(context: Context, uri: Uri, content: String) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
        }
    }

    fun readTextFromUri(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        } ?: ""
    }

    fun saveTempExportFile(context: Context, fileName: String, content: String): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        return file
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
