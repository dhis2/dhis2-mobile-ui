package org.hisp.dhis.showcaseapp.screens.buttons

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonBlock
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.TextButtonSelector
import org.hisp.dhis.mobile.ui.designsystem.component.Title
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource

@Composable
fun ButtonBlockScreen() {
    ColumnScreenContainer(title = ButtonScreens.BUTTON_BLOCK.label) {
        ColumnComponentContainer(subTitle = "One button style") {
            ButtonBlock(
                primaryButton = {
                    Button(
                        state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.KEYBOARDKEY),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Button",
                            )
                        },
                        onClick = {
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
        }

        ColumnComponentContainer(subTitle = "Two button style") {
            ButtonBlock(
                primaryButton = {
                    Button(
                        state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.KEYBOARDKEY),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Button",
                            )
                        },
                        onClick = {
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                secondaryButton = {
                    Button(
                        state = ButtonState(text = "Label", enabled = true, style = ButtonStyle.KEYBOARDKEY),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Button",
                            )
                        },
                        onClick = {
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
        }

        Title("Text Button Selectors")

        ColumnComponentContainer(subTitle = "Enabled") {
            TextButtonSelector(
                firstOptionText = provideStringResource("date_birth"),
                onClickFirstOption = {},
                middleText = provideStringResource("or"),
                secondOptionText = provideStringResource("age"),
                onClickSecondOption = {},
            )
        }

        ColumnComponentContainer(subTitle = "Disabled") {
            TextButtonSelector(
                enabled = false,
                firstOptionText = provideStringResource("date_birth"),
                onClickFirstOption = {},
                middleText = provideStringResource("or"),
                secondOptionText = provideStringResource("age"),
                onClickSecondOption = {},
            )
        }
    }
}
