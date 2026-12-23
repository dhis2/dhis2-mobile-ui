package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.parameter.ParameterInputStyle

/**
 * DHIS2 Input QR Code. Wraps DHIS · [BasicTextInput].
 * @param title: controls the text to be shown for the title.
 * @param state: Manages the InputShell state.
 * @param onQRButtonClick: gives access to the action button event.
 * @param modifier: allows a modifier to be passed externally.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that.
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param inputTextFieldValue: manages the value of the text in the input field.
 * @param isRequiredField: controls whether the field is mandatory or not.
 * @param autoCompleteList: List of strings to be used for autocomplete dropdown.
 * @param onAutoCompleteItemSelected: gives access to the autocomplete item selection.
 * @param onImeActionClick: gives access to the imeAction event.
 * @param onValueChange: gives access to the onValueChange event.
 * @param onFocusChange: gives access to the onFocusChange returns true if
 * item is focused,
 * @param imeAction: controls the imeAction button to be shown.
 * @param displayQRCapturedIcon: controls if should change button icon when text is not empty.
 * @param showDeleteButton: controls whether the delete button is shown or not.
 */
@Composable
fun InputQRCode(
    title: String,
    state: InputShellState,
    onQRButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    supportingText: List<SupportingTextData>? = null,
    legendData: LegendData? = null,
    inputTextFieldValue: TextFieldValue? = null,
    isRequiredField: Boolean = false,
    autoCompleteList: List<String>? = null,
    onAutoCompleteItemSelected: ((String?) -> Unit)? = null,
    onImeActionClick: ((ImeAction) -> Unit)? = null,
    onValueChange: ((TextFieldValue?) -> Unit)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    displayQRCapturedIcon: Boolean = true,
    showDeleteButton: Boolean = true,
) {
    val actionButtonIconVector =
        if (!inputTextFieldValue?.text.isNullOrEmpty() && displayQRCapturedIcon) {
            Icons.Outlined.QrCode2
        } else {
            Icons.Outlined.QrCodeScanner
        }

    BasicTextInput(
        title = title,
        state = state,
        inputStyle = inputStyle,
        supportingText = supportingText,
        legendData = legendData,
        inputTextFieldValue = inputTextFieldValue,
        isRequiredField = isRequiredField,
        onImeActionClick = onImeActionClick,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = modifier,
        testTag = "QR_CODE",
        onFocusChange = onFocusChange,
        actionButton = {
            SquareIconButton(
                modifier = Modifier.testTag("INPUT_QR_CODE_BUTTON"),
                enabled = isButtonEnabled(inputStyle, state, inputTextFieldValue?.text),
                icon = {
                    Icon(
                        imageVector = actionButtonIconVector,
                        contentDescription = null,
                    )
                },
                onClick = onQRButtonClick,
            )
        },
        autoCompleteList = autoCompleteList,
        onAutoCompleteItemSelected = onAutoCompleteItemSelected,
        showDeleteButton = showDeleteButton,
    )
}

private fun isButtonEnabled(
    inputStyle: InputStyle,
    state: InputShellState,
    inputText: String?,
) = when (inputStyle) {
    is ParameterInputStyle -> inputText.isNullOrEmpty()
    else -> state != InputShellState.DISABLED
}
