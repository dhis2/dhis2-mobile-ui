package org.hisp.dhis.mobile.ui.designsystem.component

import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.model.WeekStart

/**
 * Gregorian (ISO 8601) calendar for [CalendarPickerModal] and [CalendarDateFormatter], so an app
 * can use a single code path whatever the server calendar is.
 *
 * Passing `calendarSystem = null` to the inputs keeps using the Material 3 date picker instead.
 *
 * @param monthNames the 12 month names, January first. Defaults to English.
 * @param dayNames   the 7 abbreviated weekday names, **Monday first**. Defaults to English.
 */
class GregorianCalendarSystem(
    override val weekStart: WeekStart = WeekStart.MONDAY,
    private val monthNames: List<String> = DEFAULT_MONTH_NAMES,
    dayNames: List<String> = DEFAULT_DAY_NAMES,
    override val yearRange: IntRange = 1..9999,
) : CalendarSystem {
    init {
        require(monthNames.size == 12) { "GregorianCalendarSystem needs 12 month names" }
        require(dayNames.size == 7) { "GregorianCalendarSystem needs 7 day names" }
    }

    private val weekStartIndex: Int = CalendarMath.weekStartIndex(weekStart)

    override val id: String = "gregorian"
    override val monthsPerYear: Int = 12
    override val daysPerWeek: Int = 7
    override val weekDayNames: List<String> = List(7) { i -> dayNames[(weekStartIndex + i) % 7] }

    override fun monthName(
        year: Int,
        month: Int,
    ): String = monthNames[month - 1]

    override fun daysInMonth(
        year: Int,
        month: Int,
    ): Int = CalendarMath.gregorianDaysInMonth(year, month)

    override fun firstWeekDayOfMonth(
        year: Int,
        month: Int,
    ): Int {
        val jdn = CalendarMath.gregorianToJdn(year, month, 1)
        return (CalendarMath.mondayFirstWeekDay(jdn) - weekStartIndex + 7) % 7
    }

    override fun toEpochMillis(
        year: Int,
        month: Int,
        day: Int,
    ): Long? = if (isValidDate(year, month, day)) CalendarMath.gregorianToMillis(year, month, day) else null

    override fun fromEpochMillis(millis: Long): CalendarDate? = CalendarMath.millisToGregorian(millis).takeIf { it.year in yearRange }

    companion object {
        val DEFAULT_MONTH_NAMES =
            listOf(
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December",
            )

        /** Monday first */
        val DEFAULT_DAY_NAMES = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    }
}
