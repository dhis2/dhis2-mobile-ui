package org.hisp.dhis.mobile.ui.designsystem.component.internal

import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.DateTimeActionType
import org.hisp.dhis.mobile.ui.designsystem.component.SelectableDates
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextData
import org.hisp.dhis.mobile.ui.designsystem.component.formatStringToDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDateFormatter
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem

/*
 * Helpers for date inputs that use a [CalendarSystem].
 *
 * The stored value never changes: ISO Gregorian `yyyy-MM-dd` / `yyyy-MM-ddTHH:mm`.
 * The UI value (what the text field shows and edits, before the visual transformation) is
 * `ddMMyyyy` / `ddMMyyyyHHmm` with the day, month and year of the calendar system, in Latin
 * digits.
 *
 * A UI value that cannot be converted (incomplete, or a date that does not exist in the calendar)
 * is passed through unchanged, as the Gregorian path already does for incomplete input, so that
 * the user can keep editing it and the validation can flag it.
 */

private const val UI_DATE_LENGTH = 8
private const val UI_DATE_TIME_LENGTH = 12
private val ISO_DATE = Regex("""^\d{4}-\d{2}-\d{2}$""")

/** Stored ISO value -> calendar UI value */
internal fun storedDateToCalendarUi(
    textFieldValue: TextFieldValue,
    actionType: DateTimeActionType,
    calendarSystem: CalendarSystem,
): TextFieldValue {
    val text = textFieldValue.text
    val isoDate = if (actionType == DateTimeActionType.DATE_TIME) text.substringBefore('T') else text
    if (!ISO_DATE.matches(isoDate)) return textFieldValue
    val date = CalendarDateFormatter.fromIso(isoDate, calendarSystem) ?: return textFieldValue
    val uiDate = calendarDateToUi(date)

    val uiText =
        when (actionType) {
            DateTimeActionType.DATE_TIME -> {
                val time = text.substringAfter('T', "").split(":")
                if (time.size < 2) return textFieldValue
                uiDate + time[0] + time[1].take(2)
            }

            else -> uiDate
        }
    return TextFieldValue(uiText, textFieldValue.selection, textFieldValue.composition)
}

/** Calendar UI value (digits already normalized) -> stored ISO value */
internal fun calendarUiToStored(
    textFieldValue: TextFieldValue,
    actionType: DateTimeActionType,
    calendarSystem: CalendarSystem,
): TextFieldValue {
    val text = textFieldValue.text
    val stored =
        when (actionType) {
            DateTimeActionType.DATE_TIME -> {
                if (text.length != UI_DATE_TIME_LENGTH) return textFieldValue
                val isoDate = uiDateToIso(text.substring(0, UI_DATE_LENGTH), calendarSystem) ?: return textFieldValue
                "${isoDate}T${text.substring(8, 10)}:${text.substring(10, 12)}"
            }

            else -> {
                if (text.length != UI_DATE_LENGTH) return textFieldValue
                uiDateToIso(text, calendarSystem) ?: return textFieldValue
            }
        }
    return TextFieldValue(stored, textFieldValue.selection, textFieldValue.composition)
}

/** `ddMMyyyy` in Latin digits */
internal fun calendarDateToUi(date: CalendarDate): String =
    date.day.toString().padStart(2, '0') +
        date.month.toString().padStart(2, '0') +
        date.year.toString().padStart(4, '0')

/** Parses a `ddMMyyyy` UI value; null if it is not a valid date of [calendarSystem]. */
internal fun parseCalendarUiDate(
    uiDate: String,
    calendarSystem: CalendarSystem,
): CalendarDate? = CalendarDateFormatter.parse(uiDate, calendarSystem, "ddMMyyyy")

internal fun uiDateToIso(
    uiDate: String,
    calendarSystem: CalendarSystem,
): String? = parseCalendarUiDate(uiDate, calendarSystem)?.let { CalendarDateFormatter.toIso(it, calendarSystem) }

/** Calendar UI value for a day picked as UTC epoch millis */
internal fun epochMillisToCalendarUi(
    millis: Long,
    calendarSystem: CalendarSystem,
): String? = calendarSystem.fromEpochMillis(millis)?.let(::calendarDateToUi)

/**
 * Selectable interval, in UTC millis, from the input's [SelectableDates] (Gregorian `ddMMyyyy`)
 * and Gregorian [yearRange]. A null end means unbounded.
 */
internal data class DateBounds(
    val start: Long?,
    val end: Long?,
) {
    operator fun contains(millis: Long): Boolean = (start == null || millis >= start) && (end == null || millis <= end)
}

internal fun dateBounds(
    selectableDates: SelectableDates,
    yearRange: IntRange,
): DateBounds {
    val starts =
        listOfNotNull(
            CalendarMath.gregorianDdMMyyyyToMillis(selectableDates.initialDate),
            CalendarMath.gregorianToMillis(yearRange.first, 1, 1),
        )
    val ends =
        listOfNotNull(
            CalendarMath.gregorianDdMMyyyyToMillis(selectableDates.endDate),
            CalendarMath.gregorianToMillis(yearRange.last, 12, 31),
        )
    return DateBounds(start = starts.maxOrNull(), end = ends.minOrNull())
}

/** Years of [calendarSystem] the picker can navigate to, given [bounds]. */
internal fun calendarYearRange(
    bounds: DateBounds,
    calendarSystem: CalendarSystem,
): IntRange {
    val first = bounds.start?.let(calendarSystem::fromEpochMillis)?.year ?: calendarSystem.yearRange.first
    val last = bounds.end?.let(calendarSystem::fromEpochMillis)?.year ?: calendarSystem.yearRange.last
    return first..last
}

/** A Gregorian `ddMMyyyy` limit shown in the "out of range" message, in the active calendar. */
internal fun formatSelectableDate(
    gregorianDdMMyyyy: String,
    calendarSystem: CalendarSystem?,
): String {
    if (calendarSystem == null) return formatStringToDate(gregorianDdMMyyyy)
    val date =
        CalendarMath
            .gregorianDdMMyyyyToMillis(gregorianDdMMyyyy)
            ?.let(calendarSystem::fromEpochMillis)
            ?: return formatStringToDate(gregorianDdMMyyyy)
    return CalendarDateFormatter.format(date, calendarSystem)
}

/** Validation of a complete `ddMMyyyy` UI date in [calendarSystem]. */
internal fun addCalendarDateSupportingText(
    uiDate: String,
    calendarSystem: CalendarSystem,
    selectableDates: SelectableDates,
    yearRange: IntRange,
    supportingTextList: MutableList<SupportingTextData>,
    dateOutOfRangeItem: SupportingTextData,
    incorrectDateFormatItem: SupportingTextData,
) {
    val date = parseCalendarUiDate(uiDate, calendarSystem)
    val millis = date?.let { calendarSystem.toEpochMillis(it.year, it.month, it.day) }
    when {
        millis == null -> supportingTextList.add(incorrectDateFormatItem)
        millis !in dateBounds(selectableDates, yearRange) -> supportingTextList.add(dateOutOfRangeItem)
    }
}
