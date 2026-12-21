package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.AppSettings
import com.example.data.DateUtils
import com.example.notifications.ReminderScheduler
import com.example.security.BiometricHelper
import com.example.ui.components.DeveloperFooter
import com.example.ui.strings.AppStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    strings: AppStrings,
    onSetLanguage: (String) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetAppLockEnabled: (Boolean) -> Unit,
    onSetPin: (String) -> Unit,
    onSetFingerprintEnabled: (Boolean) -> Unit,
    onSetAutoLockMinutes: (Int) -> Unit,
    onSetLockOnBackground: (Boolean) -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onSetReminderTime: (Int, Int) -> Unit,
    onTestNotification: () -> Unit,
    onExportJsonBackup: (android.net.Uri) -> Unit,
    onRestoreJsonBackup: (android.net.Uri, Boolean) -> Unit,
    onExportCsv: (android.net.Uri) -> Unit,
    onShareCsv: () -> Unit,
    onOpenAuditHistory: () -> Unit
) {
    val context = LocalContext.current
    val biometricAvailable = remember { BiometricHelper.isBiometricAvailable(context) }
    var hasNotifPerm by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }

    var showPinDialog by remember { mutableStateOf(false) }
    var showCustomLockDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportJsonBackup) }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pendingRestoreUri = uri }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let(onExportCsv) }

    if (showPinDialog) {
        SetPinDialog(
            strings = strings,
            onDismiss = { showPinDialog = false },
            onSavePin = { pin ->
                onSetPin(pin)
                showPinDialog = false
            }
        )
    }

    if (showCustomLockDialog) {
        var customMin by remember { mutableStateOf(settings.autoLockMinutes.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomLockDialog = false },
            title = { Text(strings.customMinutesLabel) },
            text = {
                OutlinedTextField(
                    value = customMin,
                    onValueChange = { customMin = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.t("মিনিট লিখুন (১-৭২০)", "Enter minutes (1-720)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val m = customMin.toIntOrNull()?.coerceIn(1, 720) ?: 15
                    onSetAutoLockMinutes(m)
                    showCustomLockDialog = false
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCustomLockDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text(strings.restoreBackup) },
            text = {
                Text(
                    strings.t(
                        "আগের ডেটা রেখে মার্জ (Merge) করবেন, নাকি সম্পূর্ণ রিপ্লেস (Replace) করবেন?",
                        "Would you like to merge with existing data or replace everything with this backup?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRestoreJsonBackup(uri, true)
                    pendingRestoreUri = null
                }) { Text(strings.t("রিপ্লেস", "Replace")) }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        onRestoreJsonBackup(uri, false)
                        pendingRestoreUri = null
                    }) { Text(strings.t("মার্জ", "Merge")) }
                    TextButton(onClick = { pendingRestoreUri = null }) { Text(strings.cancel) }
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language & Theme Section
            SettingsCard(title = strings.languageSetting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = settings.language == "bn",
                        onClick = { onSetLanguage("bn") },
                        label = { Text("বাংলা (Bengali)") },
                        leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_bn_chip")
                    )
                    FilterChip(
                        selected = settings.language == "en",
                        onClick = { onSetLanguage("en") },
                        label = { Text("English") },
                        leadingIcon = { Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lang_en_chip")
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchSettingRow(
                    title = strings.darkModeSetting,
                    icon = Icons.Outlined.DarkMode,
                    checked = settings.darkMode,
                    onCheckedChange = onSetDarkMode
                )
            }

            // Security & App Lock Section
            SettingsCard(title = strings.securitySection) {
                SwitchSettingRow(
                    title = strings.enableAppLock,
                    subtitle = if (settings.hasPinSet) strings.t("PIN সেট করা আছে", "PIN is configured")
                    else strings.t("চালু করতে প্রথমে PIN সেট করুন", "Set a 4-6 digit PIN first"),
                    icon = Icons.Outlined.Lock,
                    checked = settings.appLockEnabled,
                    onCheckedChange = { enable ->
                        if (enable && !settings.hasPinSet) {
                            showPinDialog = true
                        } else {
                            onSetAppLockEnabled(enable)
                        }
                    }
                )
                OutlinedButton(
                    onClick = { showPinDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pin_button")
                ) {
                    Text(strings.setOrChangePin)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchSettingRow(
                    title = strings.enableFingerprint,
                    subtitle = if (biometricAvailable) {
                        strings.t("Android Native Biometric (কোনো তথ্য সংরক্ষণ হয় না)", "Native Android Biometric (no data stored)")
                    } else {
                        strings.fingerprintUnavailable
                    },
                    icon = Icons.Outlined.Fingerprint,
                    checked = settings.fingerprintEnabled && biometricAvailable,
                    enabled = biometricAvailable && settings.hasPinSet,
                    onCheckedChange = onSetFingerprintEnabled
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchSettingRow(
                    title = strings.lockOnBackground,
                    icon = Icons.Outlined.Lock,
                    checked = settings.lockOnBackground,
                    enabled = settings.appLockEnabled,
                    onCheckedChange = onSetLockOnBackground
                )
                Text(
                    text = "${strings.autoLockTimer}: ${settings.autoLockMinutes} ${strings.t("মিনিট", "min")}",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppConstants.AUTO_LOCK_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = settings.autoLockMinutes == preset,
                            onClick = { onSetAutoLockMinutes(preset) },
                            label = { Text("$preset ${strings.t("মি.", "m")}") }
                        )
                    }
                    FilterChip(
                        selected = settings.autoLockMinutes !in AppConstants.AUTO_LOCK_PRESETS,
                        onClick = { showCustomLockDialog = true },
                        label = { Text(strings.t("Custom", "Custom")) }
                    )
                }
            }

            // Notification & Bill Reminder Section
            SettingsCard(title = strings.reminderSection) {
                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Button(
                        onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.notificationPermissionNeeded)
                    }
                }
                SwitchSettingRow(
                    title = strings.enableReminders,
                    subtitle = strings.t(
                        "পরবর্তী মাসের নির্ধারিত তারিখের ১ দিন আগে অটো নোটিফিকেশন",
                        "Automatic alert 1 day before each customer's next month date"
                    ),
                    icon = Icons.Outlined.NotificationsActive,
                    checked = settings.remindersEnabled,
                    onCheckedChange = onSetRemindersEnabled
                )
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m -> onSetReminderTime(h, m) },
                            settings.reminderHour,
                            settings.reminderMinute,
                            false
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.reminderTimeLabel}: ${DateUtils.formatTime12Hour(settings.reminderHour, settings.reminderMinute)}")
                }
                OutlinedButton(
                    onClick = {
                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_notification_button")
                ) {
                    Text(strings.testNotification)
                }
            }

            // Database, Backup & Export Section
            SettingsCard(title = strings.dataSection) {
                Button(
                    onClick = { createBackupLauncher.launch("BillCollect_Backup_${DateUtils.todayIso()}.json") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_backup_button")
                ) {
                    Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.exportBackup)
                }
                OutlinedButton(
                    onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restore_backup_button")
                ) {
                    Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.restoreBackup)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportCsvLauncher.launch("BillCollect_${DateUtils.todayIso()}.csv") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_csv_button")
                    ) {
                        Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.exportCsv, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShareCsv,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share CSV", modifier = Modifier.size(18.dp))
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedButton(
                    onClick = onOpenAuditHistory,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.menuAuditHistory)
                }
            }

            DeveloperFooter()
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun SetPinDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSavePin: (String) -> Unit
) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.setOrChangePin) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 6) pin1 = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.t("নতুন PIN (৪-৬ সংখ্যা)", "New PIN (4-6 digits)")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 6) pin2 = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.t("আবার PIN লিখুন", "Confirm PIN")) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    pin1.length < 4 -> error = strings.t("কমপক্ষে ৪ সংখ্যার PIN দিন", "PIN must be 4-6 digits")
                    pin1 != pin2 -> error = strings.t("দুটি PIN মিলছে না", "PINs do not match")
                    else -> onSavePin(pin1)
                }
            }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
