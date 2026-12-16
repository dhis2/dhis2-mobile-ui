package org.hisp.dhis.mobile.ui.designsystem.component.internal

import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.DateTimeActionType
import org.hisp.dhis.mobile.ui.designsystem.component.SelectableDates
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextData
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarMath
import org.hisp.dhis.mobile.ui.designsystem.component.model.CalendarSystem
import org.hisp.dhis.mobile.ui.designsystem.component.state.InputDateTimeData
import org.hisp.dhis.mobile.ui.designsystem.component.state.InputDateTimeState
import org.hisp.dhis.mobile.ui.designsystem.platform.dates.isValidDate
import org.hisp.dhis.mobile.ui.designsystem.platform.dates.parseStringDateToMillis
import org.hisp.dhis.mobile.ui.designsystem.platform.dates.yearInDate
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme

/**
 * Stored value (ISO Gregorian) -> UI value (`ddMMyyyy[HHmm]` / `HHmm`).
 * With a [calendarSystem], the day, month and year of the UI value are in that calendar.
 */
internal fun formatStoredDateToUI(
    textFieldValue: TextFieldValue,
    valueType: DateTimeActionType?,
    calendarSystem: CalendarSystem? = null,
): TextFieldValue {
    if (calendarSystem != null && valueType != null && valueType != DateTimeActionType.TIME) {
        return storedDateToCalendarUi(textFieldValue, valueType, calendarSystem)
    }
    try {
        return when (valueType) {
            DateTimeActionType.DATE_TIME -> {
                val components = textFieldValue.text.split("T")
                if (components.size != 2) {
                    return textFieldValue
                }

                val date = components[0].split("-")
                if (date.size < 3) {
                    return textFieldValue
                }

                val year = date[0]
                val month = date[1]
                val day = date[2]

                val time = components[1].split(":")
                if (components.size != 2) {
                    return textFieldValue
                }

                val hours = time[0]
                val minutes = time[1].substring(0, 2)

                val returnValue = "$day$month$year$hours$minutes"
                TextFieldValue(returnValue, textFieldValue.selection, textFieldValue.composition)
            }

            DateTimeActionType.TIME -> {
                val components = textFieldValue.text.split(":")
                if (components.size != 2) {
                    return textFieldValue
                }
                val hours = components[0]
                val minutes = components[1]
                val timeValue = "$hours$minutes"

                TextFieldValue(timeValue, textFieldValue.selection, textFieldValue.composition)
            }

            else -> {
                val components = textFieldValue.text.split("-")
                if (components.size != 3) {
                    return textFieldValue
                }

                val year = components[0]
                val month = components[1]
                val day = components[2]
                val dateValue = "$day$month$year"
                TextFieldValue(dateValue, textFieldValue.selection, textFieldValue.composition)
            }
        }
    } catch (_: Exception) {
        return textFieldValue
    }
}

internal fun dateIsInRange(
    date: Long,
    allowedDates: SelectableDates,
): Boolean =
    (
        date >= parseStringDateToMillis(allowedDates.initialDate) &&
            date <= parseStringDateToMillis(allowedDates.endDate)
    )

internal fun yearIsInRange(
    date: String,
    pattern: String,
    yearRange: IntRange,
): Boolean = yearRange.contains(yearInDate(date, pattern))

