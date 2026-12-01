package com.paras.trackit.core.managers

import androidx.annotation.VisibleForTesting
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.DefaultValues
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.SharedPrefConstants
import timber.log.Timber
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Currency
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class FormatterManager private constructor(
    private val sharedPref: SharedPref
) {

    companion object {

        const val DEFAULT_DATE_PATTERN = "dd/MM/yyyy"
        const val DEFAULT_TIME_PATTERN = "hh:mm a"
        const val MONTH_THREE_PREFIX_PATTERN = "MMM"
        const val MONTH_FULL_NAME_PATTERN = "MMMM"
        const val DEFAULT_PERCENTAGE_PATTERN = "%.2f%%"

        @Volatile
        private var instance: FormatterManager? = null

        fun getInstance(sharedPref: SharedPref): FormatterManager {
            return instance ?: synchronized(this) {
                instance ?: FormatterManager(sharedPref).also {
                    Timber.d("FormatterManager initialized")
                    instance = it
                }
            }
        }

        @VisibleForTesting
        fun clearInstance() {
            instance = null
        }
    }

    fun formatDateRange(fromTimestamp: Long, toTimestamp: Long): String {
        return try {
            val timeZone =
                sharedPref.getString(SharedPrefConstants.KEY_TIMEZONE, TimeZone.getDefault().id)
                    ?: TimeZone.getDefault().id
            val tz = TimeZone.getTimeZone(timeZone)

            val fromCal = Calendar.getInstance(tz).apply {
                timeInMillis = fromTimestamp
            }
            val toCal = Calendar.getInstance(tz).apply {
                timeInMillis = toTimestamp
            }

            val monthFormat = SimpleDateFormat(MONTH_FULL_NAME_PATTERN, Locale.getDefault()).apply {
                this.timeZone = tz
            }

            val fromDay = fromCal[Calendar.DAY_OF_MONTH]
            val toDay = toCal[Calendar.DAY_OF_MONTH]
            val fromMonth = monthFormat.format(fromCal.time)
            val toMonth = monthFormat.format(toCal.time)
            val fromYear = fromCal[Calendar.YEAR]
            val toYear = toCal[Calendar.YEAR]

            if (fromYear == toYear) {
                if (fromCal[Calendar.MONTH] == toCal[Calendar.MONTH]) {
                    "$fromDay - $toDay $fromMonth${
                        " $fromYear".takeIf {
                            fromYear != Calendar.getInstance().get(
                                Calendar.YEAR
                            )
                        } ?: EMPTY
                    }"
                } else {
                    "$fromDay $fromMonth - $toDay $toMonth${
                        " $fromYear".takeIf {
                            fromYear != Calendar.getInstance().get(
                                Calendar.YEAR
                            )
                        } ?: EMPTY
                    }"
                }
            } else {
                "$fromDay $fromMonth $fromYear - $toDay $toMonth $toYear"
            }
        } catch (e: Exception) {
            Timber.e(e, "Error formatting date range: from=%d, to=%d", fromTimestamp, toTimestamp)
            EMPTY
        }
    }

    fun formatMonthWithYear(timestamp: Long, shortName: Boolean = false): String {
        return try {
            val timeZone =
                sharedPref.getString(SharedPrefConstants.KEY_TIMEZONE, TimeZone.getDefault().id)
                    ?: TimeZone.getDefault().id
            val tz = TimeZone.getTimeZone(timeZone)

            val targetCalendar = Calendar.getInstance(tz).apply {
                timeInMillis = timestamp
            }
            val currentCalendar = Calendar.getInstance(tz)

            val monthFormat =
                SimpleDateFormat(MONTH_THREE_PREFIX_PATTERN.takeIf { shortName }
                    ?: MONTH_FULL_NAME_PATTERN, Locale.getDefault()).apply {
                    this.timeZone = tz
                }
            val monthName = monthFormat.format(Date(timestamp))

            val targetYear = targetCalendar[Calendar.YEAR]
            val currentYear = currentCalendar[Calendar.YEAR]

            if (targetYear < currentYear) {
                "$monthName, $targetYear"
            } else {
                monthName
            }
        } catch (e: Exception) {
            Timber.e(
                e,
                "Error formatting month with year: timestamp=%d, shortName=%b",
                timestamp,
                shortName
            )
            EMPTY
        }
    }

    fun formatDateWithTime(timestamp: Long, datePattern: String? = null): String {
        return try {
            val dateStr = formatDate(timestamp, datePattern)
            if (dateStr.isEmpty()) return EMPTY

            val timeStr = formatTime(timestamp)
            if (timeStr.isEmpty()) return dateStr

            "$dateStr at $timeStr"
        } catch (e: Exception) {
            Timber.e(
                e,
                "Error formatting date with time: timestamp=%d, datePattern=%s",
                timestamp,
                datePattern
            )
            EMPTY
        }
    }

    fun formatTime(timestamp: Long): String {
        return try {
            val timeZone =
                sharedPref.getString(SharedPrefConstants.KEY_TIMEZONE, TimeZone.getDefault().id)
                    ?: TimeZone.getDefault().id

            val timeFormat = SimpleDateFormat(DEFAULT_TIME_PATTERN, Locale.getDefault()).apply {
                this.timeZone = TimeZone.getTimeZone(timeZone)
            }
            timeFormat.format(Date(timestamp))
        } catch (e: Exception) {
            Timber.e(e, "Error formatting time: timestamp=%d", timestamp)
            EMPTY
        }
    }

    fun formatDate(timestamp: Long, datePattern: String? = null): String {
        val pattern = datePattern ?: (sharedPref.getString(
            SharedPrefConstants.KEY_DATE_FORMAT,
            DEFAULT_DATE_PATTERN
        ) ?: DEFAULT_DATE_PATTERN)
        val timeZone =
            sharedPref.getString(SharedPrefConstants.KEY_TIMEZONE, TimeZone.getDefault().id)
                ?: TimeZone.getDefault().id
        return try {
            val sdf = SimpleDateFormat(pattern, Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone(timeZone)
            val date = Date(timestamp)
            sdf.format(date)
        } catch (e: Exception) {
            Timber.e(e, "Error formatting date: timestamp=%d, pattern=%s", timestamp, pattern)
            EMPTY
        }
    }

    fun formatPercentage(percentage: Double): String {
        return try {
            String.format(Locale.getDefault(), DEFAULT_PERCENTAGE_PATTERN, percentage)
        } catch (e: Exception) {
            Timber.e(e, "Error formatting percentage: %f", percentage)
            "$percentage%"
        }
    }

    fun formatAmount(amount: Double, currencyCode: String? = null): String {
        val code =
            currencyCode ?: (sharedPref.getString(
                SharedPrefConstants.KEY_CURRENCY,
                DefaultValues.DEFAULT_CURRENCY
            ) ?: DefaultValues.DEFAULT_CURRENCY)
        return try {
            val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
            format.currency = Currency.getInstance(code)
            format.format(amount)
        } catch (e: Exception) {
            Timber.e(
                e,
                "Error formatting amount %f with currency %s, falling back to US currency",
                amount,
                code
            )
            NumberFormat.getCurrencyInstance(Locale.US).format(amount)
        }
    }

    fun fetchAmountFromString(amountString: String): Double {
        return try {
            amountString.replace("[^\\d.]".toRegex(), "").toDoubleOrNull() ?: 0.0
        } catch (e: Exception) {
            Timber.e(e, "Error fetching amount from string: %s", amountString)
            0.0
        }
    }

}
