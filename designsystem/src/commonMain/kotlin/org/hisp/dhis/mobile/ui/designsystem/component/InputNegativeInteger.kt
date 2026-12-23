package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.model.RegExValidations

/**
 * DHIS2 Input negative Integer. Wraps DHIS · [BasicTextInput].
 * Only negative integers allowed.
 * @param title: controls the text to be shown for the title.
 * @param state: manages the InputShell state.
 * @param modifier: allows a modifier to be passed externally.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param inputTextFieldValue: manages the value of the text in the input field.
 * @param isRequiredField: controls whether the field is mandatory or not.
 * @param autoCompleteList: list of strings to be used for autocomplete dropdown.
 * @param onAutoCompleteItemSelected: gives access to the autocomplete item selection.
 * @param onImeActionClick: gives access to the imeAction event.
 * @param onValueChange: gives access to the onValueChange event.
 * @param onFocusChange: gives access to the onFocusChange returns true if
 * item is focused.
 * @param imeAction: controls the imeAction button to be shown.
 * @param showDeleteButton: controls whether the delete button is shown or not.
 */
@Composable
fun InputNegativeInteger(
    title: String,
    state: InputShellState,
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
    showDeleteButton: Boolean = true,
) {
    var inputValue by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(inputTextFieldValue ?: TextFieldValue()) }
    inputValue = TextFieldValue(inputValue.text.replaceFirst("-", ""), TextRange(inputValue.text.length), inputValue.composition)
    BasicTextInput(
        title = title,
        state = state,
        inputStyle = inputStyle,
        supportingText = supportingText,
        legendData = legendData,
        inputTextFieldValue = inputValue,
        isRequiredField = isRequiredField,
        onImeActionClick = onImeActionClick,
        onValueChange = {
            onValueChange?.invoke(TextFieldValue(if (it.text.startsWith("-") || it.text.isEmpty()) it.text else "-${it.text}"))
            inputValue = TextFieldValue(if (it.text.startsWith("-")) inputValue.text.replaceFirst("-", "") else it.text)
        },
        helperStyle = HelperStyle.WITH_HELPER_BEFORE,
        helper = "-",
        keyboardOptions = KeyboardOptions(imeAction = imeAction, keyboardType = KeyboardType.Number),
        allowedCharacters = RegExValidations.NEGATIVE_INTEGERS.regex,
        modifier = modifier,
        testTag = "NEGATIVE_INTEGER",
        onFocusChange = onFocusChange,
        autoCompleteList = autoCompleteList,
        onAutoCompleteItemSelected = onAutoCompleteItemSelected,
        showDeleteButton = showDeleteButton,
    )
}
