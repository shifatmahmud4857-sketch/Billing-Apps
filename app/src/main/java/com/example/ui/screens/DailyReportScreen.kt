package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.BillCard
import com.example.ui.components.DeleteBillConfirmDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EditBillDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusEmeraldDark
import java.util.Calendar

@Composable
fun DailyReportScreen(
    bills: List<BillEntity>,
    strings: AppStrings,
    onToggleHandover: (Long, Boolean) -> Unit,
    onUpdateBill: (BillEntity, String, String, Int, Boolean, String, Boolean) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    onOpenPdfReports: () -> Unit
) {
    var selectedDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingBill by remember { mutableStateOf<BillEntity?>(null) }
    var deletingBill by remember { mutableStateOf<BillEntity?>(null) }

    val dailyBills = remember(bills, selectedDate) {
        bills.filter { it.collectionDate == selectedDate }
    }
    val totalCollected = remember(dailyBills) { dailyBills.sumOf { it.currentBillAmount } }
    val uniqueCustomers = remember(dailyBills) { dailyBills.map { it.customerId }.distinct().size }
    val handedOverTotal = remember(dailyBills) { dailyBills.filter { it.officeHandover }.sumOf { it.currentBillAmount } }
    val pendingTotal = totalCollected - handedOverTotal

    fun shiftDate(deltaDays: Int) {
        val cal = DateUtils.toCalendar(selectedDate)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        selectedDate = DateUtils.formatMillisDate(cal.timeInMillis)
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDateIso = selectedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selectedDate = it }
        )
    }

    editingBill?.let { bill ->
        EditBillDialog(
            bill = bill,
            strings = strings,
            onDismiss = { editingBill = null },
            onSave = { name, addr, amt, prevPaid, date, handover ->
                onUpdateBill(bill, name, addr, amt, prevPaid, date, handover)
                editingBill = null
            }
        )
    }

    deletingBill?.let { bill ->
        DeleteBillConfirmDialog(
            bill = bill,
            strings = strings,
            onDismiss = { deletingBill = null },
            onConfirmDelete = {
                onDeleteBill(bill)
                deletingBill = null
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date Selector Bar
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { shiftDate(-1) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous Day")
                        }
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.testTag("daily_report_date_picker")
                        ) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(DateUtils.formatDisplayDate(selectedDate, strings.isBn))
                        }
                        IconButton(onClick = { shiftDate(1) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Day")
                        }
                    }
                }
            }

            // Daily Closing Summary Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = NavyDeep
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.dailyClosingSummary,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            IconButton(onClick = onOpenPdfReports) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = strings.savePdf,
                                    tint = Color.White
                                )
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        SummaryRow(
                            label = strings.totalCollectedLabel,
                            value = DateUtils.formatCurrency(totalCollected, strings.isBn),
                            valueColor = Color(0xFF7DD3FC)
                        )
                        SummaryRow(
                            label = strings.todayCustomersCount,
                            value = "${if (strings.isBn) DateUtils.toBengaliDigits("$uniqueCustomers") else uniqueCustomers} ${strings.customersUnit} (${dailyBills.size} ${strings.billsUnit})",
                            valueColor = Color.White
                        )
                        SummaryRow(
                            label = strings.handedOverTotalLabel,
                            value = DateUtils.formatCurrency(handedOverTotal, strings.isBn),
                            valueColor = Color(0xFF6EE7B7)
                        )
                        SummaryRow(
                            label = strings.outstandingHandoverLabel,
                            value = DateUtils.formatCurrency(pendingTotal, strings.isBn),
                            valueColor = Color(0xFFFCD34D)
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        SummaryRow(
                            label = strings.dailyTotalAccount,
                            value = DateUtils.formatCurrency(totalCollected, strings.isBn),
                            valueColor = Color.White,
                            bold = true
                        )
                    }
                }
            }

            if (dailyBills.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = strings.noBillsOnDate,
                        subtitle = DateUtils.formatDisplayDate(selectedDate, strings.isBn),
                        icon = Icons.Rounded.Assessment
                    )
                }
            } else {
                items(dailyBills, key = { it.id }) { bill ->
                    BillCard(
                        bill = bill,
                        strings = strings,
                        onToggleHandover = { checked -> onToggleHandover(bill.id, checked) },
                        onEdit = { editingBill = bill },
                        onDelete = { deletingBill = bill }
                    )
                }
            }

            item {
                DeveloperFooter()
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = if (bold) 1f else 0.8f)
        )
        Text(
            text = value,
            style = (if (bold) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall).copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}
