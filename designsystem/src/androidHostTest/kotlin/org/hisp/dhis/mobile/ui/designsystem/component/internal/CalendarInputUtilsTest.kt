package org.hisp.dhis.mobile.ui.designsystem.component.internal

import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.DateTimeActionType
import org.hisp.dhis.mobile.ui.designsystem.component.EthiopianCalendar
import org.hisp.dhis.mobile.ui.designsystem.component.NepaliCalendar
import org.hisp.dhis.mobile.ui.designsystem.component.SelectableDates
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextData
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextState
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarInputUtilsTest {
    private val nepali = NepaliCalendar()
    private val ethiopian = EthiopianCalendar()
    private val outOfRange = SupportingTextData("out of range", SupportingTextState.ERROR)
    private val incorrectFormat = SupportingTextData("incorrect format", SupportingTextState.ERROR)

    @Test
    fun storedValueIsShownInTheCalendar() {
        assertEquals(
            "01012083",
            formatStoredDateToUI(TextFieldValue("2026-04-14"), DateTimeActionType.DATE, nepali).text,
        )
        assertEquals(
            "010120831730",
            formatStoredDateToUI(TextFieldValue("2026-04-14T17:30"), DateTimeActionType.DATE_TIME, nepali).text,
        )
        assertEquals(
            "06132019",
            formatStoredDateToUI(TextFieldValue("2027-09-11"), DateTimeActionType.DATE, ethiopian).text,
        )
        // Values that are not complete ISO dates are left untouched
        assertEquals("0101208", formatStoredDateToUI(TextFieldValue("0101208"), DateTimeActionType.DATE, nepali).text)
        // TIME has no date part: the calendar is ignored
        assertEquals("1730", formatStoredDateToUI(TextFieldValue("17:30"), DateTimeActionType.TIME, nepali).text)
    }

    @Test
    fun calendarInputIsStoredAsIsoGregorian() {
        assertEquals(
            "2026-04-14",
            formatUIDateToStored(TextFieldValue("01012083"), DateTimeActionType.DATE, nepali).text,
        )
        assertEquals(
            "2026-04-14",
            formatUIDateToStored(TextFieldValue("०१०१२०८३"), DateTimeActionType.DATE, nepali).text,
        )
        assertEquals(
            "2026-04-14T17:30",
            formatUIDateToStored(TextFieldValue("010120831730"), DateTimeActionType.DATE_TIME, nepali).text,
        )
        // 6 Pagume exists in the leap year 2019: the Gregorian validation used to reject it
        assertEquals(
            "2027-09-11",
            formatUIDateToStored(TextFieldValue("06132019"), DateTimeActionType.DATE, ethiopian).text,
        )
        // Incomplete or non-existent dates are passed through so the user can keep editing
        assertEquals("0101208", formatUIDateToStored(TextFieldValue("0101208"), DateTimeActionType.DATE, nepali).text)
        assertEquals("07132019", formatUIDateToStored(TextFieldValue("07132019"), DateTimeActionType.DATE, ethiopian).text)
    }

    @Test
    fun storedAndUiValuesRoundTrip() {
        listOf("1950-01-01", "1969-12-31", "2000-02-29", "2026-12-10").forEach { iso ->
            listOf(nepali, ethiopian).forEach { calendar ->
                val ui = formatStoredDateToUI(TextFieldValue(iso), DateTimeActionType.DATE, calendar)
                assertEquals(iso, formatUIDateToStored(ui, DateTimeActionType.DATE, calendar).text)
            }
        }
    }

    @Test
    fun validationUsesTheCalendar() {
        val allDates = SelectableDates("01011940", "31122100")

        fun errors(
            uiDate: String,
            selectableDates: SelectableDates = allDates,
            yearRange: IntRange = 1940..2100,
        ) = getDateSupportingText(
            uiValue = TextFieldValue(uiDate),
            selectableDates = selectableDates,
            actionType = DateTimeActionType.DATE,
            yearRange = yearRange,
            supportingTextList = mutableListOf(),
            dateOutOfRangeItem = outOfRange,
            incorrectDateFormatItem = incorrectFormat,
            calendarSystem = ethiopian,
        )

        assertTrue(errors("06132019").isEmpty())
        assertEquals(listOf(incorrectFormat), errors("07132019"))
        assertEquals(listOf(incorrectFormat), errors("31012019"))
        // 1 Meskerem 2019 = 11 September 2026
        assertEquals(listOf(outOfRange), errors("01012019", SelectableDates("01011940", "10092026")))
        assertTrue(errors("01012019", SelectableDates("11092026", "11092026")).isEmpty())
        assertEquals(listOf(outOfRange), errors("01012019", yearRange = 1940..2025))
    }

    @Test
    fun boundsAndYearRangeComeFromGregorianLimits() {
        val bounds = dateBounds(SelectableDates("01011990", "31122030"), 2000..2100)
        assertFalse(CalendarDateFormatter.isoToEpochMillis("1999-12-31")!! in bounds)
        assertTrue(CalendarDateFormatter.isoToEpochMillis("2000-01-01")!! in bounds)
        assertTrue(CalendarDateFormatter.isoToEpochMillis("2030-12-31")!! in bounds)
        assertFalse(CalendarDateFormatter.isoToEpochMillis("2031-01-01")!! in bounds)

        // 2000-01-01 = 1992 EC, 2030-12-31 = 2023 EC
        assertEquals(1992..2023, calendarYearRange(bounds, ethiopian))
        // 2000-01-01 = 2056 BS, 2030-12-31 = 2087 BS
        assertEquals(2056..2087, calendarYearRange(bounds, nepali))
    }

    @Test
    fun outOfRangeLimitsAreShownInTheCalendar() {
        assertEquals("01/01/2083", formatSelectableDate("14042026", nepali))
        assertEquals("14/04/2026", formatSelectableDate("14042026", null))
    }
}
