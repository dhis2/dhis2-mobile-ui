package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing

/**
 * DHIS2 Input Yes Only Switch. Wraps DHIS · [InputShell].
 * @param title: the label to be displayed.
 * @param state: Manages the InputShell state.
 * @param isChecked: whether the switch is selected or not.
 * @param onClick: will be called when the user taps the radio button.
 * @param modifier: allows a modifier to be passed externally.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param isRequired: controls whether the field is mandatory or not.
 */
@Composable
fun InputYesOnlySwitch(
    title: String,
    state: InputShellState,
    isChecked: Boolean,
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
                }.testTag("INPUT_YES_ONLY_SWITCH"),
        isRequiredField = isRequired,
        title = "",
        state = state,
        legend = {
            legendData?.let {
                Legend(legendData, modifier.testTag("INPUT_YES_ONLY_SWITCH_LEGEND"))
            }
        },
        supportingText = supportingText,
        supportingTextTestTag = "INPUT_YES_ONLY_SWITCH_SUPPORTING_TEXT",
        inputField = {
            Row(
                modifier =
                    Modifier
                        .focusable()
                        .fillMaxWidth()
                        .padding(end = Spacing.Spacing12, bottom = Spacing.Spacing4),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Title(
                    text = title,
                    textColor = indicatorColor,
                )
                Switch(
                    isChecked = isChecked,
                    enabled = state != InputShellState.DISABLED,
                    onCheckedChange = {
                        focusRequester.requestFocus()
                        onClick.invoke(it)
                    },
                )
            }
        },
        inputStyle = inputStyle,
    )
}
