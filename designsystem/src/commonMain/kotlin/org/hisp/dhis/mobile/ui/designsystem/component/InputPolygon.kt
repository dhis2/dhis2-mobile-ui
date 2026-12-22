package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.clear
import org.hisp.dhis.mobile.designsystem.generated.resources.edit_polygon
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * DHIS2 Input polygon. Wraps DHIS · [InputShell].
 * @param title: controls the text to be shown for the title.
 * @param state: Manages the InputShell state.
 * @param inputStyle: manages the InputShell style.
 * @param supportingText: is a list of SupportingTextData that.
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param polygonText: controls the text to be shown for the polygon label.
 * @param addPolygonBtnText: controls the text to be shown for the add polygon button.
 * @param polygonAdded: controls whether the polygon is added or not.
 * @param isRequired: controls whether the field is mandatory or not.
 * @param modifier: allows a modifier to be passed externally.
 * @param onResetButtonClicked: callback to when reset button is clicked.
 * @param onUpdateButtonClicked: callback to when add button or edit icon is clicked.
 */
@Composable
fun InputPolygon(
    title: String,
    state: InputShellState = InputShellState.UNFOCUSED,
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    supportingText: List<SupportingTextData>? = null,
    legendData: LegendData? = null,
    polygonText: String? = provideStringResource("polygon_captured"),
    addPolygonBtnText: String = provideStringResource("add_polygon"),
    polygonAdded: Boolean = false,
    isRequired: Boolean = false,
    modifier: Modifier = Modifier,
    onResetButtonClicked: () -> Unit,
    onUpdateButtonClicked: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    InputShell(
        modifier =
            modifier
                .focusRequester(focusRequester)
                .testTag("INPUT_POLYGON"),
        title = title,
        state = state,
        isRequiredField = isRequired,
        legend = {
            legendData?.let {
                Legend(legendData, modifier.testTag("INPUT_POLYGON_LEGEND"))
            }
        },
        supportingText = supportingText,
        supportingTextTestTag = "INPUT_POLYGON_SUPPORTING_TEXT",
        inputField = {
            if (polygonAdded) {
                Text(
                    modifier = Modifier.focusable(),
                    text = polygonText!!,
                    style =
                        MaterialTheme.typography.bodyLarge.copy(
                            color =
                                if (state != InputShellState.DISABLED) {
                                    DHIS2Theme.colorScheme.onSurface
                                } else {
                                    DHIS2Theme.extendedColors.onDisabledSurface
                                },
                        ),
                )
            } else {
                Button(
                    state =
                        ButtonState(
                            text = addPolygonBtnText,
                            enabled = state != InputShellState.DISABLED,
                            style = ButtonStyle.KEYBOARDKEY,
                            colorStyle = ColorStyle.DEFAULT,
                        ),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.AddLocationAlt,
                            contentDescription = null,
                            tint =
                                if (state !=
                                    InputShellState.DISABLED
                                ) {
                                    DHIS2Theme.colorScheme.primary
                                } else {
                                    DHIS2Theme.extendedColors.onDisabledSurface
                                },
                        )
                    },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(end = Spacing.Spacing12, top = Spacing.Spacing8, bottom = Spacing.Spacing8)
                            .focusable()
                            .testTag("INPUT_POLYGON_ADD_BUTTON"),
                    onClick = {
                        focusRequester.requestFocus()
                        onUpdateButtonClicked.invoke()
                    },
                )
            }
        },
        primaryButton =
            if (polygonAdded && state != InputShellState.DISABLED) {
                {
                    IconButton(
                        modifier = Modifier.testTag("INPUT_POLYGON_RESET_BUTTON"),
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Cancel,
                                contentDescription = stringResource(Res.string.clear),
                            )
                        },
                        onClick = {
                            focusRequester.requestFocus()
                            onResetButtonClicked.invoke()
                        },
                    )
                }
            } else {
                null
            },
        secondaryButton =
            if (polygonAdded && state != InputShellState.DISABLED) {
                {
                    SquareIconButton(
                        modifier = Modifier.testTag("INPUT_POLYGON_EDIT_BUTTON"),
                        enabled = true,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.EditLocationAlt,
                                contentDescription = stringResource(Res.string.edit_polygon),
                            )
                        },
                        onClick = {
                            focusRequester.requestFocus()
                            onUpdateButtonClicked.invoke()
                        },
                    )
                }
            } else {
                null
            },
        inputStyle = inputStyle,
    )
}
