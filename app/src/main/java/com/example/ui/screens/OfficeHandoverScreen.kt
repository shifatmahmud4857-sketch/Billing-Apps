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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.BillCard
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusEmeraldDark
import com.example.ui.theme.StatusEmeraldSoft

@Composable
fun OfficeHandoverScreen(
    bills: List<BillEntity>,
    strings: AppStrings,
    onToggleHandover: (Long, Boolean) -> Unit
) {
    var filterMode by remember { mutableStateOf("PENDING") } // ALL, PENDING, HANDED_OVER
    var query by remember { mutableStateOf("") }

    val handedOverBills = remember(bills) { bills.filter { it.officeHandover } }
    val pendingBills = remember(bills) { bills.filter { !it.officeHandover } }

    val filtered = remember(bills, filterMode, query) {
        val q = query.trim().lowercase()
        bills.filter { bill ->
            val matchStatus = when (filterMode) {
                "PENDING" -> !bill.officeHandover
                "HANDED_OVER" -> bill.officeHandover
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                bill.customerId.lowercase().contains(q) ||
                bill.customerName.lowercase().contains(q) ||
                bill.customerAddress.lowercase().contains(q)
            matchStatus && matchQuery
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = StatusEmeraldSoft,
                    border = BorderStroke(1.dp, StatusEmeraldDark.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.officeHandedOver,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusEmeraldDark
                        )
                        Text(
                            text = DateUtils.formatCurrency(handedOverBills.sumOf { it.currentBillAmount }, strings.isBn),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = StatusEmeraldDark
                        )
                        Text(
                            text = "${handedOverBills.size} ${strings.billsUnit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmeraldDark
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = StatusAmberSoft,
                    border = BorderStroke(1.dp, StatusAmberDark.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.officePending,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusAmberDark
                        )
                        Text(
                            text = DateUtils.formatCurrency(pendingBills.sumOf { it.currentBillAmount }, strings.isBn),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = StatusAmberDark
                        )
                        Text(
                            text = "${pendingBills.size} ${strings.billsUnit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAmberDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterMode == "PENDING",
                    onClick = { filterMode = "PENDING" },
                    label = { Text("${strings.pendingBadge} (${pendingBills.size})") }
                )
                FilterChip(
                    selected = filterMode == "HANDED_OVER",
                    onClick = { filterMode = "HANDED_OVER" },
                    label = { Text("${strings.handedOverBadge} (${handedOverBills.size})") }
                )
                FilterChip(
                    selected = filterMode == "ALL",
                    onClick = { filterMode = "ALL" },
                    label = { Text(strings.allFilter) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.t(
                    "টিক দিলে অফিসে জমা হয়েছে হিসেবে সংরক্ষিত হবে। ভুল হলে আবার আন-টিক করতে পারবেন।",
                    "Check a bill to mark it handed over to the office. Uncheck anytime to revert."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    title = strings.t("কোনো বিল পাওয়া যায়নি", "No bills in this filter"),
                    subtitle = strings.t("অন্য ফিল্টার নির্বাচন করে দেখুন", "Try switching filters above"),
                    icon = Icons.Outlined.AccountBalanceWallet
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
                            showHandoverCheckbox = true,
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
