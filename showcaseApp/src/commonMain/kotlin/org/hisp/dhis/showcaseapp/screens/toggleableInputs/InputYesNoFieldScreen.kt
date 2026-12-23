package org.hisp.dhis.showcaseapp.screens.toggleableInputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.InputYesNoField
import org.hisp.dhis.mobile.ui.designsystem.component.InputYesNoFieldValues
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextData
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextState

@Composable
fun InputYesNoFieldScreen() {
    var selectedItem by remember {
        mutableStateOf<InputYesNoFieldValues?>(null)
    }

    var selectedItem1 by remember {
        mutableStateOf<InputYesNoFieldValues?>(InputYesNoFieldValues.YES)
    }

    var selectedItemError by remember {
        mutableStateOf<InputYesNoFieldValues?>(null)
    }

    ColumnScreenContainer(title = ToggleableInputs.INPUT_YES_NO_FIELD.label) {
        ColumnComponentContainer(subTitle = "Basic state") {
            InputYesNoField(
                title = "Label",
                itemSelected = selectedItem,
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        ColumnComponentContainer(subTitle = "Selected state") {
            InputYesNoField(
                title = "Label",
                itemSelected = selectedItem1,
                onItemSelected = {
                    selectedItem1 = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }

        ColumnComponentContainer(subTitle = "Error state") {
            InputYesNoField(
                title = "Label",
                state = InputShellState.ERROR,
                supportingText = listOf(SupportingTextData("Error text", SupportingTextState.ERROR)),
                itemSelected = selectedItemError,
                onItemSelected = {
                    selectedItemError = it
                },
            )
        }

        ColumnComponentContainer(subTitle = "Disabled state") {
            InputYesNoField(
                title = "Label",
                state = InputShellState.DISABLED,
                onItemSelected = {
                },
            )
        }
    }
}
