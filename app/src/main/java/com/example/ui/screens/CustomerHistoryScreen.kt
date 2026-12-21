package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import com.example.data.DateUtils
import com.example.ui.components.BillCard
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.strings.AppStrings
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun CustomerHistoryScreen(
    customers: List<CustomerEntity>,
    bills: List<BillEntity>,
    strings: AppStrings,
    onToggleHandover: (Long, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }

    val matchingCustomers = remember(customers, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) customers
        else customers.filter {
            it.customerId.lowercase().contains(q) ||
                it.name.lowercase().contains(q) ||
                it.address.lowercase().contains(q)
        }
    }

    val activeCustomer = remember(customers, selectedCustomerId) {
        selectedCustomerId?.let { id -> customers.firstOrNull { it.customerId == id } }
    }

    val customerBills = remember(bills, activeCustomer) {
        activeCustomer?.let { c -> bills.filter { it.customerId == c.customerId } }.orEmpty()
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
                value = query,
                onValueChange = {
                    query = it
                    selectedCustomerId = null
                },
                placeholder = { Text(strings.t("Customer ID (যেমন DI-001) বা নাম লিখুন", "Search Customer ID (e.g. DI-001) or name")) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_history_search")
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (activeCustomer != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = NavyDeep
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        label = activeCustomer.customerId,
                                        backgroundColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f),
                                        contentColor = androidx.compose.ui.graphics.Color(0xFF7DD3FC)
                                    )
                                    TextButton(onClick = { selectedCustomerId = null }) {
                                        Text(
                                            text = strings.t("সব গ্রাহক", "All Customers"),
                                            color = androidx.compose.ui.graphics.Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = activeCustomer.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = androidx.compose.ui.graphics.Color.White
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.height(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = activeCustomer.address,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${strings.totalCollectedLabel}: ${DateUtils.formatCurrency(customerBills.sumOf { it.currentBillAmount }, strings.isBn)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = androidx.compose.ui.graphics.Color(0xFF6EE7B7)
                                    )
                                    Text(
                                        text = "${customerBills.size} ${strings.billsUnit}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = androidx.compose.ui.graphics.Color.White
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = androidx.compose.ui.graphics.Color(0xFFFCD34D),
                                        modifier = Modifier.height(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${strings.nextReminderPreview}: ${DateUtils.formatDisplayDate(activeCustomer.nextReminderDate, strings.isBn)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = androidx.compose.ui.graphics.Color(0xFFFCD34D)
                                    )
                                }
                            }
                        }
                    }

                    items(customerBills, key = { it.id }) { bill ->
                        BillCard(
                            bill = bill,
                            strings = strings,
                            showActions = false,
                            onToggleHandover = { checked -> onToggleHandover(bill.id, checked) }
                        )
                    }
                    item { DeveloperFooter() }
                }
            } else {
                if (matchingCustomers.isEmpty()) {
                    EmptyStateCard(
                        title = strings.t("কোনো গ্রাহক পাওয়া যায়নি", "No customers found"),
                        subtitle = strings.t("নতুন বিল এন্ট্রি করলে গ্রাহকের তালিকা তৈরি হবে", "Customers appear here after saving bills"),
                        icon = Icons.Outlined.PersonSearch
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(matchingCustomers, key = { it.customerId }) { customer ->
                            val count = bills.count { it.customerId == customer.customerId }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCustomerId = customer.customerId }
                                    .testTag("customer_row_${customer.customerId}"),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            StatusBadge(
                                                label = customer.customerId,
                                                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                text = customer.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "${customer.address} • ${strings.t("সর্বশেষ", "Last")}: ${DateUtils.formatShortDate(customer.lastCollectionDate, strings.isBn)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = DateUtils.formatCurrency(customer.lastBillAmount, strings.isBn),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "$count ${strings.billsUnit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        item { DeveloperFooter() }
                    }
                }
            }
        }
    }
}
