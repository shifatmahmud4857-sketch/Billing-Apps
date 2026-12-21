package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BillCollectApp
import com.example.data.AppSettings
import com.example.data.AuditLogEntity
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import com.example.data.DateUtils
import com.example.data.ReminderEntity
import com.example.export.BackupExportManager
import com.example.export.PdfReportGenerator
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class DashboardSummary(
    val todayTotal: Int = 0,
    val todayCount: Int = 0,
    val monthTotal: Int = 0,
    val monthCount: Int = 0,
    val handedOverTotal: Int = 0,
    val handedOverCount: Int = 0,
    val pendingTotal: Int = 0,
    val pendingCount: Int = 0,
    val totalCustomers: Int = 0,
    val upcomingReminders: List<ReminderEntity> = emptyList(),
    val recentBills: List<BillEntity> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as BillCollectApp
    private val repository = app.repository
    private val prefs = app.preferencesManager

    val settings: StateFlow<AppSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    val allBills: StateFlow<List<BillEntity>> = repository.allBills.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allCustomers: StateFlow<List<CustomerEntity>> = repository.allCustomers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allReminders: StateFlow<List<ReminderEntity>> = repository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        allBills,
        allCustomers,
        allReminders
    ) { bills, customers, reminders ->
        val today = DateUtils.todayIso()
        val (curYear, curMonth) = DateUtils.currentYearMonth()

        val todayBills = bills.filter { it.collectionDate == today }
        val monthBills = bills.filter { it.year == curYear && it.month == curMonth }
        val handedOverBills = bills.filter { it.officeHandover }
        val pendingBills = bills.filter { !it.officeHandover }

        val upcoming = reminders
            .filter { it.isEnabled && it.reminderDate >= today }
            .sortedBy { it.reminderDate }
            .take(5)

        DashboardSummary(
            todayTotal = todayBills.sumOf { it.currentBillAmount },
            todayCount = todayBills.size,
            monthTotal = monthBills.sumOf { it.currentBillAmount },
            monthCount = monthBills.size,
            handedOverTotal = handedOverBills.sumOf { it.currentBillAmount },
            handedOverCount = handedOverBills.size,
            pendingTotal = pendingBills.sumOf { it.currentBillAmount },
            pendingCount = pendingBills.size,
            totalCustomers = customers.size,
            upcomingReminders = upcoming,
            recentBills = bills.take(6)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardSummary()
    )

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _isLockCheckDone = MutableStateFlow(false)
    val isLockCheckDone: StateFlow<Boolean> = _isLockCheckDone.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            val initialSettings = prefs.settingsFlow.first()
            _isLocked.value = initialSettings.appLockEnabled && initialSettings.hasPinSet
            _isLockCheckDone.value = true
        }
    }

    fun emitMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    // --- App Lock Lifecycle ---
    fun onAppBackgrounded() {
        viewModelScope.launch {
            val s = prefs.getSettingsSnapshot()
            if (s.appLockEnabled && s.hasPinSet) {
                if (s.lockOnBackground) {
                    _isLocked.value = true
                }
                prefs.setLastBackgroundTimestamp(System.currentTimeMillis())
            }
        }
    }

    fun onAppForegrounded() {
        viewModelScope.launch {
            val s = prefs.getSettingsSnapshot()
            if (s.appLockEnabled && s.hasPinSet && !_isLocked.value) {
                val lastBg = s.lastBackgroundTimestamp
                if (lastBg > 0L) {
                    val elapsedMs = System.currentTimeMillis() - lastBg
                    val timeoutMs = s.autoLockMinutes * 60_000L
                    if (s.lockOnBackground || elapsedMs >= timeoutMs) {
                        _isLocked.value = true
                    }
                }
            }
        }
    }

    suspend fun verifyPinAndUnlock(pin: String): Boolean {
        val ok = prefs.verifyPin(pin)
        if (ok) {
            _isLocked.value = false
            prefs.setLastBackgroundTimestamp(0L)
        }
        return ok
    }

    fun unlockViaBiometric() {
        _isLocked.value = false
        viewModelScope.launch { prefs.setLastBackgroundTimestamp(0L) }
    }

    fun lockNow() {
        if (settings.value.appLockEnabled && settings.value.hasPinSet) {
            _isLocked.value = true
        }
    }

    // --- Customers & Duplicate Check ---
    suspend fun lookupCustomer(customerId: String): CustomerEntity? =
        repository.getCustomerById(customerId)

    suspend fun hasBillInSameMonth(customerId: String, dateIso: String): Boolean =
        repository.hasBillInSameMonth(customerId, dateIso)

    // --- Bill CRUD ---
    fun saveNewBill(
        customerId: String,
        customerName: String,
        customerAddress: String,
        previousBillAmount: Int,
        currentBillAmount: Int,
        previousPaymentPaid: Boolean,
        collectionDate: String,
        collectionTime: String,
        isDuplicate: Boolean,
        onComplete: (ReminderEntity) -> Unit
    ) {
        viewModelScope.launch {
            val s = prefs.getSettingsSnapshot()
            val reminder = repository.saveNewBill(
                customerId = customerId,
                customerName = customerName,
                customerAddress = customerAddress,
                previousBillAmount = previousBillAmount,
                currentBillAmount = currentBillAmount,
                previousPaymentPaid = previousPaymentPaid,
                collectionDate = collectionDate,
                collectionTime = collectionTime,
                isDuplicate = isDuplicate,
                reminderHour = s.reminderHour,
                reminderMinute = s.reminderMinute,
                remindersEnabled = s.remindersEnabled
            )
            if (s.remindersEnabled) {
                ReminderScheduler.scheduleReminder(app, reminder)
            }
            val msg = if (s.isBn) {
                "বিল সংরক্ষণ হয়েছে! রিমাইন্ডার: ${DateUtils.formatDisplayDate(reminder.reminderDate, true)}"
            } else {
                "Bill saved! Reminder set for ${DateUtils.formatDisplayDate(reminder.reminderDate, false)}"
            }
            emitMessage(msg)
            onComplete(reminder)
        }
    }

    fun updateBill(
        original: BillEntity,
        newName: String,
        newAddress: String,
        newAmount: Int,
        newPreviousPaymentPaid: Boolean,
        newCollectionDate: String,
        newOfficeHandover: Boolean
    ) {
        viewModelScope.launch {
            val s = prefs.getSettingsSnapshot()
            val reminder = repository.updateBill(
                original = original,
                newName = newName,
                newAddress = newAddress,
                newAmount = newAmount,
                newPreviousPaymentPaid = newPreviousPaymentPaid,
                newCollectionDate = newCollectionDate,
                newOfficeHandover = newOfficeHandover,
                reminderHour = s.reminderHour,
                reminderMinute = s.reminderMinute,
                remindersEnabled = s.remindersEnabled
            )
            if (reminder != null && s.remindersEnabled) {
                ReminderScheduler.scheduleReminder(app, reminder)
            } else {
                ReminderScheduler.cancelReminder(app, original.customerId)
            }
            emitMessage(if (s.isBn) "বিল আপডেট ও Audit History-তে সংরক্ষিত হয়েছে" else "Bill updated and logged to Audit History")
        }
    }

    fun deleteBill(bill: BillEntity) {
        viewModelScope.launch {
            val s = prefs.getSettingsSnapshot()
            val remainingReminder = repository.deleteBill(
                bill = bill,
                reminderHour = s.reminderHour,
                reminderMinute = s.reminderMinute,
                remindersEnabled = s.remindersEnabled
            )
            if (remainingReminder != null && s.remindersEnabled) {
                ReminderScheduler.scheduleReminder(app, remainingReminder)
            } else {
                ReminderScheduler.cancelReminder(app, bill.customerId)
            }
            emitMessage(if (s.isBn) "বিল ডিলিট ও Audit History-তে সংরক্ষিত হয়েছে" else "Bill deleted and archived in Audit History")
        }
    }

    fun toggleOfficeHandover(billId: Long, handedOver: Boolean) {
        viewModelScope.launch {
            repository.toggleOfficeHandover(billId, handedOver)
        }
    }

    // --- Settings Actions ---
    fun setLanguage(lang: String) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkMode(enabled) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAppLockEnabled(enabled)
            val isBn = prefs.getSettingsSnapshot().isBn
            emitMessage(if (enabled) (if (isBn) "অ্যাপ লক চালু হয়েছে" else "App Lock enabled") else (if (isBn) "অ্যাপ লক বন্ধ হয়েছে" else "App Lock disabled"))
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            prefs.setPin(pin, enableLock = true)
            val isBn = prefs.getSettingsSnapshot().isBn
            emitMessage(if (isBn) "PIN সফলভাবে সংরক্ষণ হয়েছে" else "PIN saved successfully")
        }
    }

    fun setFingerprintEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setFingerprintEnabled(enabled) }
    }

    fun setAutoLockMinutes(minutes: Int) {
        viewModelScope.launch {
            prefs.setAutoLockMinutes(minutes)
            val isBn = prefs.getSettingsSnapshot().isBn
            emitMessage(if (isBn) "অটো লক সময়: $minutes মিনিট" else "Auto lock set to $minutes min")
        }
    }

    fun setLockOnBackground(enabled: Boolean) {
        viewModelScope.launch { prefs.setLockOnBackground(enabled) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setRemindersEnabled(enabled)
            val s = prefs.getSettingsSnapshot()
            val updated = repository.updateAllRemindersSchedule(enabled, s.reminderHour, s.reminderMinute)
            ReminderScheduler.rescheduleAll(app, updated, enabled)
            emitMessage(if (enabled) (if (s.isBn) "রিমাইন্ডার চালু হয়েছে" else "Reminders enabled") else (if (s.isBn) "রিমাইন্ডার বন্ধ হয়েছে" else "Reminders disabled"))
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setReminderTime(hour, minute)
            val s = prefs.getSettingsSnapshot()
            val updated = repository.updateAllRemindersSchedule(s.remindersEnabled, hour, minute)
            ReminderScheduler.rescheduleAll(app, updated, s.remindersEnabled)
            emitMessage(
                if (s.isBn) "রিমাইন্ডার সময়: ${DateUtils.formatTime12Hour(hour, minute)}"
                else "Reminder time set to ${DateUtils.formatTime12Hour(hour, minute)}"
            )
        }
    }

    fun sendTestNotification() {
        val sampleDate = DateUtils.computeNextCollectionAndReminder(DateUtils.todayIso()).nextCollectionDateIso
        val firstCustomer = allCustomers.value.firstOrNull()
        ReminderScheduler.showReminderNotification(
            context = app,
            customerId = firstCustomer?.customerId ?: "DI-001",
            customerName = firstCustomer?.name ?: "Sample Customer",
            customerAddress = firstCustomer?.address ?: "চিন্নি পুকুর",
            amount = firstCustomer?.lastBillAmount ?: 700,
            nextCollectionDateIso = firstCustomer?.nextCollectionDate ?: sampleDate
        )
        val isBn = settings.value.isBn
        emitMessage(if (isBn) "টেস্ট নোটিফিকেশন পাঠানো হয়েছে!" else "Test notification sent!")
    }

    // --- Backup, Restore & Export ---
    fun exportJsonBackupToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val payload = repository.exportBackupPayload()
                val s = prefs.getSettingsSnapshot()
                val json = withContext(Dispatchers.Default) {
                    BackupExportManager.buildBackupJson(payload, s)
                }
                withContext(Dispatchers.IO) {
                    BackupExportManager.writeTextToUri(app, uri, json)
                }
                emitMessage(if (s.isBn) "ব্যাকআপ সফলভাবে সংরক্ষণ হয়েছে!" else "Backup exported successfully!")
            } catch (e: Exception) {
                emitMessage("Backup failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun restoreJsonBackupFromUri(uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    BackupExportManager.readTextFromUri(app, uri)
                }
                val parsed = withContext(Dispatchers.Default) {
                    BackupExportManager.parseBackupJson(json)
                }
                repository.restoreBackupPayload(parsed.payload, replaceExisting)
                parsed.settings?.let { st ->
                    prefs.restoreFromBackup(
                        language = st.language,
                        remindersEnabled = st.remindersEnabled,
                        reminderHour = st.reminderHour,
                        reminderMinute = st.reminderMinute,
                        autoLockMinutes = st.autoLockMinutes,
                        lockOnBackground = st.lockOnBackground,
                        darkMode = st.darkMode
                    )
                }
                val s = prefs.getSettingsSnapshot()
                val allRem = repository.getAllRemindersSnapshot()
                ReminderScheduler.rescheduleAll(app, allRem, s.remindersEnabled)
                emitMessage(
                    if (s.isBn) "ব্যাকআপ রিস্টোর সম্পন্ন হয়েছে (${parsed.payload.bills.size}টি বিল)"
                    else "Backup restored (${parsed.payload.bills.size} bills)"
                )
            } catch (e: Exception) {
                emitMessage("Restore failed: ${e.localizedMessage ?: "Invalid backup file"}")
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val bills = repository.getAllBillsSnapshot()
                val csv = withContext(Dispatchers.Default) {
                    BackupExportManager.buildBillsCsv(bills)
                }
                withContext(Dispatchers.IO) {
                    BackupExportManager.writeTextToUri(app, uri, csv)
                }
                val isBn = prefs.getSettingsSnapshot().isBn
                emitMessage(if (isBn) "CSV/Excel ফাইল সংরক্ষণ হয়েছে!" else "CSV exported successfully!")
            } catch (e: Exception) {
                emitMessage("CSV export failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun shareCsv() {
        viewModelScope.launch {
            try {
                val bills = repository.getAllBillsSnapshot()
                val csv = withContext(Dispatchers.Default) {
                    BackupExportManager.buildBillsCsv(bills)
                }
                val file = withContext(Dispatchers.IO) {
                    BackupExportManager.saveTempExportFile(app, "BillCollect_${DateUtils.todayIso()}.csv", csv)
                }
                PdfReportGenerator.shareFile(app, file, "text/csv", "Share Bill Collect CSV")
            } catch (e: Exception) {
                emitMessage("Share CSV failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    suspend fun generatePdfFile(
        title: String,
        subtitle: String,
        bills: List<BillEntity>,
        fileName: String
    ): File = withContext(Dispatchers.IO) {
        PdfReportGenerator.generateReportPdf(app, title, subtitle, bills, fileName)
    }

    fun savePdfFileToUri(sourceFile: File, destUri: Uri) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    PdfReportGenerator.copyFileToUri(app, sourceFile, destUri)
                }
                val isBn = prefs.getSettingsSnapshot().isBn
                emitMessage(if (isBn) "PDF রিপোর্ট সেভ হয়েছে!" else "PDF Report saved!")
            } catch (e: Exception) {
                emitMessage("Save PDF failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun sharePdfFile(file: File) {
        try {
            PdfReportGenerator.shareFile(app, file, "application/pdf", "Share PDF Report")
        } catch (e: Exception) {
            emitMessage("Share PDF failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}
