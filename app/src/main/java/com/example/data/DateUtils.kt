package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DateParts(val year: Int, val month: Int, val day: Int)

data class ReminderScheduleDates(
    val nextCollectionDateIso: String,
    val reminderDateIso: String
)

object DateUtils {
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFormat get() = SimpleDateFormat("hh:mm a", Locale.US)
    private val displayEnFormat get() = SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH)
    private val shortEnFormat get() = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    private val dayNameEnFormat get() = SimpleDateFormat("EEE", Locale.ENGLISH)

    private val monthNamesEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val monthNamesBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun todayIso(): String = isoFormat.format(Date())

    fun nowTimeFormatted(): String = timeFormat.format(Date())

    fun formatMillisDate(millis: Long): String = isoFormat.format(Date(millis))

    fun formatMillisTime(millis: Long): String = timeFormat.format(Date(millis))

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun parseIso(dateIso: String): DateParts {
        val parts = dateIso.split("-")
        return if (parts.size == 3) {
            DateParts(
                year = parts[0].toIntOrNull() ?: currentYearMonth().first,
                month = (parts[1].toIntOrNull() ?: currentYearMonth().second).coerceIn(1, 12),
                day = (parts[2].toIntOrNull() ?: 1).coerceIn(1, 31)
            )
        } else {
            val cal = Calendar.getInstance()
            DateParts(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }

    fun toIso(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun toCalendar(dateIso: String, hour: Int = 9, minute: Int = 0): Calendar {
        val parts = parseIso(dateIso)
        return Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, parts.year)
            set(Calendar.MONTH, parts.month - 1)
            set(Calendar.DAY_OF_MONTH, parts.day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    /**
     * Rule:
     * Collected 21 Dec 2026 -> Next Collection 21 Jan 2027 -> Reminder 20 Jan 2027
     * Collected 10 Jan 2027 -> Next Collection 10 Feb 2027 -> Reminder 9 Feb 2027
     * Collected 5 Mar 2027 -> Next Collection 5 Apr 2027 -> Reminder 4 Apr 2027
     */
    fun computeNextCollectionAndReminder(collectionDateIso: String): ReminderScheduleDates {
        val cal = toCalendar(collectionDateIso, 9, 0)
        cal.add(Calendar.MONTH, 1)
        val nextCollectionIso = isoFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_MONTH, -1)
        val reminderIso = isoFormat.format(cal.time)
        return ReminderScheduleDates(
            nextCollectionDateIso = nextCollectionIso,
            reminderDateIso = reminderIso
        )
    }

    fun computeScheduledMillis(reminderDateIso: String, hour: Int, minute: Int): Long {
        return toCalendar(reminderDateIso, hour, minute).timeInMillis
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun monthName(month: Int, isBn: Boolean): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (isBn) monthNamesBn[idx] else monthNamesEn[idx]
    }

    fun monthYearLabel(year: Int, month: Int, isBn: Boolean): String {
        val y = if (isBn) toBengaliDigits(year.toString()) else year.toString()
        return "${monthName(month, isBn)} $y"
    }

    fun formatDisplayDate(dateIso: String, isBn: Boolean = false): String {
        val parts = parseIso(dateIso)
        return if (isBn) {
            "${toBengaliDigits(parts.day.toString())} ${monthName(parts.month, true)} ${toBengaliDigits(parts.year.toString())}"
        } else {
            val cal = toCalendar(dateIso)
            displayEnFormat.format(cal.time)
        }
    }

    fun formatDisplayDateEn(dateIso: String): String {
        val cal = toCalendar(dateIso)
        return displayEnFormat.format(cal.time)
    }

    fun formatShortDate(dateIso: String, isBn: Boolean): String {
        val parts = parseIso(dateIso)
        return if (isBn) {
            "${toBengaliDigits(parts.day.toString())} ${monthName(parts.month, true).take(4)} ${toBengaliDigits(parts.year.toString())}"
        } else {
            shortEnFormat.format(toCalendar(dateIso).time)
        }
    }

    fun shortDayName(dateIso: String): String {
        return dayNameEnFormat.format(toCalendar(dateIso).time)
    }

    fun previousMonth(year: Int, month: Int): Pair<Int, Int> {
        return if (month <= 1) (year - 1) to 12 else year to (month - 1)
    }

    fun nextMonth(year: Int, month: Int): Pair<Int, Int> {
        return if (month >= 12) (year + 1) to 1 else year to (month + 1)
    }

    fun formatTime12Hour(hour: Int, minute: Int): String {
        val amPm = if (hour >= 12) "PM" else "AM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
    }

    fun normalizeCustomerId(rawInput: String): String {
        val trimmed = rawInput.trim().uppercase(Locale.US)
        val withoutPrefix = if (trimmed.startsWith(AppConstants.CUSTOMER_ID_PREFIX)) {
            trimmed.removePrefix(AppConstants.CUSTOMER_ID_PREFIX)
        } else {
            trimmed
        }
        val digitsOnly = withoutPrefix.filter { it.isLetterOrDigit() }
        return if (digitsOnly.isEmpty()) "" else "${AppConstants.CUSTOMER_ID_PREFIX}$digitsOnly"
    }

    fun extractCustomerIdSuffix(fullId: String): String {
        return fullId.removePrefix(AppConstants.CUSTOMER_ID_PREFIX)
    }

    fun formatCurrency(amount: Int, isBn: Boolean = false): String {
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
        return if (isBn) "${toBengaliDigits(formatted)} ৳" else "৳ $formatted"
    }

    fun formatCurrencyPlain(amount: Int): String {
        return "$amount Tk"
    }

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
