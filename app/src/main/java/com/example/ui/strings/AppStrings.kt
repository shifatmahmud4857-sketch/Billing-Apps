package com.example.ui.strings

data class AppStrings(
    val isBn: Boolean
) {
    fun t(bn: String, en: String): String = if (isBn) bn else en

    // Navigation & Menu
    val appName = "Bill Collect"
    val menuDashboard get() = t("ড্যাশবোর্ড", "Dashboard")
    val menuNewBill get() = t("নতুন বিল", "New Bill")
    val menuAllBills get() = t("সকল বিল", "All Bills")
    val menuDailyReport get() = t("দৈনিক হিসাব", "Daily Report")
    val menuMonthlyReport get() = t("মাসিক হিসাব", "Monthly Report")
    val menuCustomerHistory get() = t("গ্রাহকের ইতিহাস", "Customer History")
    val menuYearlyHistory get() = t("বার্ষিক হিসাব", "Yearly History")
    val menuOfficeHandover get() = t("অফিসে জমা", "Office Handover")
    val menuPdfReports get() = t("PDF রিপোর্ট", "PDF Reports")
    val menuSettings get() = t("সেটিংস", "Settings")
    val menuAuditHistory get() = t("এডিট/ডিলিট ইতিহাস", "Audit History")

    // Dashboard KPIs
    val todayTotalCollection get() = t("আজকের মোট বিল আদায়", "Today's Collection")
    val monthTotalCollection get() = t("চলতি মাসের মোট আদায়", "This Month Total")
    val todayCustomersCount get() = t("আজকের গ্রাহক", "Today's Customers")
    val monthBillsCount get() = t("চলতি মাসের বিল", "Month Bills")
    val officeHandedOver get() = t("অফিসে জমা হয়েছে", "Handed Over to Office")
    val officePending get() = t("অফিসে জমা বাকি", "Pending Handover")
    val totalCustomers get() = t("মোট গ্রাহক", "Total Customers")
    val nextReminders get() = t("পরবর্তী বিল রিমাইন্ডার", "Upcoming Reminders")
    val recentCollections get() = t("সাম্প্রতিক বিল আদায়", "Recent Collections")
    val quickActions get() = t("দ্রুত মেনু", "Quick Menu")
    val viewAll get() = t("সব দেখুন", "View All")
    val noDataYet get() = t("এখনও কোনো বিল এন্ট্রি করা হয়নি", "No bills collected yet")
    val noDataHint get() = t("নতুন বিল যোগ করতে নিচের + বাটনে ট্যাপ করুন", "Tap + New Bill to record your first collection")

    // New Bill Form
    val customerIdLabel get() = t("Customer ID (শুধু সংখ্যা)", "Customer ID (digits only)")
    val customerNameLabel get() = t("গ্রাহকের নাম", "Customer Name")
    val customerAddressLabel get() = t("গ্রাহকের ঠিকানা", "Customer Address")
    val previousBillAmountLabel get() = t("আগের বিলের পরিমাণ (টাকা)", "Previous Bill Amount (Tk)")
    val currentBillAmountLabel get() = t("বর্তমান বিলের পরিমাণ", "Current Bill Amount")
    val customAmountOption get() = t("Custom Amount (নিজের মতো লিখুন)", "Custom Amount")
    val customAmountLabel get() = t("টাকার পরিমাণ লিখুন", "Enter Amount (Tk)")
    val previousPaymentStatusLabel get() = t("আগের পেমেন্ট হয়েছে কি?", "Previous Payment Status")
    val yesPaid get() = t("হ্যাঁ", "Yes")
    val noUnpaid get() = t("না", "No")
    val collectionDateLabel get() = t("বিল আদায়ের তারিখ", "Bill Collection Date")
    val collectionTimeLabel get() = t("বিল আদায়ের সময়", "Bill Collection Time")
    val saveBillButton get() = t("বিল সংরক্ষণ করুন", "Save Bill")
    val existingCustomerFound get() = t("আগের গ্রাহকের তথ্য স্বয়ংক্রিয়ভাবে পূরণ হয়েছে", "Existing customer auto-filled")
    val newCustomerBadge get() = t("নতুন গ্রাহক", "New Customer")
    val nextReminderPreview get() = t("পরবর্তী রিমাইন্ডার", "Next Reminder")
    val billSavedSuccess get() = t("বিল সফলভাবে সংরক্ষণ হয়েছে!", "Bill saved successfully!")
    val nextCollectionLabel get() = t("পরবর্তী আদায়ের তারিখ", "Next Collection Date")

    // Duplicate Alert
    val duplicateTitle get() = t("সতর্কবার্তা!", "Duplicate Alert!")
    val duplicateMessage get() = t(
        "এই গ্রাহকের বিল ইতিমধ্যে এন্ট্রি করা হয়েছে।\nআপনি কি নিশ্চিতভাবে দ্বিতীয় এন্ট্রি করতে চান? এটি Duplicate হিসেবে চিহ্নিত হবে।",
        "A bill for this customer has already been entered this month.\nDo you want to continue? It will be marked as Duplicate."
    )
    val cancel get() = t("বাতিল", "Cancel")
    val continueAction get() = t("চালিয়ে যান", "Continue")
    val duplicateBadge get() = t("Duplicate", "Duplicate")

    // Status Badges
    val paidBadge get() = t("পরিশোধিত", "Paid")
    val unpaidBadge get() = t("অপরিশোধিত", "Unpaid")
    val handedOverBadge get() = t("জমা হয়েছে", "Handed Over")
    val pendingBadge get() = t("বাকি", "Pending")
    val billsUnit get() = t("টি বিল", "bills")
    val customersUnit get() = t("জন", "customers")

    // Daily & Closing Summary
    val selectDate get() = t("তারিখ নির্বাচন করুন", "Select Date")
    val dailyClosingSummary get() = t("দৈনিক ক্লোজিং সামারি", "Daily Closing Summary")
    val totalCollectedLabel get() = t("মোট আদায়", "Total Collected")
    val totalBillsLabel get() = t("মোট বিল এন্ট্রি", "Total Bills")
    val handedOverTotalLabel get() = t("অফিসে জমা টাকা", "Office Handover Total")
    val outstandingHandoverLabel get() = t("বাকি টাকা", "Outstanding Handover")
    val dailyTotalAccount get() = t("আজকের মোট হিসাব", "Daily Net Account")
    val noBillsOnDate get() = t("এই তারিখে কোনো বিল আদায় হয়নি", "No bills collected on this date")

    // Monthly Report
    val prevMonth get() = t("পূর্বের মাস", "Previous")
    val nextMonth get() = t("পরের মাস", "Next")
    val dailyBreakdown get() = t("প্রতিদিনের হিসাব", "Daily Breakdown")

    // Edit / Delete
    val editBill get() = t("বিল এডিট করুন", "Edit Bill")
    val updateBill get() = t("আপডেট করুন", "Update Bill")
    val deleteBill get() = t("বিল ডিলিট করুন", "Delete Bill")
    val deleteConfirmMessage get() = t(
        "আপনি কি নিশ্চিতভাবে এই বিলটি ডিলিট করতে চান? ডিলিট করা বিলের তথ্য Audit History-তে সংরক্ষিত থাকবে।",
        "Are you sure you want to delete this bill? Its snapshot will be preserved in Audit History."
    )
    val delete get() = t("ডিলিট", "Delete")
    val save get() = t("সংরক্ষণ", "Save")

    // Search
    val searchHint get() = t("Customer ID, নাম বা ঠিকানা খুঁজুন...", "Search ID, name or address...")
    val allFilter get() = t("সব", "All")
    val allYears get() = t("সকল বছর", "All Years")
    val allMonths get() = t("সকল মাস", "All Months")
    val allAddresses get() = t("সকল এলাকা", "All Areas")

    // PDF / Export / Backup
    val dailyPdf get() = t("দৈনিক PDF রিপোর্ট", "Daily PDF Report")
    val monthlyPdf get() = t("মাসিক PDF রিপোর্ট", "Monthly PDF Report")
    val savePdf get() = t("PDF সেভ করুন", "Save PDF")
    val sharePdf get() = t("PDF শেয়ার করুন", "Share PDF")
    val exportBackup get() = t("JSON ব্যাকআপ নিন", "Export JSON Backup")
    val restoreBackup get() = t("ব্যাকআপ রিস্টোর করুন", "Restore Backup")
    val exportCsv get() = t("CSV/Excel এক্সপোর্ট", "Export CSV / Excel")

    // Lock Screen
    val lockScreenTitle get() = t("Bill Collect লক করা আছে", "Bill Collect is Locked")
    val enterPinPrompt get() = t("অ্যাপে প্রবেশ করতে PIN লিখুন", "Enter your PIN to unlock")
    val wrongPinError get() = t("ভুল PIN! আবার চেষ্টা করুন", "Incorrect PIN. Try again.")
    val unlockWithFingerprint get() = t("ফিঙ্গারপ্রিন্ট দিয়ে খুলুন", "Unlock with Fingerprint")
    val unlockButton get() = t("আনলক", "Unlock")

    // Settings
    val languageSetting get() = t("অ্যাপের ভাষা", "App Language")
    val darkModeSetting get() = t("ডার্ক মোড", "Dark Mode")
    val securitySection get() = t("নিরাপত্তা ও অ্যাপ লক", "Security & App Lock")
    val enableAppLock get() = t("PIN অ্যাপ লক চালু করুন", "Enable PIN App Lock")
    val setOrChangePin get() = t("PIN সেট / পরিবর্তন করুন", "Set / Change PIN")
    val enableFingerprint get() = t("ফিঙ্গারপ্রিন্ট লক", "Fingerprint Lock")
    val fingerprintUnavailable get() = t("এই ফোনে ফিঙ্গারপ্রিন্ট সাপোর্ট নেই", "Fingerprint not available on this device")
    val autoLockTimer get() = t("অটো লক সময়", "Auto Lock Timer")
    val lockOnBackground get() = t("ব্যাকগ্রাউন্ডে গেলে লক করুন", "Lock on Background")
    val reminderSection get() = t("বিল রিমাইন্ডার নোটিফিকেশন", "Bill Reminder Notifications")
    val enableReminders get() = t("রিমাইন্ডার চালু রাখুন", "Enable Reminders")
    val reminderTimeLabel get() = t("নোটিফিকেশনের সময়", "Notification Time")
    val testNotification get() = t("টেস্ট নোটিফিকেশন পাঠান", "Send Test Notification")
    val notificationPermissionNeeded get() = t("নোটিফিকেশন পারমিশন দিন", "Allow Notification Permission")
    val dataSection get() = t("ডাটাবেস, ব্যাকআপ ও এক্সপোর্ট", "Database, Backup & Export")
    val customMinutesLabel get() = t("কাস্টম মিনিট", "Custom Minutes")
}
