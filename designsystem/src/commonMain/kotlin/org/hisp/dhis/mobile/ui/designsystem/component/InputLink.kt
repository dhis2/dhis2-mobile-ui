package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.open_link
import org.hisp.dhis.mobile.ui.designsystem.component.model.RegExValidations
import org.hisp.dhis.mobile.ui.designsystem.component.parameter.ParameterInputStyle
import org.jetbrains.compose.resources.stringResource

/**
 * DHIS2 Input link. Wraps DHIS · [BasicTextInput].
 * @param title: controls the text to be shown for the title.
 * @param state: Manages the InputShell state.
 * @param onLinkActionClick callback to when link button is clicked.
 * @param modifier allows a modifier to be passed externally.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown
 * @param legendData manages the legendComponent.
 * @param inputTextFieldValue manages the value of the text in the input field.
 * @param isRequiredField controls whether the field is mandatory or not.
 * @param autoCompleteList List of strings to be used for autocomplete dropdown.
 * @param onAutoCompleteItemSelected: gives access to the autocomplete item selection.
 * @param onImeActionClick gives access to the imeAction event.
 * @param onValueChange gives access to the onValueChange event.
 * @param onFocusChange gives access to the onFocusChange returns true if
 * item is focused.
 * @param imeAction controls the imeAction button to be shown.
 * @param showDeleteButton: controls whether the delete button is shown or not.
 */
@Composable
fun InputLink(
    title: String,
    state: InputShellState,
    onLinkActionClick: () -> Unit,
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
    val isValidUrl = RegExValidations.LINK.regex.matches(inputTextFieldValue?.text.orEmpty())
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
        keyboardOptions =
            KeyboardOptions(
                imeAction = imeAction,
                keyboardType = KeyboardType.Uri,
            ),
        modifier = modifier,
        testTag = "LINK",
        onFocusChange = onFocusChange,
        actionButton = {
            SquareIconButton(
                modifier = Modifier.testTag("LINK_BUTTON"),
                enabled = isButtonEnabled(inputStyle, isValidUrl, state),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = stringResource(Res.string.open_link),
                    )
                },
                onClick = onLinkActionClick,
            )
        },
        autoCompleteList = autoCompleteList,
        onAutoCompleteItemSelected = onAutoCompleteItemSelected,
        showDeleteButton = showDeleteButton,
    )
}

private fun isButtonEnabled(
    inputStyle: InputStyle,
    isValidUrl: Boolean,
    state: InputShellState,
) = when (inputStyle) {
    is ParameterInputStyle -> false
    else -> isValidUrl && state != InputShellState.DISABLED
}
