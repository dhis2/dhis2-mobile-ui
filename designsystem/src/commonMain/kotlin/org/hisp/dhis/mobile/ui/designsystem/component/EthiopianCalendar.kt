package org.hisp.dhis.mobile.ui.designsystem.component

import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.model.WeekStart

/**
 * Ethiopian (Ge'ez) calendar: 12 months of 30 days plus Pagume (5 days, 6 in leap years).
 *
 * @param weekStart  first column of the day grid.
 * @param monthNames the 13 month names, from Meskerem to Pagume. Defaults to Ge'ez script
 *                   ([NATIVE_MONTH_NAMES]); use [TRANSLITERATED_MONTH_NAMES] or the app's own
 *                   translations for other languages.
 * @param dayNames   the 7 abbreviated weekday names, **Monday first**.
 * @param yearRange  years supported by the calendar. The picker further narrows it with the
 *                   input's own `yearRange` / `selectableDates`.
 */
class EthiopianCalendar(
    override val weekStart: WeekStart = WeekStart.SUNDAY,
    private val monthNames: List<String> = NATIVE_MONTH_NAMES,
    dayNames: List<String> = NATIVE_DAY_NAMES,
    override val yearRange: IntRange = DEFAULT_YEAR_RANGE,
) : CalendarSystem {
    init {
        require(monthNames.size == 13) { "EthiopianCalendar needs 13 month names" }
        require(dayNames.size == 7) { "EthiopianCalendar needs 7 day names" }
        require(yearRange.first >= 1) { "Ethiopian years start at 1" }
    }

    private val weekStartIndex: Int = CalendarMath.weekStartIndex(weekStart)

    override val id: String = "ethiopian"
    override val monthsPerYear: Int = 13
    override val daysPerWeek: Int = 7
    override val weekDayNames: List<String> =
        List(7) { i -> dayNames[(weekStartIndex + i) % 7] }

    override fun monthName(
        year: Int,
        month: Int,
    ) = monthNames[month - 1]

    override fun daysInMonth(
        year: Int,
        month: Int,
    ) = EthiopianDateConverter.daysInMonth(year, month)

    override fun firstWeekDayOfMonth(
        year: Int,
        month: Int,
    ): Int {
        if (!isValidDate(year, month, 1)) return 0
        val jdn = EthiopianDateConverter.ethiopianToJdn(year, month, 1)
        return (CalendarMath.mondayFirstWeekDay(jdn) - weekStartIndex + 7) % 7
    }

    override fun toEpochMillis(
        year: Int,
        month: Int,
        day: Int,
    ): Long? =
        if (isValidDate(year, month, day)) {
            CalendarMath.millisFromJdn(EthiopianDateConverter.ethiopianToJdn(year, month, day))
        } else {
            null
        }

    override fun fromEpochMillis(millis: Long): CalendarDate? =
        EthiopianDateConverter
            .jdnToEthiopian(CalendarMath.jdnFromMillis(millis))
            .takeIf { it.year in yearRange }

    companion object {
        /** Roughly Gregorian 1907–2208 */
        val DEFAULT_YEAR_RANGE = 1900..2200

        val NATIVE_MONTH_NAMES =
            listOf(
                "መስከረም",
                "ጥቅምት",
                "ኅዳር",
                "ታኅሣሥ",
                "ጥር",
                "የካቲት",
                "መጋቢት",
                "ሚያዝያ",
                "ግንቦት",
                "ሰኔ",
                "ሐምሌ",
                "ነሐሴ",
                "ጳጐሜን/ጳጉሜ",
            )

        val TRANSLITERATED_MONTH_NAMES =
            listOf(
                "Meskerem",
                "Tikimt",
                "Hidar",
                "Tahsas",
                "Tir",
                "Yekatit",
                "Megabit",
                "Miazia",
                "Genbot",
                "Sene",
                "Hamle",
                "Nehase",
                "Pagume",
            )

        /** Monday first */
        val NATIVE_DAY_NAMES = listOf("ሰኞ", "ማክሰኞ", "ረቡዕ", "ሐሙስ", "ዓርብ", "ቅዳሜ", "እሑድ")

        /** Monday first */
        val TRANSLITERATED_DAY_NAMES = listOf("Segno", "Maksegno", "Rob", "Hamus", "Arb", "Kidame", "Ehud")
    }
}
