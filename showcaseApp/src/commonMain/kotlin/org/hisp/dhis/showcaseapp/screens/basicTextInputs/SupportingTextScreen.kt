package org.hisp.dhis.showcaseapp.screens.basicTextInputs

import androidx.compose.runtime.Composable
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingText
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextState
import org.hisp.dhis.showcaseapp.screens.previews.LOREM

@Composable
fun SupportingTextScreen() {
    ColumnScreenContainer(title = BasicTextInputs.SUPPORTING_TEXT.label) {
        ColumnComponentContainer(subTitle = "Standard Supporting Text") {
            SupportingText("Supporting Text")
        }
        ColumnComponentContainer(subTitle = "Standard Warning Supporting Text") {
            SupportingText("Supporting Text", state = SupportingTextState.WARNING)
        }
        ColumnComponentContainer(subTitle = "Standard Error Supporting Text") {
            SupportingText("Supporting Text", state = SupportingTextState.ERROR)
        }
        ColumnComponentContainer(subTitle = "Overflow Default Supporting Text") {
            SupportingText(LOREM)
        }
        ColumnComponentContainer(subTitle = "Overflow Warning Supporting Text") {
            SupportingText(LOREM, state = SupportingTextState.WARNING)
        }
        ColumnComponentContainer(subTitle = "Overflow Error Supporting Text") {
            SupportingText(LOREM, state = SupportingTextState.ERROR)
        }
    }
}
