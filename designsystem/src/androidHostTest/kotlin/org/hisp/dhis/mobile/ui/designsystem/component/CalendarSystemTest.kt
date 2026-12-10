package org.hisp.dhis.mobile.ui.designsystem.component

import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDateFormatter
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.model.WeekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarSystemTest {
    private val nepali = NepaliCalendar()
    private val ethiopian = EthiopianCalendar()
    private val gregorian = GregorianCalendarSystem()

    private fun CalendarSystem.toIso(
        year: Int,
        month: Int,
        day: Int,
    ) = CalendarDateFormatter.toIso(CalendarDate(year, month, day), this)

    @Test
    fun nepaliNewYearMatchesKnownGregorianDates() {
        assertEquals("2026-04-14", nepali.toIso(2083, 1, 1))
        assertEquals("1943-04-14", nepali.toIso(2000, 1, 1))
        assertEquals(CalendarDate(2083, 1, 1), CalendarDateFormatter.fromIso("2026-04-14", nepali))
        assertEquals(CalendarDate(2000, 1, 1), CalendarDateFormatter.fromIso("1943-04-14", nepali))
    }

    @Test
    fun ethiopianNewYearMatchesKnownGregorianDates() {
        assertEquals("2026-09-11", ethiopian.toIso(2019, 1, 1))
        assertEquals("2027-09-12", ethiopian.toIso(2020, 1, 1))
        // 2019 is a leap year: Pagume has 6 days
        assertEquals("2027-09-11", ethiopian.toIso(2019, 13, 6))
        assertEquals(CalendarDate(2019, 13, 6), CalendarDateFormatter.fromIso("2027-09-11", ethiopian))
        assertEquals(CalendarDate(2020, 1, 1), CalendarDateFormatter.fromIso("2027-09-12", ethiopian))
    }

    @Test
    fun everyDayRoundTripsThroughEpochMillis() {
        listOf(nepali, ethiopian, gregorian).forEach { calendar ->
            val start = CalendarDateFormatter.isoToEpochMillis("1915-01-01")!!
            val end = CalendarDateFormatter.isoToEpochMillis("2040-12-31")!!
            var millis = start
            var previous: CalendarDate? = null
            while (millis <= end) {
                val date = calendar.fromEpochMillis(millis)!!
                assertEquals("${calendar.id} $date", millis, calendar.toEpochMillis(date.year, date.month, date.day))
                assertFalse("${calendar.id} $date repeated", date == previous)
                previous = date
                millis += DAY
            }
        }
    }

    @Test
    fun instantsBefore1970AreNotShiftedByOneDay() {
        // 1960-05-10T12:00Z, not aligned to 00:00 UTC
        val noon = CalendarDateFormatter.isoToEpochMillis("1960-05-10")!! + DAY / 2
        assertEquals(CalendarDate(1960, 5, 10), gregorian.fromEpochMillis(noon))
        assertEquals(
            ethiopian.fromEpochMillis(noon - DAY / 2),
            ethiopian.fromEpochMillis(noon),
        )
        assertEquals(nepali.fromEpochMillis(noon - DAY / 2), nepali.fromEpochMillis(noon))
    }

    @Test
    fun outOfRangeOrInvalidDatesReturnNull() {
        assertNull(nepali.toEpochMillis(2101, 1, 1))
        assertNull(nepali.toEpochMillis(1968, 12, 1))
        assertNull(nepali.toEpochMillis(2083, 13, 1))
        assertNull(nepali.toEpochMillis(2083, 1, 0))
        assertNull(nepali.fromEpochMillis(CalendarDateFormatter.isoToEpochMillis("1900-01-01")!!))
        assertNull(nepali.fromEpochMillis(CalendarDateFormatter.isoToEpochMillis("2050-01-01")!!))

        assertNull(ethiopian.toEpochMillis(2019, 13, 7))
        assertNull(ethiopian.toEpochMillis(2018, 13, 6))
        assertNull(ethiopian.toEpochMillis(2019, 1, 31))
        assertNull(ethiopian.toEpochMillis(2019, 14, 1))
        assertNull(ethiopian.fromEpochMillis(CalendarDateFormatter.isoToEpochMillis("1800-01-01")!!))

        assertTrue(ethiopian.isValidDate(2019, 13, 6))
        assertFalse(ethiopian.isValidDate(2018, 13, 6))
    }

    @Test
    fun firstWeekDayFollowsWeekStart() {
        // 1 Baisakh 2083 = Tuesday 14 April 2026
        assertEquals(2, NepaliCalendar(weekStart = WeekStart.SUNDAY).firstWeekDayOfMonth(2083, 1))
        assertEquals(1, NepaliCalendar(weekStart = WeekStart.MONDAY).firstWeekDayOfMonth(2083, 1))
        assertEquals(3, NepaliCalendar(weekStart = WeekStart.SATURDAY).firstWeekDayOfMonth(2083, 1))
        // 1 Meskerem 2019 = Friday 11 September 2026
        assertEquals(5, EthiopianCalendar(weekStart = WeekStart.SUNDAY).firstWeekDayOfMonth(2019, 1))
        assertEquals(4, EthiopianCalendar(weekStart = WeekStart.MONDAY).firstWeekDayOfMonth(2019, 1))
    }

    @Test
    fun ethiopianConverterRejectsInvalidDatesWithIllegalArgument() {
        try {
            EthiopianDateConverter.toGregorianDate(2018, 13, 6)
            throw AssertionError("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }

    @Test
    fun formatterFormatsAndParsesInTheCalendar() {
        val date = CalendarDate(2083, 1, 1)
        assertEquals("01/01/2083", CalendarDateFormatter.format(date, nepali))
        assertEquals("०१/०१/२०८३", CalendarDateFormatter.format(date, NepaliCalendar(useNativeDigits = true)))
        assertEquals(
            "1 Baisakh 2083",
            CalendarDateFormatter.format(
                date,
                NepaliCalendar(monthNames = NepaliCalendar.TRANSLITERATED_MONTH_NAMES),
                "d MMMM yyyy",
            ),
        )
        assertEquals("01/01/2083", CalendarDateFormatter.formatIso("2026-04-14", nepali))

        assertEquals(date, CalendarDateFormatter.parse("01/01/2083", nepali))
        assertEquals(date, CalendarDateFormatter.parse("०१/०१/२०८३", nepali))
        assertEquals(
            date,
            CalendarDateFormatter.parse(
                "1 Baisakh 2083",
                NepaliCalendar(monthNames = NepaliCalendar.TRANSLITERATED_MONTH_NAMES),
                "d MMMM yyyy",
            ),
        )
        assertEquals(CalendarDate(2019, 13, 6), CalendarDateFormatter.parse("06/13/2019", ethiopian))
        assertNull(CalendarDateFormatter.parse("07/13/2019", ethiopian))
        assertNull(CalendarDateFormatter.parse("01/13/2083", nepali))
        assertNull(CalendarDateFormatter.parse("01/01/208", nepali))
        assertNull(CalendarDateFormatter.parse("01-01-2083", nepali))
    }

    @Test
    fun formatterConvertsIsoAndEpochMillis() {
        assertEquals(0L, CalendarDateFormatter.isoToEpochMillis("1970-01-01"))
        assertEquals(0L, CalendarDateFormatter.isoToEpochMillis("1970-01-01T10:30"))
        assertNull(CalendarDateFormatter.isoToEpochMillis("2023-02-29"))
        assertNull(CalendarDateFormatter.isoToEpochMillis("2023-02"))
        assertEquals("1969-12-31", CalendarDateFormatter.epochMillisToIso(-1))
        assertEquals("2024-02-29", CalendarDateFormatter.epochMillisToIso(CalendarDateFormatter.isoToEpochMillis("2024-02-29")!!))
    }

    companion object {
        private const val DAY = 86_400_000L
    }
}
