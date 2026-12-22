package org.hisp.dhis.showcaseapp.screens.actionInputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.DateTimeActionType
import org.hisp.dhis.mobile.ui.designsystem.component.InputDateTime
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.SelectableDates
import org.hisp.dhis.mobile.ui.designsystem.component.model.DateTimeTransformation
import org.hisp.dhis.mobile.ui.designsystem.component.model.DateTransformation
import org.hisp.dhis.mobile.ui.designsystem.component.model.TimeTransformation
import org.hisp.dhis.mobile.ui.designsystem.component.state.InputDateTimeData
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberInputDateTimeState

@Composable
fun InputDateTimeScreen() {
    ColumnScreenContainer(title = ActionInputs.INPUT_DATE_TIME.label) {
        var date by remember { mutableStateOf(TextFieldValue("2024-11-12", selection = TextRange(8))) }
        var time by remember { mutableStateOf(TextFieldValue("09:30")) }
        var dateTime by remember { mutableStateOf(TextFieldValue("1991-11-12T02:30")) }
        var dateTime24hour by remember { mutableStateOf(TextFieldValue("1991-11-12T19:30")) }

        var dateTimeInput by remember { mutableStateOf(TextFieldValue("09:30")) }
        var hour24time by remember { mutableStateOf(TextFieldValue("16:30")) }

        ColumnComponentContainer(subTitle = "Date Input (allowed dates from 01/09/2024 to 12/12/2025)") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = DateTransformation(),
                                actionType = DateTimeActionType.DATE,
                                selectableDates = SelectableDates("01092024", "12122025"),
                            ),
                        inputTextFieldValue = date,
                    ),
                onValueChange = { date = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "Time Input") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = TimeTransformation(),
                                actionType = DateTimeActionType.TIME,
                                allowsManualInput = false,
                            ),
                        inputTextFieldValue = dateTimeInput,
                    ),
                onValueChange = { dateTimeInput = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "24 hour format Time Input") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = TimeTransformation(),
                                actionType = DateTimeActionType.TIME,
                                is24hourFormat = true,
                            ),
                        inputTextFieldValue = hour24time,
                    ),
                onValueChange = { hour24time = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "12 hour format Time Input") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = TimeTransformation(),
                                actionType = DateTimeActionType.TIME,
                                is24hourFormat = false,
                            ),
                        inputTextFieldValue = time,
                    ),
                onValueChange = { time = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "Date-Time Input") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = DateTimeTransformation(),
                                actionType = DateTimeActionType.DATE_TIME,
                            ),
                        inputTextFieldValue = dateTime,
                    ),
                onValueChange = { dateTime = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "Date-Time Input 24 hour ") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = DateTimeTransformation(),
                                actionType = DateTimeActionType.DATE_TIME,
                                is24hourFormat = true,
                            ),
                        inputTextFieldValue = dateTime24hour,
                    ),
                onValueChange = { dateTime24hour = it ?: TextFieldValue() },
            )
        }

        ColumnComponentContainer(subTitle = "Disabled") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = DateTimeTransformation(),
                                actionType = DateTimeActionType.DATE_TIME,
                            ),
                        inputTextFieldValue = TextFieldValue(),
                        inputState = InputShellState.DISABLED,
                    ),
                onValueChange = {
                    // no-op
                },
            )
        }

        ColumnComponentContainer(subTitle = "Error") {
            InputDateTime(
                state =
                    rememberInputDateTimeState(
                        inputDateTimeData =
                            InputDateTimeData(
                                title = "label",
                                visualTransformation = DateTimeTransformation(),
                                actionType = DateTimeActionType.DATE_TIME,
                                isRequired = true,
                            ),
                        inputTextFieldValue = TextFieldValue(),
                        inputState = InputShellState.ERROR,
                    ),
                onValueChange = {
                    // no-op
                },
            )
        }
    }
}
