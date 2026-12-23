package org.hisp.dhis.mobile.ui.designsystem

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonState
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColorStyle
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.RowComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.SubTitle
import org.hisp.dhis.mobile.ui.designsystem.component.Title
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.junit.Rule
import org.junit.Test

class ButtonSnapshotTest {
    @get:Rule
    val paparazzi = paparazzi()

    @Test
    fun launchButtonSnapshot() {
        paparazzi.themedSnapshots {
            ColumnScreenContainer {
                Title(text = "Buttons")
                ButtonSection("Filled", ButtonStyle.FILLED)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Outlined", ButtonStyle.OUTLINED)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Text", ButtonStyle.TEXT)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Elevated", ButtonStyle.ELEVATED)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Tonal", ButtonStyle.TONAL)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Keyboard", ButtonStyle.KEYBOARDKEY)

                Title(text = "Error Buttons")
                ButtonSection("Filled", ButtonStyle.FILLED, ColorStyle.ERROR)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Outlined", ButtonStyle.OUTLINED, ColorStyle.ERROR)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Text", ButtonStyle.TEXT, ColorStyle.ERROR)
                Spacer(Modifier.size(Spacing.Spacing18))

                Title(text = "Warning Buttons")
                ButtonSection("Filled", ButtonStyle.FILLED, ColorStyle.WARNING)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Outlined", ButtonStyle.OUTLINED, ColorStyle.WARNING)
                Spacer(Modifier.size(Spacing.Spacing18))
                ButtonSection("Text", ButtonStyle.TEXT, ColorStyle.WARNING)
            }
        }
    }
}

@Composable
private fun ButtonSection(
    title: String,
    style: ButtonStyle,
    colorStyle: ColorStyle = ColorStyle.DEFAULT,
) {
    SubTitle(text = title)
    RowComponentContainer {
        LabelButton(style, colorStyle, enabled = true, withIcon = false)
        LabelButton(style, colorStyle, enabled = false, withIcon = false)
    }
    RowComponentContainer {
        LabelButton(style, colorStyle, enabled = true, withIcon = true)
        LabelButton(style, colorStyle, enabled = false, withIcon = true)
    }
}

@Composable
private fun LabelButton(
    style: ButtonStyle,
    colorStyle: ColorStyle,
    enabled: Boolean,
    withIcon: Boolean,
) {
    Button(
        state = ButtonState(text = "Label", enabled = enabled, style = style, colorStyle = colorStyle),
        icon =
            if (withIcon) {
                {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Button",
                    )
                }
            } else {
                null
            },
        onClick = {},
    )
}
