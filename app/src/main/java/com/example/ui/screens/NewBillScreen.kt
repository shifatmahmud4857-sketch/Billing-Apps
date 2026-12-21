package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.CustomerEntity
import com.example.data.DateUtils
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.PaymentOptionChip
import com.example.ui.components.StatusBadge
import com.example.ui.strings.AppStrings
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldDark
import com.example.ui.theme.StatusEmeraldSoft
import com.example.ui.theme.StatusRed
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBillScreen(
    strings: AppStrings,
    onLookupCustomer: suspend (String) -> CustomerEntity?,
    onCheckDuplicate: suspend (String, String) -> Boolean,
    onSaveBill: (
        customerId: String,
        name: String,
        address: String,
        prevAmount: Int,
        currentAmount: Int,
        prevPaid: Boolean,
        dateIso: String,
        timeFormatted: String,
        isDuplicate: Boolean,
        onComplete: () -> Unit
    ) -> Unit,
    onNavigateBackToDashboard: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var idSuffix by remember { mutableStateOf("") }
    var matchedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

    var customerName by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf(AppConstants.ADDRESS_LIST.first()) }
    var addressExpanded by remember { mutableStateOf(false) }

    var prevBillAmount by remember { mutableStateOf("0") }

    var selectedAmountOption by remember { mutableStateOf("700") }
    var customAmountText by remember { mutableStateOf("") }
    var amountExpanded by remember { mutableStateOf(false) }

    var previousPaymentPaid by remember { mutableStateOf(true) }

    var collectionDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var collectionTime by remember { mutableStateOf(DateUtils.nowTimeFormatted()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var formError by remember { mutableStateOf<String?>(null) }
    var showDuplicateAlert by remember { mutableStateOf(false) }
    var pendingSaveAmount by remember { mutableStateOf(0) }

    val fullCustomerId = remember(idSuffix) {
        if (idSuffix.isBlank()) "" else "${AppConstants.CUSTOMER_ID_PREFIX}${idSuffix.trim().uppercase()}"
    }

    // Live lookup when user types Customer ID suffix
    LaunchedEffect(fullCustomerId) {
        if (fullCustomerId.isNotBlank()) {
            val found = onLookupCustomer(fullCustomerId)
            matchedCustomer = found
            if (found != null) {
                customerName = found.name
                customerAddress = found.address
                prevBillAmount = found.lastBillAmount.toString()
                if (found.lastBillAmount in AppConstants.BILL_AMOUNTS) {
                    selectedAmountOption = found.lastBillAmount.toString()
                } else if (found.lastBillAmount > 0) {
                    selectedAmountOption = "CUSTOM"
                    customAmountText = found.lastBillAmount.toString()
                }
            }
        } else {
            matchedCustomer = null
        }
    }

    val reminderDates = remember(collectionDate) {
        DateUtils.computeNextCollectionAndReminder(collectionDate)
    }

    fun executeSave(amount: Int, isDuplicate: Boolean) {
        onSaveBill(
            fullCustomerId,
            customerName.trim(),
            customerAddress,
            prevBillAmount.toIntOrNull() ?: 0,
            amount,
            previousPaymentPaid,
            collectionDate,
            collectionTime,
            isDuplicate
        ) {
            idSuffix = ""
            matchedCustomer = null
            customerName = ""
            prevBillAmount = "0"
            customAmountText = ""
            selectedAmountOption = "700"
            previousPaymentPaid = true
            collectionDate = DateUtils.todayIso()
            collectionTime = DateUtils.nowTimeFormatted()
            formError = null
            onNavigateBackToDashboard()
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDateIso = collectionDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { collectionDate = it }
        )
    }

    if (showDuplicateAlert) {
        AlertDialog(
            onDismissRequest = { showDuplicateAlert = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = StatusAmber,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = { Text(strings.duplicateTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.duplicateMessage, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusAmberSoft
                    ) {
                        Text(
                            text = "$fullCustomerId • $customerName (${DateUtils.formatShortDate(collectionDate, strings.isBn)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = StatusAmberDark,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDuplicateAlert = false
                        executeSave(pendingSaveAmount, isDuplicate = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAmber),
                    modifier = Modifier.testTag("duplicate_continue_button")
                ) {
                    Text(strings.continueAction)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDuplicateAlert = false },
                    modifier = Modifier.testTag("duplicate_cancel_button")
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Customer Identity
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.t("গ্রাহকের তথ্য", "Customer Details"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (fullCustomerId.isNotBlank()) {
                            StatusBadge(
                                label = if (matchedCustomer != null) strings.existingCustomerFound else strings.newCustomerBadge,
                                backgroundColor = if (matchedCustomer != null) StatusEmeraldSoft else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (matchedCustomer != null) StatusEmeraldDark else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Customer ID with fixed DI- Prefix
                    OutlinedTextField(
                        value = idSuffix,
                        onValueChange = { input ->
                            // Only accept alphanumeric digits after DI- prefix; strip DI- if pasted
                            val clean = input.uppercase()
                                .removePrefix(AppConstants.CUSTOMER_ID_PREFIX)
                                .filter { it.isDigit() }
                            idSuffix = clean
                            formError = null
                        },
                        label = { Text(strings.customerIdLabel) },
                        placeholder = { Text("001, 002, 003...") },
                        prefix = {
                            Text(
                                text = AppConstants.CUSTOMER_ID_PREFIX,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        supportingText = {
                            if (fullCustomerId.isNotBlank()) {
                                Text("ID: $fullCustomerId")
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_id_input")
                    )

                    // Customer Name
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = {
                            customerName = it
                            formError = null
                        },
                        label = { Text(strings.customerNameLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input")
                    )

                    // Address Dropdown (Exact 9 Banskhali Areas)
                    ExposedDropdownMenuBox(
                        expanded = addressExpanded,
                        onExpandedChange = { addressExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = customerAddress,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.customerAddressLabel) },
                            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("customer_address_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = addressExpanded,
                            onDismissRequest = { addressExpanded = false }
                        ) {
                            AppConstants.ADDRESS_LIST.forEach { area ->
                                DropdownMenuItem(
                                    text = { Text(area) },
                                    onClick = {
                                        customerAddress = area
                                        addressExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Card 2: Bill Amounts & Previous Payment Status
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.t("বিলের বিবরণ", "Bill Details"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Previous Bill Amount
                    OutlinedTextField(
                        value = prevBillAmount,
                        onValueChange = { prevBillAmount = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.previousBillAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("previous_bill_amount_input")
                    )

                    // Current Bill Amount Dropdown
                    ExposedDropdownMenuBox(
                        expanded = amountExpanded,
                        onExpandedChange = { amountExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = if (selectedAmountOption == "CUSTOM") {
                                strings.customAmountOption
                            } else {
                                "$selectedAmountOption টাকা"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.currentBillAmountLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = amountExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("bill_amount_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = amountExpanded,
                            onDismissRequest = { amountExpanded = false }
                        ) {
                            AppConstants.BILL_AMOUNTS.forEach { amt ->
                                DropdownMenuItem(
                                    text = { Text("$amt টাকা") },
                                    onClick = {
                                        selectedAmountOption = amt.toString()
                                        amountExpanded = false
                                        formError = null
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(strings.customAmountOption) },
                                onClick = {
                                    selectedAmountOption = "CUSTOM"
                                    amountExpanded = false
                                    formError = null
                                }
                            )
                        }
                    }

                    if (selectedAmountOption == "CUSTOM") {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = {
                                customAmountText = it.filter { ch -> ch.isDigit() }
                                formError = null
                            },
                            label = { Text(strings.customAmountLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_amount_input")
                        )
                    }

                    // Previous Payment Status (হ্যাঁ / না)
                    Text(
                        text = strings.previousPaymentStatusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PaymentOptionChip(
                            label = strings.yesPaid,
                            selected = previousPaymentPaid,
                            selectedColor = StatusEmerald,
                            onClick = { previousPaymentPaid = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prev_payment_yes")
                        )
                        PaymentOptionChip(
                            label = strings.noUnpaid,
                            selected = !previousPaymentPaid,
                            selectedColor = StatusRed,
                            onClick = { previousPaymentPaid = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prev_payment_no")
                        )
                    }
                }
            }

            // Card 3: Date, Time & Next Reminder Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.t("তারিখ ও সময়", "Collection Date & Time"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("collection_date_button")
                        ) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = DateUtils.formatShortDate(collectionDate, strings.isBn),
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance()
                                TimePickerDialog(
                                    context,
                                    { _, h, m -> collectionTime = DateUtils.formatTime12Hour(h, m) },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("collection_time_button")
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = collectionTime, maxLines = 1)
                        }
                    }

                    // Smart Reminder Preview
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${strings.nextReminderPreview}: ${DateUtils.formatDisplayDate(reminderDates.reminderDateIso, strings.isBn)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${strings.nextCollectionLabel}: ${DateUtils.formatDisplayDate(reminderDates.nextCollectionDateIso, strings.isBn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            formError?.let { error ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val amount = if (selectedAmountOption == "CUSTOM") {
                        customAmountText.toIntOrNull() ?: 0
                    } else {
                        selectedAmountOption.toIntOrNull() ?: 0
                    }
                    when {
                        idSuffix.isBlank() -> formError = strings.t(
                            "Customer ID সংখ্যাটি লিখুন (যেমন: 001)",
                            "Please enter Customer ID digits (e.g. 001)"
                        )
                        customerName.isBlank() -> formError = strings.t(
                            "গ্রাহকের নাম লিখুন",
                            "Please enter customer name"
                        )
                        amount <= 0 -> formError = strings.t(
                            "সঠিক বিলের পরিমাণ নির্বাচন বা লিখুন",
                            "Please enter a valid bill amount"
                        )
                        else -> {
                            scope.launch {
                                val isDup = onCheckDuplicate(fullCustomerId, collectionDate)
                                if (isDup) {
                                    pendingSaveAmount = amount
                                    showDuplicateAlert = true
                                } else {
                                    executeSave(amount, isDuplicate = false)
                                }
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_bill_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.saveBillButton,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            DeveloperFooter()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
