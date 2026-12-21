package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.data.ReminderEntity
import com.example.ui.components.BillCard
import com.example.ui.components.DeleteBillConfirmDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.EditBillDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LightBlueBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusAmberSoft
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldDark
import com.example.ui.theme.StatusEmeraldSoft
import com.example.viewmodel.DashboardSummary

@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    strings: AppStrings,
    onNavigate: (String) -> Unit,
    onToggleHandover: (Long, Boolean) -> Unit,
    onUpdateBill: (BillEntity, String, String, Int, Boolean, String, Boolean) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    var editingBill by remember { mutableStateOf<BillEntity?>(null) }
    var deletingBill by remember { mutableStateOf<BillEntity?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Financial Card
            item {
                DashboardHeroCard(summary = summary, strings = strings)
            }

            // KPI Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiStatCard(
                            title = strings.officeHandedOver,
                            value = DateUtils.formatCurrency(summary.handedOverTotal, strings.isBn),
                            subtitle = "${summary.handedOverCount} ${strings.billsUnit}",
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = StatusEmerald,
                            bgColor = StatusEmeraldSoft.copy(alpha = 0.45f),
                            onClick = { onNavigate("office_handover") },
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            title = strings.officePending,
                            value = DateUtils.formatCurrency(summary.pendingTotal, strings.isBn),
                            subtitle = "${summary.pendingCount} ${strings.billsUnit}",
                            icon = Icons.Rounded.PendingActions,
                            accentColor = StatusAmber,
                            bgColor = StatusAmberSoft.copy(alpha = 0.55f),
                            onClick = { onNavigate("office_handover") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiStatCard(
                            title = strings.todayCustomersCount,
                            value = if (strings.isBn) DateUtils.toBengaliDigits("${summary.todayCount}") else "${summary.todayCount}",
                            subtitle = DateUtils.formatShortDate(DateUtils.todayIso(), strings.isBn),
                            icon = Icons.Rounded.Today,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            bgColor = MaterialTheme.colorScheme.surface,
                            onClick = { onNavigate("daily_report") },
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            title = strings.totalCustomers,
                            value = if (strings.isBn) DateUtils.toBengaliDigits("${summary.totalCustomers}") else "${summary.totalCustomers}",
                            subtitle = "${summary.monthCount} ${strings.billsUnit} (${strings.t("চলতি মাস", "month")})",
                            icon = Icons.Rounded.Groups,
                            accentColor = MaterialTheme.colorScheme.primary,
                            bgColor = MaterialTheme.colorScheme.surface,
                            onClick = { onNavigate("customer_history") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick Actions Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val actions = listOf(
                            Triple(strings.menuNewBill, Icons.Rounded.AddCircle, "new_bill"),
                            Triple(strings.menuAllBills, Icons.Rounded.ReceiptLong, "all_bills"),
                            Triple(strings.menuDailyReport, Icons.Rounded.Assessment, "daily_report"),
                            Triple(strings.menuMonthlyReport, Icons.Rounded.CalendarMonth, "monthly_report"),
                            Triple(strings.menuCustomerHistory, Icons.Rounded.History, "customer_history"),
                            Triple(strings.menuOfficeHandover, Icons.Rounded.AccountBalanceWallet, "office_handover"),
                            Triple(strings.menuPdfReports, Icons.Rounded.PictureAsPdf, "pdf_reports")
                        )
                        items(actions) { (label, icon, route) ->
                            QuickActionChip(
                                label = label,
                                icon = icon,
                                onClick = { onNavigate(route) }
                            )
                        }
                    }
                }
            }

            // Upcoming Bill Reminders
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.nextReminders,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            if (summary.upcomingReminders.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = strings.t(
                                "নতুন বিল সংরক্ষণ করলে পরবর্তী মাসের ১ দিন আগের রিমাইন্ডার স্বয়ংক্রিয়ভাবে এখানে দেখা যাবে।",
                                "Save a bill to automatically schedule next-month (1 day prior) reminders here."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(summary.upcomingReminders, key = { it.customerId }) { reminder ->
                    ReminderPreviewCard(reminder = reminder, strings = strings)
                }
            }

            // Recent Collections
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.recentCollections,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (summary.recentBills.isNotEmpty()) {
                        TextButton(onClick = { onNavigate("all_bills") }) {
                            Text(strings.viewAll)
                        }
                    }
                }
            }

            if (summary.recentBills.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = strings.noDataYet,
                        subtitle = strings.noDataHint,
                        actionLabel = strings.menuNewBill,
                        onAction = { onNavigate("new_bill") }
                    )
                }
            } else {
                items(summary.recentBills, key = { it.id }) { bill ->
                    BillCard(
                        bill = bill,
                        strings = strings,
                        onToggleHandover = { checked -> onToggleHandover(bill.id, checked) },
                        onEdit = { editingBill = bill },
                        onDelete = { deletingBill = bill }
                    )
                }
            }

            // Developer Footer
            item {
                DeveloperFooter()
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeroCard(
    summary: DashboardSummary,
    strings: AppStrings
) {
    val (curYear, curMonth) = DateUtils.currentYearMonth()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NavyDeep,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(NavyDeep, NavyPrimary)))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_dashboard_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.35f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.todayTotalCollection,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    StatusBadge(
                        label = DateUtils.monthYearLabel(curYear, curMonth, strings.isBn),
                        backgroundColor = Color.White.copy(alpha = 0.16f),
                        contentColor = LightBlueBright
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = DateUtils.formatCurrency(summary.todayTotal, strings.isBn),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.monthTotalCollection,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = DateUtils.formatCurrency(summary.monthTotal, strings.isBn),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = LightBlueBright
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.monthBillsCount,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "${if (strings.isBn) DateUtils.toBengaliDigits("${summary.monthCount}") else summary.monthCount} ${strings.billsUnit}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("quick_action_$label"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReminderPreviewCard(
    reminder: ReminderEntity,
    strings: AppStrings
) {
    val isToday = reminder.reminderDate == DateUtils.todayIso()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isToday) StatusAmberSoft.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isToday) StatusAmber.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(
                        label = reminder.customerId,
                        backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = reminder.customerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${reminder.customerAddress} • ${strings.t("আদায়ের তারিখ", "Due")}: ${DateUtils.formatShortDate(reminder.nextCollectionDate, strings.isBn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = DateUtils.formatCurrency(reminder.amount, strings.isBn),
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSansFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
                StatusBadge(
                    label = if (isToday) strings.t("আজ রিমাইন্ডার", "Today")
                    else DateUtils.formatShortDate(reminder.reminderDate, strings.isBn),
                    backgroundColor = if (isToday) StatusAmberSoft else StatusEmeraldSoft,
                    contentColor = if (isToday) StatusAmberDark else StatusEmeraldDark
                )
            }
        }
    }
}
