package com.example.data

object AppConstants {
    const val APP_NAME = "Bill Collect"
    const val CUSTOMER_ID_PREFIX = "DI-"

    const val DEVELOPER_LINE_1 = "Developer By Shifat Mahmud"
    const val DEVELOPER_LINE_2 = "Banskhali, Chittagong, Bangladesh"
    const val DEVELOPER_CONTACT = "Contact: 01859214857"
    const val DEVELOPER_PHONE = "01859214857"

    val ADDRESS_LIST = listOf(
        "চিন্নি পুকুর",
        "মিয়ার বাজার",
        "পাইরাং",
        "বণিক পাড়া / লস্কর পাড়া",
        "নেয়াজর পাড়া",
        "চুম্মা পাড়া",
        "নোয়া পাড়া",
        "ফকিরা মুড়া / বালুর চর",
        "বাহার উল্লাহ"
    )

    val BILL_AMOUNTS = listOf(
        500, 600, 700, 800, 900, 1000, 1100, 1200, 1300, 1400, 1500
    )

    val AUTO_LOCK_PRESETS = listOf(10, 15, 30, 60)

    const val REMINDER_CHANNEL_ID = "bill_collect_reminders"
    const val REMINDER_CHANNEL_NAME = "Bill Collect Reminders"
}
