package org.hisp.dhis.mobile.ui.designsystem.component

import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.model.WeekStart

/**
 * Nepali (Bikram Sambat) calendar. Supported years: 1969–2100 BS (April 1912 – April 2044).
 *
 * @param weekStart      first column of the day grid.
 * @param monthNames     the 12 month names, from Baisakh to Chaitra. Defaults to Devanagari
 *                       ([NATIVE_MONTH_NAMES]); use [TRANSLITERATED_MONTH_NAMES] or the app's own
 *                       translations for other languages.
 * @param dayNames       the 7 abbreviated weekday names, **Monday first**. Defaults to Devanagari
 *                       ([NATIVE_DAY_NAMES]).
 * @param useNativeDigits render days and years in the picker with Devanagari digits (०–९).
 */
class NepaliCalendar(
    override val weekStart: WeekStart = WeekStart.SUNDAY,
    private val monthNames: List<String> = NATIVE_MONTH_NAMES,
    dayNames: List<String> = NATIVE_DAY_NAMES,
    private val useNativeDigits: Boolean = false,
) : CalendarSystem {
    init {
        require(monthNames.size == 12) { "NepaliCalendar needs 12 month names" }
        require(dayNames.size == 7) { "NepaliCalendar needs 7 day names" }
    }

    private val weekStartIndex: Int = CalendarMath.weekStartIndex(weekStart)

    override val id: String = "nepali"
    override val monthsPerYear = 12
    override val daysPerWeek = 7
    override val weekDayNames: List<String> =
        List(7) { i -> dayNames[(weekStartIndex + i) % 7] }
    override val yearRange: IntRange = FIRST_YEAR..LAST_YEAR

    override fun monthName(
        year: Int,
        month: Int,
    ) = monthNames[month - 1]

    override fun daysInMonth(
        year: Int,
        month: Int,
    ) = if (month in 1..12) NEPALI_CALENDAR_DATA[year]?.get(month) ?: 0 else 0

    override fun firstWeekDayOfMonth(
        year: Int,
        month: Int,
    ): Int {
        val jdn = toJdn(year, month, 1) ?: return 0
        return (CalendarMath.mondayFirstWeekDay(jdn) - weekStartIndex + 7) % 7
    }

    override fun toEpochMillis(
        year: Int,
        month: Int,
        day: Int,
    ): Long? = toJdn(year, month, day)?.let(CalendarMath::millisFromJdn)

    override fun fromEpochMillis(millis: Long): CalendarDate? {
        var remaining = CalendarMath.jdnFromMillis(millis) - BS_EPOCH_JDN
        if (remaining < 0 || remaining >= TOTAL_DAYS) return null
        // Binary search the year whose first day is the last one <= remaining
        var low = 0
        var high = YEAR_START_DAYS.size - 2
        while (low < high) {
            val mid = (low + high + 1) / 2
            if (YEAR_START_DAYS[mid] <= remaining) low = mid else high = mid - 1
        }
        val year = FIRST_YEAR + low
        remaining -= YEAR_START_DAYS[low]
        val yearData = NEPALI_CALENDAR_DATA.getValue(year)
        for (month in 1..12) {
            val dim = yearData[month]
            if (remaining < dim) return CalendarDate(year, month, remaining.toInt() + 1)
            remaining -= dim
        }
        return null
    }

    override fun formatNumber(
        value: Int,
        minDigits: Int,
    ): String {
        val latin = value.toString().padStart(minDigits, '0')
        return if (useNativeDigits) latin.map { if (it in '0'..'9') DEVANAGARI_ZERO + (it - '0') else it }.joinToString("") else latin
    }

    private fun toJdn(
        year: Int,
        month: Int,
        day: Int,
    ): Long? {
        if (!isValidDate(year, month, day)) return null
        val yearData = NEPALI_CALENDAR_DATA.getValue(year)
        var days = YEAR_START_DAYS[year - FIRST_YEAR]
        for (m in 1 until month) days += yearData[m]
        days += day - 1
        return BS_EPOCH_JDN + days
    }

    companion object {
        // JDN of BS 1969/01/01 = April 12, 1912 Gregorian (first year in NEPALI_CALENDAR_DATA)
        private const val BS_EPOCH_JDN = 2_419_505L
        private const val DEVANAGARI_ZERO = '०'

        private val FIRST_YEAR = NEPALI_CALENDAR_DATA.keys.min()
        private val LAST_YEAR = NEPALI_CALENDAR_DATA.keys.max()

        /** Days from BS_EPOCH to the first day of each year; last entry is the total. */
        private val YEAR_START_DAYS: LongArray =
            LongArray(LAST_YEAR - FIRST_YEAR + 2).also { starts ->
                for (i in 1 until starts.size) {
                    val yearData = NEPALI_CALENDAR_DATA.getValue(FIRST_YEAR + i - 1)
                    starts[i] = starts[i - 1] + (1..12).sumOf { yearData[it] }
                }
            }
        private val TOTAL_DAYS = YEAR_START_DAYS.last()

        val NATIVE_MONTH_NAMES =
            listOf(
                "बैशाख",
                "जेठ",
                "असार",
                "साउन",
                "भदौ",
                "असोज",
                "कार्तिक",
                "मंसिर",
                "पौष",
                "माघ",
                "फागुन",
                "चैत",
            )

        val TRANSLITERATED_MONTH_NAMES =
            listOf(
                "Baisakh",
                "Jestha",
                "Asar",
                "Shrawan",
                "Bhadra",
                "Ashwin",
                "Kartik",
                "Mangsir",
                "Poush",
                "Magh",
                "Falgun",
                "Chaitra",
            )

        /** Monday first */
        val NATIVE_DAY_NAMES = listOf("सोम", "मंगल", "बुध", "बिही", "शुक्र", "शनि", "आइत")

        /** Monday first */
        val TRANSLITERATED_DAY_NAMES = listOf("Som", "Mangal", "Budh", "Bihi", "Shukra", "Shani", "Aaita")
    }
}
