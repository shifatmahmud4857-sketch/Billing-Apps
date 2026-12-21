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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.BillCard
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.PlusJakartaSansFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearlyHistoryScreen(
    bills: List<BillEntity>,
    strings: AppStrings,
    onToggleHandover: (Long, Boolean) -> Unit
) {
    val currentYear = remember { DateUtils.currentYearMonth().first }
    val yearOptions = remember(bills, currentYear) {
        val baseYears = (2026..maxOf(2028, currentYear + 1)).toSet()
        val dataYears = bills.map { it.year }.toSet()
        (baseYears + dataYears).sorted()
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf<Int?>(currentYear) }
    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    var selectedAddress by remember { mutableStateOf<String?>(null) }

    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }
    var addressExpanded by remember { mutableStateOf(false) }

    val filtered = remember(bills, searchQuery, selectedYear, selectedMonth, selectedAddress) {
        val q = searchQuery.trim().lowercase()
        bills.filter { b ->
            val matchYear = selectedYear == null || b.year == selectedYear
            val matchMonth = selectedMonth == null || b.month == selectedMonth
            val matchAddr = selectedAddress == null || b.customerAddress == selectedAddress
            val matchQuery = q.isEmpty() ||
                b.customerId.lowercase().contains(q) ||
                b.customerName.lowercase().contains(q) ||
                b.customerAddress.lowercase().contains(q)
            matchYear && matchMonth && matchAddr && matchQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Year & Month Dropdown Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedYear?.let { if (strings.isBn) DateUtils.toBengaliDigits("$it") else "$it" } ?: strings.allYears,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.t("বছর", "Year")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(yearExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = yearExpanded,
                        onDismissRequest = { yearExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.allYears) },
                            onClick = { selectedYear = null; yearExpanded = false }
                        )
                        yearOptions.forEach { y ->
                            DropdownMenuItem(
                                text = { Text(if (strings.isBn) DateUtils.toBengaliDigits("$y") else "$y") },
                                onClick = { selectedYear = y; yearExpanded = false }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedMonth?.let { DateUtils.monthName(it, strings.isBn) } ?: strings.allMonths,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.t("মাস", "Month")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(monthExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = monthExpanded,
                        onDismissRequest = { monthExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.allMonths) },
                            onClick = { selectedMonth = null; monthExpanded = false }
                        )
                        (1..12).forEach { m ->
                            DropdownMenuItem(
                                text = { Text(DateUtils.monthName(m, strings.isBn)) },
                                onClick = { selectedMonth = m; monthExpanded = false }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            ExposedDropdownMenuBox(
                expanded = addressExpanded,
                onExpandedChange = { addressExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedAddress ?: strings.allAddresses,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.customerAddressLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(addressExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = addressExpanded,
                    onDismissRequest = { addressExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.allAddresses) },
                        onClick = { selectedAddress = null; addressExpanded = false }
                    )
                    AppConstants.ADDRESS_LIST.forEach { addr ->
                        DropdownMenuItem(
                            text = { Text(addr) },
                            onClick = { selectedAddress = addr; addressExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filtered.size} ${strings.billsUnit}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = DateUtils.formatCurrency(filtered.sumOf { it.currentBillAmount }, strings.isBn),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (filtered.isEmpty()) {
                EmptyStateCard(
                    title = strings.t("এই ফিল্টারে কোনো তথ্য নেই", "No records match filters"),
                    subtitle = strings.t("বছর, মাস বা এলাকা পরিবর্তন করে দেখুন", "Try adjusting year, month, or area filters"),
                    icon = Icons.Outlined.CalendarMonth
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { bill ->
                        BillCard(
                            bill = bill,
                            strings = strings,
                            showActions = false,
                            onToggleHandover = { checked -> onToggleHandover(bill.id, checked) }
                        )
                    }
                    item { DeveloperFooter() }
                }
            }
        }
    }
}
