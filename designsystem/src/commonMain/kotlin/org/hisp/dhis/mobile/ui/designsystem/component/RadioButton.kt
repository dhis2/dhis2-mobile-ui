package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.InternalSizeValues
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.hisp.dhis.mobile.ui.designsystem.theme.customRippleConfiguration
import org.hisp.dhis.mobile.ui.designsystem.theme.hoverPointerIcon

/**
 * DHIS2 radio button with or without text. Wraps Material 3 [RadioButton].
 *
 * @param radioButtonData Contains all data for controlling the inner state of the component. It's parameters are uid for
 * identifying the component, selected for controlling which option is selected, enabled controls if the component is
 * clickable and textInput displaying the option text.
 * @param onClick Will be called when the user clicks the button.
 *
 */
@Composable
fun RadioButton(
    radioButtonData: RadioButtonData,
    onClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = if (radioButtonData.enabled) remember { MutableInteractionSource() } else MutableInteractionSource()
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Spacing0, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .focusable()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        if (radioButtonData.enabled) {
                            onClick.invoke(!radioButtonData.selected)
                        }
                    },
                    enabled = radioButtonData.enabled,
                ),
    ) {
        CompositionLocalProvider(LocalRippleConfiguration provides customRippleConfiguration()) {
            RadioButton(
                selected = radioButtonData.selected,
                onClick = {
                    if (radioButtonData.enabled) {
                        onClick.invoke(!radioButtonData.selected)
                    }
                },
                enabled = radioButtonData.enabled,
                interactionSource = interactionSource,
                modifier =
                    Modifier
                        .size(InternalSizeValues.Size40)
                        .hoverPointerIcon(radioButtonData.enabled)
                        .testTag("RADIO_BUTTON_${radioButtonData.uid}"),
                colors =
                    RadioButtonDefaults.colors(
                        selectedColor = DHIS2Theme.colorScheme.primary,
                        unselectedColor = DHIS2Theme.colorScheme.outline,
                        disabledSelectedColor = DHIS2Theme.extendedColors.onDisabledSurface,
                        disabledUnselectedColor = DHIS2Theme.extendedColors.onDisabledSurface,
                    ),
            )
        }

        if (!radioButtonData.textInput.isNullOrBlank()) {
            Text(
                modifier =
                    Modifier
                        .padding(top = Spacing.Spacing8, bottom = Spacing.Spacing8)
                        .hoverPointerIcon(radioButtonData.enabled),
                text = radioButtonData.textInput,
                color =
                    if (radioButtonData.enabled) {
                        DHIS2Theme.colorScheme.onSurface
                    } else {
                        DHIS2Theme.extendedColors.onDisabledSurface
                    },
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

/**
* DHIS2 radio button block.
*
* @param orientation Controls how the radio buttons will be displayed, HORIZONTAL for rows or
* VERTICAL for columns.
* @param content Contains all the data that will be displayed, the list type is RadioButtonData,
* this data class contains all data for [RadioButton] composable.
 * @param itemSelected controls which item is selected.
* @param onItemSelected is a callback to notify which item has changed into the block.
*/
@Composable
fun RadioButtonBlock(
    orientation: Orientation,
    content: List<RadioButtonData>,
    itemSelected: RadioButtonData?,
    onItemSelected: (RadioButtonData) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (orientation == Orientation.HORIZONTAL) {
        FlowRowComponentsContainer(
            title = null,
            spacing = Spacing.Spacing16,
            modifier = modifier,
            content = {
                content.forEach { radioButtonData ->
                    RadioButton(
                        RadioButtonData(
                            radioButtonData.uid,
                            if (radioButtonData.enabled) radioButtonData == itemSelected else radioButtonData.selected,
                            radioButtonData.enabled,
                            radioButtonData.textInput,
                        ),
                        onClick = {
                            onItemSelected.invoke(radioButtonData)
                        },
                    )
                }
            },
        )
    } else {
        FlowColumnComponentsContainer(
            title = null,
            spacing = Spacing.Spacing0,
            modifier = modifier,
            content = {
                content.forEach { radioButtonData ->
                    RadioButton(
                        RadioButtonData(
                            radioButtonData.uid,
                            if (radioButtonData.enabled) radioButtonData == itemSelected else radioButtonData.selected,
                            radioButtonData.enabled,
                            radioButtonData.textInput,
                        ),
                        onClick = {
                            onItemSelected.invoke(radioButtonData)
                        },
                    )
                }
            },
        )
    }
}

/**
 * Data model used for DHIS2  [RadioButton] component.
 * @param uid for item.
 * @param enabled Controls the enabled state of the component. When `false`, this button will not be
 * clickable and will appear disabled to accessibility services.
 * @param selected whether the item is checked or not.
 * @param textInput the text to be displayed.
 */
data class RadioButtonData(
    override val uid: String,
    override val selected: Boolean,
    override val enabled: Boolean,
    override val textInput: AnnotatedString?,
) : OptionData(uid, selected, enabled, textInput) {
    constructor(uid: String, selected: Boolean, enabled: Boolean, textInput: String) : this(
        uid = uid,
        selected = selected,
        enabled = enabled,
        textInput = AnnotatedString(textInput),
    )
}
