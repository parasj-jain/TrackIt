package com.paras.trackit.core.managers

import com.paras.trackit.core.managers.FormatterManager.Companion.DEFAULT_DATE_PATTERN
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FormatterManagerTest {

    private val sharedPref: SharedPref = mockk(relaxed = true)
    private lateinit var formatterManager: FormatterManager

    @Before
    fun setUp() {
        FormatterManager.clearInstance()
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_TIMEZONE,
                TimeZone.getDefault().id
            )
        } returns TimeZone.getDefault().id
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_DATE_FORMAT,
                "dd/MM/yyyy"
            )
        } returns "dd/MM/yyyy"
        formatterManager = FormatterManager.getInstance(sharedPref)
    }

    @Test
    fun `formatDateRange returns when same current year and current month`() {
        val from = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 8)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val to = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 8)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val result = formatterManager.formatDateRange(from.timeInMillis, to.timeInMillis)
        assertEquals("1 - 19 September", result)
    }

    @Test
    fun `formatDateRange returns when same current year`() {
        val from = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val to = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 8)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val result = formatterManager.formatDateRange(from.timeInMillis, to.timeInMillis)
        assertEquals("1 August - 19 September", result)
    }

    @Test
    fun `formatDateRange returns when same current year, same month but not current month`() {
        val from = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val to = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val result = formatterManager.formatDateRange(from.timeInMillis, to.timeInMillis)
        assertEquals("1 - 19 August", result)
    }

    @Test
    fun `formatDateRange returns when same year but not current`() {
        val from = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2025)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val to = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2025)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val result = formatterManager.formatDateRange(from.timeInMillis, to.timeInMillis)
        assertEquals("1 - 19 August 2025", result)
    }

    @Test
    fun `formatDateRange returns when not same year`() {
        val from = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2025)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val to = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 7)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val result = formatterManager.formatDateRange(from.timeInMillis, to.timeInMillis)
        assertEquals("1 August 2025 - 19 August 2026", result)
    }

    @Test
    fun `formatMonthWithYear returns month name for current year timestamp`() {
        val currentCalendar = Calendar.getInstance()
        val currentYear = currentCalendar[Calendar.YEAR]

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 15)
        }

        val result = formatterManager.formatMonthWithYear(calendar.timeInMillis)
        assertEquals("January", result)
    }

    @Test
    fun `formatMonthWithYear returns month name and year for previous year timestamp`() {
        val currentCalendar = Calendar.getInstance()
        val previousYear = currentCalendar[Calendar.YEAR] - 1

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, previousYear)
            set(Calendar.MONTH, Calendar.MAY)
            set(Calendar.DAY_OF_MONTH, 20)
        }

        val result = formatterManager.formatMonthWithYear(calendar.timeInMillis)
        assertEquals("May, $previousYear", result)
    }

    @Test
    fun `formatMonthWithYear returns month name and year for previous year timestamp with short month name`() {
        val currentCalendar = Calendar.getInstance()
        val previousYear = currentCalendar[Calendar.YEAR] - 1

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, previousYear)
            set(Calendar.MONTH, Calendar.AUGUST)
            set(Calendar.DAY_OF_MONTH, 20)
        }

        val result = formatterManager.formatMonthWithYear(calendar.timeInMillis, shortName = true)
        assertEquals("Aug, $previousYear", result)
    }

    @Test
    fun `formatPercentage returns double formatted as percentage`() {
        val result = formatterManager.formatPercentage(12.3456)
        assertEquals("12.35%", result)
    }

    @Test
    fun `formatDateWithTime returns date with time string`() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.AUGUST)
            set(Calendar.DAY_OF_MONTH, 20)
        }

        val result = formatterManager.formatDateWithTime(calendar.timeInMillis)
        assertTrue(result.contains("20/08/2026 at"))
    }

    @Test
    fun `formatTime returns non-empty formatted time string`() {
        val calendar = Calendar.getInstance()
        val result = formatterManager.formatTime(calendar.timeInMillis)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `formatDate returns date with pattern 2`() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.AUGUST)
            set(Calendar.DAY_OF_MONTH, 11)
        }

        every {
            sharedPref.getString(SharedPrefConstants.KEY_DATE_FORMAT, DEFAULT_DATE_PATTERN)
        } returns "MM/dd/yyyy"

        val result = formatterManager.formatDate(calendar.timeInMillis)
        assertEquals("08/11/2026", result)
    }

    @Test
    fun `formatDate returns date with pattern 3`() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.AUGUST)
            set(Calendar.DAY_OF_MONTH, 11)
        }

        every {
            sharedPref.getString(SharedPrefConstants.KEY_DATE_FORMAT, DEFAULT_DATE_PATTERN)
        } returns "yyyy-MM-dd"

        val result = formatterManager.formatDate(calendar.timeInMillis)
        assertEquals("2026-08-11", result)
    }

    @Test
    fun `formatAmount returns positive amount`() {
        every {
            sharedPref.getString(SharedPrefConstants.KEY_CURRENCY, any())
        } returns "INR"

        val expected = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.getDefault())
            .apply { currency = java.util.Currency.getInstance("INR") }.format(1000.0)
        val result = formatterManager.formatAmount(1000.0)
        assertEquals(expected, result)
    }

    @Test
    fun `formatAmount falls back to US currency when currency code is invalid`() {
        val result = formatterManager.formatAmount(1000.0, "INVALID_CODE")
        assertTrue(result.contains("$") || result.contains("1,000.00"))
    }

    @Test
    fun `fetchAmountFromString returns amount in double`() {
        val result = formatterManager.fetchAmountFromString("$1000.0")
        assertEquals(1000.0, result, 0.0)
    }

    @Test
    fun `fetchAmountFromString returns 0 when no digits in string`() {
        val result = formatterManager.fetchAmountFromString("abc")
        assertEquals(0.0, result, 0.0)
    }
}
