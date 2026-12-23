package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing

/**
 * DHIS2 Input Yes Only Check box. Wraps DHIS · [InputShell].
 * @param checkBoxData data class [CheckBoxData] used for checkbox to be displayed.
 * @param state: Manages the InputShell state.
 * @param onClick will be called when the user taps the check box.
 * @param modifier: allows a modifier to be passed externally.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param isRequired: controls whether the field is mandatory or not.
 */
@Composable
fun InputYesOnlyCheckBox(
    checkBoxData: CheckBoxData,
    state: InputShellState,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    supportingText: List<SupportingTextData>? = null,
    legendData: LegendData? = null,
    isRequired: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }

    var isFocused by remember { mutableStateOf<Boolean?>(null) }
    val indicatorColor =
        when {
            isFocused == null -> InputShellState.UNFOCUSED.themedColor
            isFocused == true &&
                state != InputShellState.ERROR &&
                state != InputShellState.WARNING -> InputShellState.FOCUSED.themedColor
            else -> state.themedColor
        }
    InputShell(
        modifier =
            modifier
                .focusRequester(focusRequester)
                .onFocusChanged {
                    isFocused = it.isFocused
                }.testTag("INPUT_YES_ONLY_CHECKBOX"),
        isRequiredField = isRequired,
        title = "",
        state = state,
        legend = {
            legendData?.let {
                Legend(legendData, modifier.testTag("INPUT_YES_ONLY_CHECKBOX_LEGEND"))
            }
        },
        supportingText = supportingText,
        supportingTextTestTag = "INPUT_YES_ONLY_CHECKBOX_SUPPORTING_TEXT",
        inputField = {
            CheckBox(
                modifier =
                    Modifier
                        .offset(x = -Spacing.Spacing8),
                checkBoxData =
                    CheckBoxData(
                        uid = checkBoxData.uid,
                        checked = checkBoxData.checked,
                        enabled = if (state == InputShellState.DISABLED) false else checkBoxData.enabled,
                        textInput = checkBoxData.textInput,
                    ),
                onCheckedChange = {
                    focusRequester.requestFocus()
                    onClick.invoke(it)
                },
            )
        },
        inputStyle = inputStyle,
    )
}