internal fun isValidHourFormat(timeString: String): Boolean {
    val hourRange = IntRange(0, 24)
    val minuteRange = IntRange(0, 60)

    return timeString.length == 4 &&
        hourRange.contains(timeString.substring(0, 2).toInt()) &&
        minuteRange.contains(timeString.substring(2, 4).toInt())
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun provideDatePickerState(
    inputTextFieldValue: TextFieldValue?,
    data: InputDateTimeData,
): DatePickerState =
    inputTextFieldValue
        ?.text
        ?.takeIf {
            it.isNotEmpty() &&
                yearIsInRange(it, getDefaultFormat(data.actionType), data.yearRange)
        }?.let {
            rememberDatePickerState(
                initialSelectedDateMillis =
                    parseStringDateToMillis(
                        dateString = it,
                        pattern = getDefaultFormat(data.actionType),
                    ),
                yearRange = data.yearRange,
                selectableDates = getSelectableDates(data.selectableDates),
            )
        } ?: rememberDatePickerState(selectableDates = getSelectableDates(data.selectableDates))

internal fun getDefaultFormat(actionType: DateTimeActionType): String =
    when (actionType) {
        DateTimeActionType.DATE -> "ddMMyyyy"
        DateTimeActionType.TIME -> "HHmm"
        DateTimeActionType.DATE_TIME -> "ddMMyyyyHHmm"
    }

/**
 * UI value -> stored value (ISO Gregorian). Digits of any script are normalized to Latin first.
 * With a [calendarSystem], the UI value is read as a date of that calendar.
 */
internal fun formatUIDateToStored(
    textFieldValue: TextFieldValue,
    valueType: DateTimeActionType?,
    calendarSystem: CalendarSystem? = null,
): TextFieldValue {
    val normalizedDateString = CalendarMath.normalizeDigits(textFieldValue.text)
    val normalizedTextField =
        if (normalizedDateString == textFieldValue.text) {
            textFieldValue
        } else {
            textFieldValue.copy(
                text = normalizedDateString,
                selection = TextRange(normalizedDateString.length),
            )
        }
    if (calendarSystem != null && valueType != null && valueType != DateTimeActionType.TIME) {
        return calendarUiToStored(normalizedTextField, valueType, calendarSystem)
    }
    val inputDateString = normalizedTextField.text

    return when (valueType) {
        DateTimeActionType.DATE_TIME -> {
            if (inputDateString.length != 12) {
                normalizedTextField
            } else {
                val minutes = inputDateString.substring(10, 12)
                val hours = inputDateString.substring(8, 10)
                val year = inputDateString.substring(4, 8)
                val month = inputDateString.substring(2, 4)
                val day = inputDateString.substring(0, 2)
                val dateTimeValue = "$year-$month-$day" + "T$hours:$minutes"
                TextFieldValue(dateTimeValue, normalizedTextField.selection, normalizedTextField.composition)
            }
        }

        DateTimeActionType.TIME -> {
            if (inputDateString.length != 4 && inputDateString.length != 12) {
                normalizedTextField
            } else {
                val minutes = inputDateString.substring(2, 4)
                val hours = inputDateString.substring(0, 2)
                val timeValue = "$hours:$minutes"
                TextFieldValue(timeValue, normalizedTextField.selection, normalizedTextField.composition)
            }
        }

        else -> {
            if (inputDateString.length != 8) {
                normalizedTextField
            } else {
                val year = inputDateString.substring(4, 8)
                val month = inputDateString.substring(2, 4)
                val day = inputDateString.substring(0, 2)
                val dateValue = "$year-$month-$day"
                TextFieldValue(dateValue, normalizedTextField.selection, normalizedTextField.composition)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun timePickerColors(): TimePickerColors =
    TimePickerDefaults.colors(
        containerColor = DHIS2Theme.colorScheme.surfaceContainer,
        clockDialColor = DHIS2Theme.colorScheme.surfaceContainerHigh,
        clockDialUnselectedContentColor = DHIS2Theme.colorScheme.onSurface,
        clockDialSelectedContentColor = DHIS2Theme.colorScheme.onPrimary,
        timeSelectorSelectedContentColor = DHIS2Theme.colorScheme.onPrimaryContainer,
        timeSelectorUnselectedContainerColor = DHIS2Theme.colorScheme.surfaceContainerHigh,
        timeSelectorUnselectedContentColor = DHIS2Theme.colorScheme.onSurface,
        periodSelectorSelectedContainerColor = DHIS2Theme.extendedColors.warningContainer,
        periodSelectorUnselectedContentColor = DHIS2Theme.colorScheme.onSurfaceVariant,
        periodSelectorSelectedContentColor = DHIS2Theme.extendedColors.warning,
        periodSelectorUnselectedContainerColor = DHIS2Theme.colorScheme.surfaceContainer,
        selectorColor = DHIS2Theme.colorScheme.primary,
        timeSelectorSelectedContainerColor = DHIS2Theme.colorScheme.surfaceContainerLow,
    )

@OptIn(ExperimentalMaterial3Api::class)
internal fun getTime(timePickerState: TimePickerState): String =
    with(timePickerState) {
        "${hour.toString().padStart(2,'0')}${minute.toString().padStart(2,'0')}"
    }

@OptIn(ExperimentalMaterial3Api::class)
internal fun getSelectableDates(selectableDates: SelectableDates): androidx.compose.material3.SelectableDates =
    object : androidx.compose.material3.SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean = dateIsInRange(utcTimeMillis, selectableDates)
    }

internal fun getSupportingTextList(
    state: InputDateTimeState,
    uiValue: TextFieldValue,
    data: InputDateTimeData,
    dateOutOfRangeItem: SupportingTextData,
    incorrectHourFormatItem: SupportingTextData,
    incorrectDateFormatItem: SupportingTextData,
    calendarSystem: CalendarSystem? = null,
): List<SupportingTextData> {
    val supportingTextList = state.supportingText?.toMutableList() ?: mutableListOf()

    if (uiValue.text.isNotEmpty()) {
        when (data.actionType) {
            DateTimeActionType.TIME -> {
                getTimeSupportingTextList(uiValue, supportingTextList, incorrectHourFormatItem)
            }

            DateTimeActionType.DATE_TIME -> {
                getDateTimeSupportingTextList(
                    uiValue,
                    dateOutOfRangeItem,
                    incorrectDateFormatItem,
                    incorrectHourFormatItem,
                    data,
                    supportingTextList,
                    calendarSystem,
                )
            }

            DateTimeActionType.DATE -> {
                getDateSupportingText(
                    uiValue,
                    data.selectableDates,
                    data.actionType,
                    data.yearRange,
                    supportingTextList,
                    dateOutOfRangeItem,
                    incorrectDateFormatItem,
                    calendarSystem,
                )
            }
        }
    }
    return supportingTextList.toList()
}

internal fun getDateSupportingText(
    uiValue: TextFieldValue,
    selectableDates: SelectableDates,
    actionType: DateTimeActionType,
    yearRange: IntRange,
    supportingTextList: MutableList<SupportingTextData>,
    dateOutOfRangeItem: SupportingTextData,
    incorrectDateFormatItem: SupportingTextData,
    calendarSystem: CalendarSystem? = null,
): List<SupportingTextData> {
    if (calendarSystem != null) {
        if (uiValue.text.length == 8) {
            addCalendarDateSupportingText(
                uiDate = uiValue.text,
                calendarSystem = calendarSystem,
                selectableDates = selectableDates,
                yearRange = yearRange,
                supportingTextList = supportingTextList,
                dateOutOfRangeItem = dateOutOfRangeItem,
                incorrectDateFormatItem = incorrectDateFormatItem,
            )
        }
        return supportingTextList
    }
    if (uiValue.text.length == 8) {
        val dateIsInRange = dateIsInRange(parseStringDateToMillis(uiValue.text), selectableDates)
        val isValidDateFormat = isValidDate(uiValue.text)
        val dateIsInYearRange = yearIsInRange(uiValue.text, getDefaultFormat(actionType), yearRange)
        if (!dateIsInRange || !dateIsInYearRange) supportingTextList.add(dateOutOfRangeItem)
        if (!isValidDateFormat) supportingTextList.add(incorrectDateFormatItem)
    }
    return supportingTextList
}

internal fun getDateTimeSupportingTextList(
    uiValue: TextFieldValue,
    dateOutOfRangeItem: SupportingTextData,
    incorrectDateFormatItem: SupportingTextData,
    incorrectHourFormatItem: SupportingTextData,
    data: InputDateTimeData,
    supportingTextList: MutableList<SupportingTextData>,
    calendarSystem: CalendarSystem? = null,
): List<SupportingTextData> {
    if (uiValue.text.length == 12 && calendarSystem != null) {
        addCalendarDateSupportingText(
            uiDate = uiValue.text.substring(0, 8),
            calendarSystem = calendarSystem,
            selectableDates = data.selectableDates,
            yearRange = data.yearRange,
            supportingTextList = supportingTextList,
            dateOutOfRangeItem = dateOutOfRangeItem,
            incorrectDateFormatItem = incorrectDateFormatItem,
        )
        if (!isValidHourFormat(uiValue.text.substring(8, 12))) supportingTextList.add(incorrectHourFormatItem)
    } else if (uiValue.text.length == 12) {
        val dateIsInRange =
            dateIsInRange(
                parseStringDateToMillis(uiValue.text.substring(0, 8)),
                data.selectableDates,
            )
        val dateIsInYearRange = yearIsInRange(uiValue.text, getDefaultFormat(data.actionType), data.yearRange)
        val isValidHourFormat = isValidHourFormat(uiValue.text.substring(8, 12))
        val isValidDateFormat = isValidDate(uiValue.text.substring(0, 8))
        if (!dateIsInRange || !dateIsInYearRange) supportingTextList.add(dateOutOfRangeItem)
        if (!isValidDateFormat) supportingTextList.add(incorrectDateFormatItem)
        if (!isValidHourFormat) supportingTextList.add(incorrectHourFormatItem)
    }
    return supportingTextList
}

internal fun getTimeSupportingTextList(
    inputTextFieldValue: TextFieldValue?,
    supportingTextList: MutableList<SupportingTextData>,
    incorrectHourFormatItem: SupportingTextData,
): List<SupportingTextData> {
    if (inputTextFieldValue?.text!!.length == 4 && !isValidHourFormat(inputTextFieldValue.text)) {
        supportingTextList.add(incorrectHourFormatItem)
    }
    return supportingTextList
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun getTimePickerState(
    inputTextFieldValue: TextFieldValue?,
    uiData: InputDateTimeData,
): TimePickerState =
    if (inputTextFieldValue?.text?.isNotEmpty() == true &&
        uiData.actionType == DateTimeActionType.TIME &&
        isValidHourFormat(
            inputTextFieldValue.text,
        )
    ) {
        rememberTimePickerState(
            initialHour =
                inputTextFieldValue.text
                    .substring(0, 2)
                    .toInt(),
            inputTextFieldValue.text.substring(2, 4).toInt(),
            is24Hour = uiData.is24hourFormat,
        )
    } else if (inputTextFieldValue?.text?.length == 12 && isValidHourFormat(inputTextFieldValue.text.substring(8, 12))) {
        rememberTimePickerState(
            initialHour =
                inputTextFieldValue.text
                    .substring(
                        inputTextFieldValue.text.length - 4,
                        inputTextFieldValue.text.length - 2,
                    ).toInt(),
            inputTextFieldValue.text.substring(inputTextFieldValue.text.length - 2, inputTextFieldValue.text.length).toInt(),
            is24Hour = uiData.is24hourFormat,
        )
    } else {
        rememberTimePickerState(0, 0, is24Hour = uiData.is24hourFormat)
    }
