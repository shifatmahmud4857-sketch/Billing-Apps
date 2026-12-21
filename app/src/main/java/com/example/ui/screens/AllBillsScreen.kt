package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.BillCard
import com.example.ui.components.DeleteBillConfirmDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EditBillDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.strings.AppStrings

@Composable
fun AllBillsScreen(
    bills: List<BillEntity>,
    strings: AppStrings,
    onToggleHandover: (Long, Boolean) -> Unit,
    onUpdateBill: (BillEntity, String, String, Int, Boolean, String, Boolean) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    onOpenAuditHistory: () -> Unit,
    onAddNewBill: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, HANDED_OVER, PENDING, DUPLICATE
    var editingBill by remember { mutableStateOf<BillEntity?>(null) }
    var deletingBill by remember { mutableStateOf<BillEntity?>(null) }

    val filteredBills = remember(bills, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        bills.filter { bill ->
            val matchesFilter = when (selectedFilter) {
                "HANDED_OVER" -> bill.officeHandover
                "PENDING" -> !bill.officeHandover
                "DUPLICATE" -> bill.isDuplicate
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                bill.customerId.lowercase().contains(q) ||
                bill.customerName.lowercase().contains(q) ||
                bill.customerAddress.lowercase().contains(q) ||
                bill.collectionDate.contains(q)
            matchesFilter && matchesQuery
        }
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
                trailingIcon = {
                    IconButton(onClick = onOpenAuditHistory) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = strings.menuAuditHistory,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("all_bills_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf(
                    "ALL" to strings.allFilter,
                    "PENDING" to strings.pendingBadge,
                    "HANDED_OVER" to strings.handedOverBadge,
                    "DUPLICATE" to strings.duplicateBadge
                )
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredBills.size} ${strings.billsUnit} • ${DateUtils.formatCurrency(filteredBills.sumOf { it.currentBillAmount }, strings.isBn)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onOpenAuditHistory) {
                    Text(strings.menuAuditHistory)
                }
            }

            if (filteredBills.isEmpty()) {
                EmptyStateCard(
                    title = strings.noDataYet,
                    subtitle = strings.noDataHint,
                    actionLabel = strings.menuNewBill,
                    onAction = onAddNewBill
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredBills, key = { it.id }) { bill ->
                        BillCard(
                            bill = bill,
                            strings = strings,
                            onToggleHandover = { checked -> onToggleHandover(bill.id, checked) },
                            onEdit = { editingBill = bill },
                            onDelete = { deletingBill = bill }
                        )
                    }
                    item { DeveloperFooter() }
                }
            }
        }
    }
}
