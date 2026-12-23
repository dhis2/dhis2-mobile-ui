package org.hisp.dhis.showcaseapp.screens.buttons

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColorStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.RowComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.Title
import org.hisp.dhis.showcaseapp.screens.previews.ButtonPreview
import org.hisp.dhis.showcaseapp.screens.previews.ButtonPreviewWithIcon

@Composable
fun ButtonScreen() {
    ColumnScreenContainer(title = ButtonScreens.BUTTON.label) {
        ColumnComponentContainer(subTitle = "Filled") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.FILLED)
                ButtonPreview("Label", ButtonStyle.FILLED, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED)
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED, false)
            }
        }

        ColumnComponentContainer(subTitle = "Outlined") {
            RowComponentContainer {
                ButtonPreview("Label")
                ButtonPreview("Label", ButtonStyle.OUTLINED, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label")
                ButtonPreviewWithIcon("Label", ButtonStyle.OUTLINED, false)
            }
        }

        ColumnComponentContainer(subTitle = "Text") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.TEXT)
                ButtonPreview("Label", ButtonStyle.TEXT, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT)
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT, false)
            }
        }

        ColumnComponentContainer(subTitle = "Elevated") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.ELEVATED)
                ButtonPreview("Label", ButtonStyle.ELEVATED, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.ELEVATED)
                ButtonPreviewWithIcon("Label", ButtonStyle.ELEVATED, false)
            }
        }

        ColumnComponentContainer(subTitle = "Tonal") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.TONAL)
                ButtonPreview("Label", ButtonStyle.TONAL, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.TONAL)
                ButtonPreviewWithIcon("Label", ButtonStyle.TONAL, false)
            }
        }

        ColumnComponentContainer(subTitle = "Keyboard") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.KEYBOARDKEY)
                ButtonPreview("Label", ButtonStyle.KEYBOARDKEY, false)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.KEYBOARDKEY)
                ButtonPreviewWithIcon("Label", ButtonStyle.KEYBOARDKEY, false)
            }
        }

        Title("Error Buttons")
        ColumnComponentContainer(subTitle = "Filled") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.FILLED, true, ColorStyle.ERROR)
                ButtonPreview("Label", ButtonStyle.FILLED, false, ColorStyle.ERROR)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED, true, ColorStyle.ERROR)
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED, false, ColorStyle.ERROR)
            }
        }

        ColumnComponentContainer(subTitle = "Outlined") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.OUTLINED, true, ColorStyle.ERROR)
                ButtonPreview("Label", ButtonStyle.OUTLINED, false, ColorStyle.ERROR)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.OUTLINED, true, ColorStyle.ERROR)
                ButtonPreviewWithIcon("Label", ButtonStyle.OUTLINED, false, ColorStyle.ERROR)
            }
        }

        ColumnComponentContainer(subTitle = "Text") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.TEXT, true, ColorStyle.ERROR)
                ButtonPreview("Label", ButtonStyle.TEXT, false, ColorStyle.ERROR)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT, true, ColorStyle.ERROR)
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT, false, ColorStyle.ERROR)
            }
        }

        Title("Warning Buttons")
        ColumnComponentContainer(subTitle = "Filled") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.FILLED, true, ColorStyle.WARNING)
                ButtonPreview("Label", ButtonStyle.FILLED, false, ColorStyle.WARNING)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED, true, ColorStyle.WARNING)
                ButtonPreviewWithIcon("Label", ButtonStyle.FILLED, false, ColorStyle.WARNING)
            }
        }

        ColumnComponentContainer(subTitle = "Outlined") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.OUTLINED, true, ColorStyle.WARNING)
                ButtonPreview("Label", ButtonStyle.OUTLINED, false, ColorStyle.WARNING)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.OUTLINED, true, ColorStyle.WARNING)
                ButtonPreviewWithIcon("Label", ButtonStyle.OUTLINED, false, ColorStyle.WARNING)
            }
        }

        ColumnComponentContainer(subTitle = "Text") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.TEXT, true, ColorStyle.WARNING)
                ButtonPreview("Label", ButtonStyle.TEXT, false, ColorStyle.WARNING)
            }
            RowComponentContainer {
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT, true, ColorStyle.WARNING)
                ButtonPreviewWithIcon("Label", ButtonStyle.TEXT, false, ColorStyle.WARNING)
            }
        }

        Title("Overridden text color Buttons")
        ColumnComponentContainer(subTitle = "Text colors") {
            RowComponentContainer {
                ButtonPreview("Label", ButtonStyle.TEXT, true, textColor = Color(0xFF862F75))
            }
            RowComponentContainer(title = "Disabled") {
                ButtonPreview("Label", ButtonStyle.TEXT, false, textColor = Color(0xFF862F75))
            }
            RowComponentContainer(title = "On primary", modifier = Modifier.background(MaterialTheme.colorScheme.primary)) {
                ButtonPreview("Label", ButtonStyle.TEXT, true, textColor = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
