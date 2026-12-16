package org.hisp.dhis.mobile.ui.designsystem.component

import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath

/**
 * Conversions between the Ethiopian and the Gregorian calendars.
 * Formula from Dr. Berhanu Beyene and Manfred Kudlek, valid for Ethiopian years >= 1.
 */
object EthiopianDateConverter {
    private const val JDOFFSET = 1_723_856L

    /** Converts a Gregorian date to Ethiopian. */
    fun toEthiopianDate(gregorianDate: CalendarDate): CalendarDate =
        jdnToEthiopian(
            CalendarMath.gregorianToJdn(gregorianDate.year, gregorianDate.month, gregorianDate.day),
        )

    /**
     * Converts an Ethiopian date to Gregorian.
     * @throws IllegalArgumentException if the date does not exist in the Ethiopian calendar.
     */
    fun toGregorianDate(
        year: Int,
        month: Int,
        day: Int,
    ): CalendarDate {
        require(isValid(year, month, day)) {
            "$year-$month-$day is not a valid Ethiopian date"
        }
        return CalendarMath.jdnToGregorian(ethiopianToJdn(year, month, day))
    }

    /** @see toGregorianDate */
    fun toGregorianDate(ethiopianDate: CalendarDate): CalendarDate =
        toGregorianDate(ethiopianDate.year, ethiopianDate.month, ethiopianDate.day)

    /** Ethiopian leap year: Pagume has 6 days instead of 5 */
    fun isLeapYear(year: Int): Boolean = year.mod(4) == 3

    fun daysInMonth(
        year: Int,
        month: Int,
    ): Int =
        when {
            month in 1..12 -> 30
            month != 13 -> 0
            isLeapYear(year) -> 6
            else -> 5
        }

    fun isValid(
        year: Int,
        month: Int,
        day: Int,
    ): Boolean = year >= 1 && day in 1..daysInMonth(year, month)

    internal fun ethiopianToJdn(
        year: Int,
        month: Int,
        day: Int,
    ): Long = JDOFFSET + 365 + 365L * (year - 1) + year / 4 + 30 * month + day - 31

    internal fun jdnToEthiopian(jdn: Long): CalendarDate {
        val offset = jdn - JDOFFSET
        val r = offset.mod(1461L)
        val n = r % 365 + 365 * (r / 1460)
        val year = 4 * offset.floorDiv(1461L) + r / 365 - r / 1460
        val month = n / 30 + 1
        val day = n % 30 + 1
        return CalendarDate(year.toInt(), month.toInt(), day.toInt())
    }
}
