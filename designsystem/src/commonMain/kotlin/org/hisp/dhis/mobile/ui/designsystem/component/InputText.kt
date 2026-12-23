package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue

/**
 * DHIS2 Input Text. Wraps DHIS · [BasicTextInput].
 * @param title: controls the text to be shown for the title.
 * @param state: Manages the InputShell state.
 * @param modifier: allows a modifier to be passed externally.
 * @param supportingText: is a list of SupportingTextData that.
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param inputTextFieldValue: manages the value of the text in the input field.
 * @param isRequiredField: controls whether the field is mandatory or not.
 * @param onImeActionClick: gives access to the imeAction event.
 * @param onValueChange: gives access to the onValueChange event.
 * @param onFocusChange: gives access to the onFocusChange returns true if
 * item is focused.
 * @param autoCompleteList: List of strings to be used for autocomplete dropdown.
 * @param onAutoCompleteItemSelected: gives access to the autocomplete item selection.
 * @param imeAction: controls the imeAction button to be shown.
 * @param inputStyle: manages the InputShell style.
 * @param showDeleteButton: controls whether the delete button is shown or not.
 * @param contentType: optional autofill [ContentType] applied to the editable text field.
 */
@Composable
fun InputText(
    title: String,
    state: InputShellState,
    modifier: Modifier = Modifier,
    supportingText: List<SupportingTextData>? = null,
    legendData: LegendData? = null,
    inputTextFieldValue: TextFieldValue? = null,
    isRequiredField: Boolean = false,
    onImeActionClick: ((ImeAction) -> Unit)? = null,
    onValueChange: ((TextFieldValue?) -> Unit)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    autoCompleteList: List<String>? = null,
    onAutoCompleteItemSelected: ((String?) -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    showDeleteButton: Boolean = true,
    contentType: ContentType? = null,
) {
    BasicTextInput(
        title = title,
        state = state,
        autoCompleteList = autoCompleteList,
        supportingText = supportingText,
        legendData = legendData,
        inputTextFieldValue = inputTextFieldValue,
        isRequiredField = isRequiredField,
        onImeActionClick = onImeActionClick,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = modifier,
        testTag = "TEXT",
        onFocusChange = onFocusChange,
        onAutoCompleteItemSelected = onAutoCompleteItemSelected,
        inputStyle = inputStyle,
        showDeleteButton = showDeleteButton,
        contentType = contentType,
    )
}
