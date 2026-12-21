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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.StatusBadge
import com.example.ui.strings.AppStrings
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusEmeraldDark
import com.example.ui.theme.StatusEmeraldSoft

private data class DailyBreakdownRow(
    val dateIso: String,
    val dayNumber: Int,
    val totalAmount: Int,
    val customerCount: Int
)

@Composable
fun MonthlyReportScreen(
    bills: List<BillEntity>,
    strings: AppStrings
) {
    val (initYear, initMonth) = remember { DateUtils.currentYearMonth() }
    var selectedYear by remember { mutableIntStateOf(initYear) }
    var selectedMonth by remember { mutableIntStateOf(initMonth) }

    val monthBills = remember(bills, selectedYear, selectedMonth) {
        bills.filter { it.year == selectedYear && it.month == selectedMonth }
    }
    val monthTotal = remember(monthBills) { monthBills.sumOf { it.currentBillAmount } }
    val handedOverTotal = remember(monthBills) { monthBills.filter { it.officeHandover }.sumOf { it.currentBillAmount } }
    val pendingTotal = monthTotal - handedOverTotal

    // Explicitly show every single day of the month (with 0 টাকা if no collection!)
    val dayRows = remember(monthBills, selectedYear, selectedMonth) {
        val totalDays = DateUtils.daysInMonth(selectedYear, selectedMonth)
        val grouped = monthBills.groupBy { it.collectionDate }
        (1..totalDays).map { day ->
            val iso = DateUtils.toIso(selectedYear, selectedMonth, day)
            val list = grouped[iso].orEmpty()
            DailyBreakdownRow(
                dateIso = iso,
                dayNumber = day,
                totalAmount = list.sumOf { it.currentBillAmount },
                customerCount = list.size
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Month Navigator (Previous Month / Next Month)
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
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val (py, pm) = DateUtils.previousMonth(selectedYear, selectedMonth)
                                selectedYear = py
                                selectedMonth = pm
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("prev_month_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth)
                            Text(strings.prevMonth)
                        }

                        Text(
                            text = DateUtils.monthYearLabel(selectedYear, selectedMonth, strings.isBn),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedButton(
                            onClick = {
                                val (ny, nm) = DateUtils.nextMonth(selectedYear, selectedMonth)
                                selectedYear = ny
                                selectedMonth = nm
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Text(strings.nextMonth)
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth)
                        }
                    }
                }
            }

            // Monthly KPI Summary Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MonthSummaryTile(
                            title = strings.totalCollectedLabel,
                            value = DateUtils.formatCurrency(monthTotal, strings.isBn),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        MonthSummaryTile(
                            title = strings.totalBillsLabel,
                            value = "${if (strings.isBn) DateUtils.toBengaliDigits("${monthBills.size}") else monthBills.size} ${strings.billsUnit}",
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MonthSummaryTile(
                            title = strings.handedOverTotalLabel,
                            value = DateUtils.formatCurrency(handedOverTotal, strings.isBn),
                            containerColor = StatusEmeraldSoft,
                            contentColor = StatusEmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                        MonthSummaryTile(
                            title = strings.outstandingHandoverLabel,
                            value = DateUtils.formatCurrency(pendingTotal, strings.isBn),
                            containerColor = StatusAmberSoft,
                            contentColor = StatusAmberDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = strings.dailyBreakdown,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(dayRows, key = { it.dateIso }) { row ->
                val hasCollection = row.totalAmount > 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasCollection) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (hasCollection) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = DateUtils.formatDisplayDate(row.dateIso, strings.isBn),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (hasCollection) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${DateUtils.shortDayName(row.dateIso)} • ${if (strings.isBn) DateUtils.toBengaliDigits("${row.customerCount}") else row.customerCount} ${strings.customersUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (hasCollection) {
                            Text(
                                text = DateUtils.formatCurrency(row.totalAmount, strings.isBn),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            StatusBadge(
                                label = if (strings.isBn) "০ টাকা" else "0 Tk",
                                backgroundColor = MaterialTheme.colorScheme.outlineVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
private fun MonthSummaryTile(
    title: String,
    value: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor
            )
        }
    }
}
