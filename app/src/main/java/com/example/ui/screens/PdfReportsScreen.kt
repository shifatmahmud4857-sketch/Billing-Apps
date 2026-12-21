package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.DateUtils
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.strings.AppStrings
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusAmberDark
import com.example.ui.theme.StatusEmeraldDark
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PdfReportsScreen(
    bills: List<BillEntity>,
    strings: AppStrings,
    onGeneratePdf: suspend (title: String, subtitle: String, bills: List<BillEntity>, fileName: String) -> File,
    onSavePdfToUri: (File, android.net.Uri) -> Unit,
    onSharePdf: (File) -> Unit
) {
    val scope = rememberCoroutineScope()

    var selectedDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val (initYear, initMonth) = remember { DateUtils.currentYearMonth() }
    var selectedYear by remember { mutableIntStateOf(initYear) }
    var selectedMonth by remember { mutableIntStateOf(initMonth) }

    var pendingFileToSave by remember { mutableStateOf<File?>(null) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val file = pendingFileToSave
        if (uri != null && file != null) {
            onSavePdfToUri(file, uri)
        }
        pendingFileToSave = null
    }

    val dailyBills = remember(bills, selectedDate) {
        bills.filter { it.collectionDate == selectedDate }
    }
    val monthlyBills = remember(bills, selectedYear, selectedMonth) {
        bills.filter { it.year == selectedYear && it.month == selectedMonth }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDateIso = selectedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selectedDate = it }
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
            // Daily PDF Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.dailyPdf,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.selectDate}: ${DateUtils.formatDisplayDate(selectedDate, strings.isBn)}")
                    }

                    PdfStatsStrip(bills = dailyBills, strings = strings)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val fileName = "BillCollect_Daily_$selectedDate.pdf"
                                    val file = onGeneratePdf(
                                        "Daily Collection Report",
                                        "Date: ${DateUtils.formatDisplayDateEn(selectedDate)}",
                                        dailyBills,
                                        fileName
                                    )
                                    pendingFileToSave = file
                                    createPdfLauncher.launch(fileName)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_daily_pdf_button")
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.savePdf)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val fileName = "BillCollect_Daily_$selectedDate.pdf"
                                    val file = onGeneratePdf(
                                        "Daily Collection Report",
                                        "Date: ${DateUtils.formatDisplayDateEn(selectedDate)}",
                                        dailyBills,
                                        fileName
                                    )
                                    onSharePdf(file)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_daily_pdf_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.sharePdf)
                        }
                    }
                }
            }

            // Monthly PDF Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.monthlyPdf,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val (py, pm) = DateUtils.previousMonth(selectedYear, selectedMonth)
                            selectedYear = py; selectedMonth = pm
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth)
                        }
                        Text(
                            text = DateUtils.monthYearLabel(selectedYear, selectedMonth, strings.isBn),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = {
                            val (ny, nm) = DateUtils.nextMonth(selectedYear, selectedMonth)
                            selectedYear = ny; selectedMonth = nm
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth)
                        }
                    }

                    PdfStatsStrip(bills = monthlyBills, strings = strings)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val fileName = "BillCollect_Monthly_${selectedYear}_${String.format("%02d", selectedMonth)}.pdf"
                                    val file = onGeneratePdf(
                                        "Monthly Collection Report",
                                        "Month: ${DateUtils.monthYearLabel(selectedYear, selectedMonth, false)}",
                                        monthlyBills,
                                        fileName
                                    )
                                    pendingFileToSave = file
                                    createPdfLauncher.launch(fileName)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_monthly_pdf_button")
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.savePdf)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val fileName = "BillCollect_Monthly_${selectedYear}_${String.format("%02d", selectedMonth)}.pdf"
                                    val file = onGeneratePdf(
                                        "Monthly Collection Report",
                                        "Month: ${DateUtils.monthYearLabel(selectedYear, selectedMonth, false)}",
                                        monthlyBills,
                                        fileName
                                    )
                                    onSharePdf(file)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_monthly_pdf_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.sharePdf)
                        }
                    }
                }
            }

            DeveloperFooter()
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PdfStatsStrip(bills: List<BillEntity>, strings: AppStrings) {
    val total = bills.sumOf { it.currentBillAmount }
    val handedOver = bills.filter { it.officeHandover }.sumOf { it.currentBillAmount }
    val outstanding = total - handedOver

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(strings.totalCollectedLabel, style = MaterialTheme.typography.labelSmall)
                Text(
                    DateUtils.formatCurrency(total, strings.isBn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.handedOverTotalLabel, style = MaterialTheme.typography.labelSmall)
                Text(
                    DateUtils.formatCurrency(handedOver, strings.isBn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = StatusEmeraldDark
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(strings.outstandingHandoverLabel, style = MaterialTheme.typography.labelSmall)
                Text(
                    DateUtils.formatCurrency(outstanding, strings.isBn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = StatusAmberDark
                )
            }
        }
    }
}
