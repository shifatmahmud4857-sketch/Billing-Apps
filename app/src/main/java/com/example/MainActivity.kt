package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppConstants
import com.example.ui.screens.AllBillsScreen
import com.example.ui.screens.AuditHistoryScreen
import com.example.ui.screens.CustomerHistoryScreen
import com.example.ui.screens.DailyReportScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.NewBillScreen
import com.example.ui.screens.OfficeHandoverScreen
import com.example.ui.screens.PdfReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.YearlyHistoryScreen
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BillCollectTheme
import com.example.ui.theme.LightBlueBright
import com.example.ui.theme.NavyDeep
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private data class MenuDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
            val isLockCheckDone by viewModel.isLockCheckDone.collectAsStateWithLifecycle()
            val strings = remember(settings.language) { AppStrings(isBn = settings.isBn) }

            BillCollectTheme(darkTheme = settings.darkMode) {
                if (!isLockCheckDone) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NavyDeep)
                    )
                } else if (isLocked) {
                    LockScreen(
                        strings = strings,
                        fingerprintEnabled = settings.fingerprintEnabled,
                        onVerifyPin = { pin -> viewModel.verifyPinAndUnlock(pin) },
                        onFingerprintUnlocked = { viewModel.unlockViaBiometric() }
                    )
                } else {
                    BillCollectMainShell(
                        viewModel = viewModel,
                        strings = strings
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillCollectMainShell(
    viewModel: MainViewModel,
    strings: AppStrings
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "dashboard"

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bills by viewModel.allBills.collectAsStateWithLifecycle()
    val customers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val auditLogs by viewModel.allAuditLogs.collectAsStateWithLifecycle()
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // All 10 Main Menu items requested by the user
    val mainMenuItems = remember(strings) {
        listOf(
            MenuDestination("dashboard", strings.menuDashboard, Icons.Rounded.Dashboard),
            MenuDestination("new_bill", strings.menuNewBill, Icons.Rounded.AddCircle),
            MenuDestination("all_bills", strings.menuAllBills, Icons.Rounded.ReceiptLong),
            MenuDestination("daily_report", strings.menuDailyReport, Icons.Rounded.Assessment),
            MenuDestination("monthly_report", strings.menuMonthlyReport, Icons.Rounded.CalendarMonth),
            MenuDestination("customer_history", strings.menuCustomerHistory, Icons.Rounded.History),
            MenuDestination("yearly_history", strings.menuYearlyHistory, Icons.Rounded.DateRange),
            MenuDestination("office_handover", strings.menuOfficeHandover, Icons.Rounded.AccountBalanceWallet),
            MenuDestination("pdf_reports", strings.menuPdfReports, Icons.Rounded.PictureAsPdf),
            MenuDestination("settings", strings.menuSettings, Icons.Rounded.Settings)
        )
    }

    val bottomNavItems = remember(strings) {
        listOf(
            MenuDestination("dashboard", strings.menuDashboard, Icons.Rounded.Dashboard),
            MenuDestination("all_bills", strings.menuAllBills, Icons.Rounded.ReceiptLong),
            MenuDestination("daily_report", strings.menuDailyReport, Icons.Rounded.Assessment),
            MenuDestination("office_handover", strings.menuOfficeHandover, Icons.Rounded.AccountBalanceWallet),
            MenuDestination("settings", strings.menuSettings, Icons.Rounded.Settings)
        )
    }

    fun navigateTo(route: String) {
        scope.launch { drawerState.close() }
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo("dashboard") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val topBarTitle = when (currentRoute) {
        "dashboard" -> strings.appName
        "new_bill" -> strings.menuNewBill
        "all_bills" -> strings.menuAllBills
        "daily_report" -> strings.menuDailyReport
        "monthly_report" -> strings.menuMonthlyReport
        "customer_history" -> strings.menuCustomerHistory
        "yearly_history" -> strings.menuYearlyHistory
        "office_handover" -> strings.menuOfficeHandover
        "pdf_reports" -> strings.menuPdfReports
        "settings" -> strings.menuSettings
        "audit_history" -> strings.menuAuditHistory
        else -> strings.appName
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                // Drawer Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDeep)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = strings.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppConstants.APP_NAME,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = strings.t("WiFi/ISP বিল ম্যানেজার", "WiFi/ISP Bill Manager"),
                                style = MaterialTheme.typography.bodySmall,
                                color = LightBlueBright
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp)
                ) {
                    mainMenuItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            selected = currentRoute == item.route,
                            onClick = { navigateTo(item.route) },
                            modifier = Modifier
                                .padding(NavigationDrawerItemDefaults.ItemPadding)
                                .testTag("drawer_${item.route}")
                        )
                    }
                }

                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = AppConstants.DEVELOPER_LINE_1,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = AppConstants.DEVELOPER_LINE_2,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = AppConstants.DEVELOPER_CONTACT,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavyDeep,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        if (currentRoute == "audit_history") {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("open_menu_drawer_button")
                            ) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Open Menu")
                            }
                        }
                    },
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    actions = {
                        // Instant Language Toggle (BN <-> EN)
                        IconButton(
                            onClick = {
                                viewModel.setLanguage(if (settings.isBn) "en" else "bn")
                            },
                            modifier = Modifier.testTag("top_language_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = strings.languageSetting,
                                tint = LightBlueBright
                            )
                        }
                        // Quick Lock icon when App Lock enabled
                        if (settings.appLockEnabled && settings.hasPinSet) {
                            IconButton(
                                onClick = { viewModel.lockNow() },
                                modifier = Modifier.testTag("top_lock_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Lock App"
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (currentRoute != "new_bill" && currentRoute != "audit_history") {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTo(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("bottom_nav_${item.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == "dashboard" || currentRoute == "all_bills") {
                    ExtendedFloatingActionButton(
                        onClick = { navigateTo("new_bill") },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(strings.menuNewBill) },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_new_bill")
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable("dashboard") {
                    DashboardScreen(
                        summary = summary,
                        strings = strings,
                        onNavigate = ::navigateTo,
                        onToggleHandover = viewModel::toggleOfficeHandover,
                        onUpdateBill = viewModel::updateBill,
                        onDeleteBill = viewModel::deleteBill
                    )
                }
                composable("new_bill") {
                    NewBillScreen(
                        strings = strings,
                        onLookupCustomer = viewModel::lookupCustomer,
                        onCheckDuplicate = viewModel::hasBillInSameMonth,
                        onSaveBill = { id, name, addr, prevAmt, curAmt, prevPaid, date, time, isDup, done ->
                            viewModel.saveNewBill(
                                customerId = id,
                                customerName = name,
                                customerAddress = addr,
                                previousBillAmount = prevAmt,
                                currentBillAmount = curAmt,
                                previousPaymentPaid = prevPaid,
                                collectionDate = date,
                                collectionTime = time,
                                isDuplicate = isDup,
                                onComplete = { done() }
                            )
                        },
                        onNavigateBackToDashboard = { navigateTo("dashboard") }
                    )
                }
                composable("all_bills") {
                    AllBillsScreen(
                        bills = bills,
                        strings = strings,
                        onToggleHandover = viewModel::toggleOfficeHandover,
                        onUpdateBill = viewModel::updateBill,
                        onDeleteBill = viewModel::deleteBill,
                        onOpenAuditHistory = { navController.navigate("audit_history") },
                        onAddNewBill = { navigateTo("new_bill") }
                    )
                }
                composable("daily_report") {
                    DailyReportScreen(
                        bills = bills,
                        strings = strings,
                        onToggleHandover = viewModel::toggleOfficeHandover,
                        onUpdateBill = viewModel::updateBill,
                        onDeleteBill = viewModel::deleteBill,
                        onOpenPdfReports = { navigateTo("pdf_reports") }
                    )
                }
                composable("monthly_report") {
                    MonthlyReportScreen(
                        bills = bills,
                        strings = strings
                    )
                }
                composable("customer_history") {
                    CustomerHistoryScreen(
                        customers = customers,
                        bills = bills,
                        strings = strings,
                        onToggleHandover = viewModel::toggleOfficeHandover
                    )
                }
                composable("yearly_history") {
                    YearlyHistoryScreen(
                        bills = bills,
                        strings = strings,
                        onToggleHandover = viewModel::toggleOfficeHandover
                    )
                }
                composable("office_handover") {
                    OfficeHandoverScreen(
                        bills = bills,
                        strings = strings,
                        onToggleHandover = viewModel::toggleOfficeHandover
                    )
                }
                composable("pdf_reports") {
                    PdfReportsScreen(
                        bills = bills,
                        strings = strings,
                        onGeneratePdf = viewModel::generatePdfFile,
                        onSavePdfToUri = viewModel::savePdfFileToUri,
                        onSharePdf = viewModel::sharePdfFile
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        strings = strings,
                        onSetLanguage = viewModel::setLanguage,
                        onSetDarkMode = viewModel::setDarkMode,
                        onSetAppLockEnabled = viewModel::setAppLockEnabled,
                        onSetPin = viewModel::setPin,
                        onSetFingerprintEnabled = viewModel::setFingerprintEnabled,
                        onSetAutoLockMinutes = viewModel::setAutoLockMinutes,
                        onSetLockOnBackground = viewModel::setLockOnBackground,
                        onSetRemindersEnabled = viewModel::setRemindersEnabled,
                        onSetReminderTime = viewModel::setReminderTime,
                        onTestNotification = viewModel::sendTestNotification,
                        onExportJsonBackup = viewModel::exportJsonBackupToUri,
                        onRestoreJsonBackup = viewModel::restoreJsonBackupFromUri,
                        onExportCsv = viewModel::exportCsvToUri,
                        onShareCsv = viewModel::shareCsv,
                        onOpenAuditHistory = { navController.navigate("audit_history") }
                    )
                }
                composable("audit_history") {
                    AuditHistoryScreen(
                        logs = auditLogs,
                        strings = strings
                    )
                }
            }
        }
    }
}
