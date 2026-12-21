package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.strings.AppStrings
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldDark
import com.example.ui.theme.StatusEmeraldSoft
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedDark
import com.example.ui.theme.StatusRedSoft
import java.util.Calendar
import java.util.TimeZone

@Composable
fun DeveloperFooter(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = AppConstants.DEVELOPER_LINE_1,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = AppConstants.DEVELOPER_LINE_2,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = AppConstants.DEVELOPER_CONTACT,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.ReceiptLong,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.testTag("empty_state_action_button")
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun BillCard(
    bill: BillEntity,
    strings: AppStrings,
    showHandoverCheckbox: Boolean = true,
    showActions: Boolean = true,
    onToggleHandover: ((Boolean) -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bill_card_${bill.customerId}")
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (bill.officeHandover) StatusEmerald.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline
        ),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showHandoverCheckbox && onToggleHandover != null) {
                    Checkbox(
                        checked = bill.officeHandover,
                        onCheckedChange = onToggleHandover,
                        colors = CheckboxDefaults.colors(
                            checkedColor = StatusEmerald,
                            uncheckedColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("handover_checkbox_${bill.id}")
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(
                            label = bill.customerId,
                            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (bill.isDuplicate) {
                            StatusBadge(
                                label = strings.duplicateBadge,
                                backgroundColor = StatusAmberSoft,
                                contentColor = StatusAmberDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bill.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = DateUtils.formatCurrency(bill.currentBillAmount, strings.isBn),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusBadge(
                        label = if (bill.officeHandover) strings.handedOverBadge else strings.pendingBadge,
                        backgroundColor = if (bill.officeHandover) StatusEmeraldSoft else StatusAmberSoft,
                        contentColor = if (bill.officeHandover) StatusEmeraldDark else StatusAmberDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = bill.customerAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(
                    label = "${strings.t("আগের", "Prev")}: ${if (bill.previousPaymentPaid) strings.yesPaid else strings.noUnpaid}",
                    backgroundColor = if (bill.previousPaymentPaid) StatusEmeraldSoft else StatusRedSoft,
                    contentColor = if (bill.previousPaymentPaid) StatusEmeraldDark else StatusRedDark
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = DateUtils.formatShortDate(bill.collectionDate, strings.isBn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = bill.collectionTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showActions && (onEdit != null || onDelete != null)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onEdit != null) {
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier.testTag("edit_bill_${bill.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = strings.editBill,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (onDelete != null) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("delete_bill_${bill.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = strings.deleteBill,
                                    tint = StatusRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerDialog(
    initialDateIso: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val parts = DateUtils.parseIso(initialDateIso)
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(parts.year, parts.month - 1, parts.day, 12, 0, 0)
    }
    val state = rememberDatePickerState(initialSelectedDateMillis = utcCal.timeInMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = millis
                        }
                        onDateSelected(
                            DateUtils.toIso(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                        )
                    }
                    onDismiss()
                }
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBillDialog(
    bill: BillEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (
        newName: String,
        newAddress: String,
        newAmount: Int,
        newPrevPaid: Boolean,
        newDate: String,
        newHandover: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(bill.customerName) }
    var address by remember { mutableStateOf(bill.customerAddress) }
    var addressExpanded by remember { mutableStateOf(false) }

    val initialIsPreset = bill.currentBillAmount in AppConstants.BILL_AMOUNTS
    var amountSelection by remember {
        mutableStateOf(if (initialIsPreset) bill.currentBillAmount.toString() else "CUSTOM")
    }
    var customAmount by remember { mutableStateOf(bill.currentBillAmount.toString()) }
    var amountExpanded by remember { mutableStateOf(false) }

    var prevPaid by remember { mutableStateOf(bill.previousPaymentPaid) }
    var collectionDate by remember { mutableStateOf(bill.collectionDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var officeHandover by remember { mutableStateOf(bill.officeHandover) }
    var errorText by remember { mutableStateOf<String?>(null) }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDateIso = collectionDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { collectionDate = it }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${strings.editBill} (${bill.customerId})",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.customerNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = addressExpanded,
                    onExpandedChange = { addressExpanded = it }
                ) {
                    OutlinedTextField(
                        value = address,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.customerAddressLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = addressExpanded,
                        onDismissRequest = { addressExpanded = false }
                    ) {
                        AppConstants.ADDRESS_LIST.forEach { addr ->
                            DropdownMenuItem(
                                text = { Text(addr) },
                                onClick = {
                                    address = addr
                                    addressExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = amountExpanded,
                    onExpandedChange = { amountExpanded = it }
                ) {
                    OutlinedTextField(
                        value = if (amountSelection == "CUSTOM") strings.customAmountOption else "$amountSelection টাকা",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.currentBillAmountLabel) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = amountExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = amountExpanded,
                        onDismissRequest = { amountExpanded = false }
                    ) {
                        AppConstants.BILL_AMOUNTS.forEach { amt ->
                            DropdownMenuItem(
                                text = { Text("$amt টাকা") },
                                onClick = {
                                    amountSelection = amt.toString()
                                    customAmount = amt.toString()
                                    amountExpanded = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(strings.customAmountOption) },
                            onClick = {
                                amountSelection = "CUSTOM"
                                amountExpanded = false
                            }
                        )
                    }
                }

                if (amountSelection == "CUSTOM") {
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { customAmount = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.customAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = strings.previousPaymentStatusLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentOptionChip(
                        label = strings.yesPaid,
                        selected = prevPaid,
                        selectedColor = StatusEmerald,
                        onClick = { prevPaid = true },
                        modifier = Modifier.weight(1f)
                    )
                    PaymentOptionChip(
                        label = strings.noUnpaid,
                        selected = !prevPaid,
                        selectedColor = StatusRed,
                        onClick = { prevPaid = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.collectionDateLabel}: ${DateUtils.formatDisplayDate(collectionDate, strings.isBn)}")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.menuOfficeHandover,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Switch(
                        checked = officeHandover,
                        onCheckedChange = { officeHandover = it }
                    )
                }

                errorText?.let {
                    Text(text = it, color = StatusRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = if (amountSelection == "CUSTOM") {
                        customAmount.toIntOrNull() ?: 0
                    } else {
                        amountSelection.toIntOrNull() ?: 0
                    }
                    when {
                        name.isBlank() -> errorText = strings.t("গ্রাহকের নাম লিখুন", "Enter customer name")
                        amt <= 0 -> errorText = strings.t("সঠিক টাকার পরিমাণ দিন", "Enter valid amount")
                        else -> onSave(name.trim(), address, amt, prevPaid, collectionDate, officeHandover)
                    }
                }
            ) { Text(strings.updateBill) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun PaymentOptionChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = label,
                tint = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DeleteBillConfirmDialog(
    bill: BillEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = StatusRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = { Text(strings.deleteBill) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.deleteConfirmMessage, style = MaterialTheme.typography.bodyMedium)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusRedSoft
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${bill.customerId} • ${bill.customerName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = StatusRedDark
                        )
                        Text(
                            text = "${DateUtils.formatCurrency(bill.currentBillAmount, strings.isBn)} • ${bill.collectionDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusRedDark
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
            ) {
                Text(strings.delete, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
