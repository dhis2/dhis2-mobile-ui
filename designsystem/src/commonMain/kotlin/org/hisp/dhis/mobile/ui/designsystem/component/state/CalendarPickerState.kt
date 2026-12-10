package org.hisp.dhis.mobile.ui.designsystem.component.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarDate
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.model.todayEpochMillis

enum class CalendarPickerViewMode { DAY, YEAR, MONTH }

/**
 * Holds the runtime state of a [CalendarPickerModal].
 *
 * - [displayYear] / [displayMonth] control which month is currently rendered in the grid.
 * - [selectedDate] is the user's current selection (null = nothing selected).
 * - [viewMode] switches between the day grid and the year/month picker overlay.
 * - [yearRange] years the user can navigate to (in [calendarSystem] years).
 * - [isSelectableDate] tells whether a day (UTC epoch millis) can be picked.
 * - [selectedEpochMillis] is the selection expressed as UTC epoch millis, suitable for
 *   storage or forwarding to the confirm callback.
 */
@Stable
interface CalendarPickerState {
    val calendarSystem: CalendarSystem
    val yearRange: IntRange
    var displayYear: Int
    var displayMonth: Int
    var selectedDate: CalendarDate?
    var viewMode: CalendarPickerViewMode

    fun isSelectableDate(epochMillis: Long): Boolean

    val selectedEpochMillis: Long?
        get() =
            selectedDate?.let {
                calendarSystem.toEpochMillis(it.year, it.month, it.day)
            }
}

/**
 * @param calendarSystem      calendar shown by the picker.
 * @param initialSelectedDate date selected when the picker opens; also the month displayed.
 *                            When null, the current month is displayed.
 * @param yearRange           years available for navigation, in [calendarSystem] years. It is
 *                            clamped to [CalendarSystem.yearRange].
 * @param selectableDates     whether a day, as UTC epoch millis, can be selected.
 */
@Composable
fun rememberCalendarPickerState(
    calendarSystem: CalendarSystem,
    initialSelectedDate: CalendarDate? = null,
    yearRange: IntRange = calendarSystem.yearRange,
    selectableDates: (Long) -> Boolean = { true },
): CalendarPickerState {
    val state =
        remember(calendarSystem, initialSelectedDate, yearRange) {
            val effectiveRange =
                maxOf(yearRange.first, calendarSystem.yearRange.first)..minOf(yearRange.last, calendarSystem.yearRange.last)
            val display =
                initialSelectedDate?.takeIf { it.year in effectiveRange }
                    ?: calendarSystem.fromEpochMillis(todayEpochMillis())?.takeIf { it.year in effectiveRange }
                    ?: CalendarDate(
                        year = effectiveRange.first,
                        month = 1,
                        day = 1,
                    )
            CalendarPickerStateImpl(
                calendarSystem = calendarSystem,
                yearRange = effectiveRange,
                initialYear = display.year,
                initialMonth = display.month,
                initialSelectedDate = initialSelectedDate,
                selectableDates = selectableDates,
            )
        }
    state.selectableDates = selectableDates
    return state
}

internal class CalendarPickerStateImpl(
    override val calendarSystem: CalendarSystem,
    override val yearRange: IntRange,
    initialYear: Int,
    initialMonth: Int,
    initialSelectedDate: CalendarDate?,
    var selectableDates: (Long) -> Boolean,
) : CalendarPickerState {
    override var displayYear: Int by mutableStateOf(initialYear)
    override var displayMonth: Int by mutableStateOf(initialMonth)
    override var selectedDate: CalendarDate? by mutableStateOf(initialSelectedDate)
    override var viewMode: CalendarPickerViewMode by mutableStateOf(CalendarPickerViewMode.DAY)

    override fun isSelectableDate(epochMillis: Long): Boolean = selectableDates(epochMillis)
}
