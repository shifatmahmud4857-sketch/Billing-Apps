package com.example

import com.example.data.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderDateTest {

    @Test
    fun dec21_2026_schedules_jan20_2027() {
        val res = DateUtils.computeNextCollectionAndReminder("2026-12-21")
        assertEquals("2027-01-21", res.nextCollectionDateIso)
        assertEquals("2027-01-20", res.reminderDateIso)
    }

    @Test
    fun jan10_2027_schedules_feb09_2027() {
        val res = DateUtils.computeNextCollectionAndReminder("2027-01-10")
        assertEquals("2027-02-10", res.nextCollectionDateIso)
        assertEquals("2027-02-09", res.reminderDateIso)
    }

    @Test
    fun mar05_2027_schedules_apr04_2027() {
        val res = DateUtils.computeNextCollectionAndReminder("2027-03-05")
        assertEquals("2027-04-05", res.nextCollectionDateIso)
        assertEquals("2027-04-04", res.reminderDateIso)
    }

    @Test
    fun month_navigation_wraps_across_years() {
        assertEquals(2026 to 12, DateUtils.previousMonth(2027, 1))
        assertEquals(2027 to 1, DateUtils.nextMonth(2026, 12))
    }

    @Test
    fun customer_id_normalization_adds_prefix() {
        assertEquals("DI-001", DateUtils.normalizeCustomerId("001"))
        assertEquals("DI-002", DateUtils.normalizeCustomerId("di-002"))
    }
}
