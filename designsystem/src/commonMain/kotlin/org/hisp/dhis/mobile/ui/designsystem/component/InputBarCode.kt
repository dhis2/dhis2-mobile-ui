package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.parameter.ParameterInputStyle
import org.hisp.dhis.mobile.ui.designsystem.resource.provideDHIS2Icon

/**
 * DHIS2 Input QR Code. Wraps DHIS · [BasicTextInput].
 * @param title: controls the text to be shown for the title.
 * @param onActionButtonClick: gives access to the action button event.
 * @param modifier: allows a modifier to be passed externally.
 * @param state: Manages the InputShell state.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param inputTextFieldValue: manages the value of the text in the input field.
 * @param isRequiredField: controls whether the field is mandatory or not.
 * @param autoCompleteList: a list of strings to be used for autocomplete functionality.
 * @param onAutoCompleteItemSelected: gives access to the autocomplete item selection.
 * @param onImeActionClick: gives access to the imeAction event.
 * @param onValueChange: gives access to the onValueChange event.
 * @param onFocusChange: gives access to the onFocusChange returns true if
 * item is focused.
 * @param imeAction: controls the imeAction button to be shown.
 * @param inputStyle: manages the InputShell style.
 * @param showDeleteButton: controls whether the delete button is shown or not.
 */
@Composable
fun InputBarCode(
    title: String,
    onActionButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: InputShellState = InputShellState.UNFOCUSED,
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
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    showDeleteButton: Boolean = true,
) {
    val actionButtonIconVector =
        mutableStateOf(if (inputTextFieldValue?.text.isNullOrEmpty()) "material_barcode_scanner" else "material_barcode")
    BasicTextInput(
        title = title,
        state = state,
        supportingText = supportingText,
        legendData = legendData,
        inputTextFieldValue = inputTextFieldValue,
        isRequiredField = isRequiredField,
        onImeActionClick = onImeActionClick,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = modifier,
        testTag = "BAR_CODE",
        onFocusChange = onFocusChange,
        actionButton = {
            SquareIconButton(
                modifier = Modifier.testTag("INPUT_BAR_CODE_BUTTON"),
                enabled = isButtonEnabled(inputStyle, state, inputTextFieldValue?.text),
                icon = {
                    Icon(
                        painter = provideDHIS2Icon(actionButtonIconVector.value),
                        contentDescription = null,
                    )
                },
                onClick = onActionButtonClick,
            )
        },
        autoCompleteList = autoCompleteList,
        onAutoCompleteItemSelected = onAutoCompleteItemSelected,
        inputStyle = inputStyle,
        showDeleteButton = showDeleteButton,
    )
}

private fun isButtonEnabled(
    inputStyle: InputStyle,
    state: InputShellState,
    inputText: String?,
) = when (inputStyle) {
    is ParameterInputStyle -> inputText.isNullOrEmpty()
    else -> {
        (state == InputShellState.DISABLED && !inputText.isNullOrEmpty()) ||
            state != InputShellState.DISABLED
    }
}
