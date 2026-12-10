package org.hisp.dhis.mobile.ui.designsystem.component.model

import org.hisp.dhis.mobile.ui.designsystem.platform.dates.formatDate
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * UTC millis (00:00 UTC) of the **local** current date, so that "today" in the picker matches
 * the device's calendar day even when it differs from the UTC day.
 */
@OptIn(ExperimentalTime::class)
internal fun todayEpochMillis(): Long {
    val now = Clock.System.now().toEpochMilliseconds()
    return CalendarMath.gregorianDdMMyyyyToMillis(formatDate("ddMMyyyy", now))
        ?: CalendarMath.epochDay(now) * CalendarMath.MILLIS_PER_DAY
}

/**
 * Calendar-independent date arithmetic shared by every [CalendarSystem].
 *
 * Every conversion goes through the Julian Day Number (JDN) and works in UTC: a date is
 * represented as the epoch millis of its 00:00 UTC instant, the same convention used by the
 * Material date picker and by `getDate`.
 */
internal object CalendarMath {
    const val MILLIS_PER_DAY = 86_400_000L

    /** JDN of 1970-01-01 (Gregorian) */
    const val UNIX_EPOCH_JDN = 2_440_588

    /**
     * Day number since the Unix epoch for [millis]. Uses floor division so that instants before
     * 1970 that do not fall exactly at 00:00 UTC still map to their own day.
     */
    fun epochDay(millis: Long): Long = millis.floorDiv(MILLIS_PER_DAY)

    fun jdnFromMillis(millis: Long): Long = epochDay(millis) + UNIX_EPOCH_JDN

    fun millisFromJdn(jdn: Long): Long = (jdn - UNIX_EPOCH_JDN) * MILLIS_PER_DAY

    /** 0 = Monday … 6 = Sunday */
    fun mondayFirstWeekDay(jdn: Long): Int = jdn.mod(7)

    fun weekStartIndex(weekStart: WeekStart): Int =
        when (weekStart) {
            WeekStart.MONDAY -> 0
            WeekStart.SATURDAY -> 5
            WeekStart.SUNDAY -> 6
        }

    fun gregorianToJdn(
        year: Int,
        month: Int,
        day: Int,
    ): Long {
        val a = (14 - month) / 12
        val y = year.toLong() + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y.floorDiv(4) - y.floorDiv(100) + y.floorDiv(400) - 32045
    }

    fun jdnToGregorian(jdn: Long): CalendarDate {
        var r = jdn + 68569
        val n = (4 * r).floorDiv(146097)
        r -= (146097 * n + 3).floorDiv(4)
        var year = (4000 * (r + 1)).floorDiv(1461001)
        r = r - (1461 * year).floorDiv(4) + 31
        var month = (80 * r).floorDiv(2447)
        val day = r - (2447 * month).floorDiv(80)
        r = month.floorDiv(11)
        month = month + 2 - 12 * r
        year += 100 * (n - 49) + r
        return CalendarDate(year.toInt(), month.toInt(), day.toInt())
    }

    fun isGregorianLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    fun gregorianDaysInMonth(
        year: Int,
        month: Int,
    ): Int =
        when (month) {
            2 -> if (isGregorianLeapYear(year)) 29 else 28
            4, 6, 9, 11 -> 30
            in 1..12 -> 31
            else -> 0
        }

    fun isValidGregorianDate(
        year: Int,
        month: Int,
        day: Int,
    ): Boolean = month in 1..12 && day in 1..gregorianDaysInMonth(year, month)

    /** UTC millis of the Gregorian date, or null if the date does not exist. */
    fun gregorianToMillis(
        year: Int,
        month: Int,
        day: Int,
    ): Long? =
        if (isValidGregorianDate(year, month, day)) {
            millisFromJdn(gregorianToJdn(year, month, day))
        } else {
            null
        }

    fun millisToGregorian(millis: Long): CalendarDate = jdnToGregorian(jdnFromMillis(millis))

    /**
     * Replaces every Unicode decimal digit (Devanagari, Arabic-Indic, …) with its ASCII
     * counterpart, independently of the device locale.
     */
    fun normalizeDigits(input: String): String =
        buildString(input.length) {
            input.forEach { char ->
                append(if (char.isDigit() && char !in '0'..'9') '0' + char.digitToInt() else char)
            }
        }

    /** Parses a Gregorian `ddMMyyyy` string (any decimal digits) into UTC millis. */
    fun gregorianDdMMyyyyToMillis(value: String): Long? {
        val digits = normalizeDigits(value)
        if (digits.length != 8 || !digits.all { it in '0'..'9' }) return null
        return gregorianToMillis(
            year = digits.substring(4, 8).toInt(),
            month = digits.substring(2, 4).toInt(),
            day = digits.substring(0, 2).toInt(),
        )
    }
}
