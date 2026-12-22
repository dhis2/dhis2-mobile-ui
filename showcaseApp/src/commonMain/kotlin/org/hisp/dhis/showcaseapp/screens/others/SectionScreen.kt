package org.hisp.dhis.showcaseapp.screens.others

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.InputText
import org.hisp.dhis.mobile.ui.designsystem.component.Section
import org.hisp.dhis.mobile.ui.designsystem.component.SectionState
import org.hisp.dhis.showcaseapp.screens.previews.LOREM
import org.hisp.dhis.showcaseapp.screens.previews.LOREM_MEDIUM
import org.hisp.dhis.showcaseapp.screens.previews.LOREM_SHORT

@Composable
fun SectionScreen() {
    ColumnScreenContainer(title = "Section Header component") {
        ColumnComponentContainer(subTitle = "Collapsible header") {
            Section(
                title = "Section title",
                description = null,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.CLOSE,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.CLOSE,
                errorCount = 2,
                warningCount = 1,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM_SHORT,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.CLOSE,
                errorCount = 2,
                warningCount = 1,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM_MEDIUM,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.CLOSE,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title Section title Section title Section title Section title",
                description = null,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.CLOSE,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
        }

        ColumnComponentContainer(subTitle = "Flat header") {
            Section(
                title = "Section title",
                description = null,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.FIXED,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.FIXED,
                errorCount = 2,
                warningCount = 1,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM_SHORT,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.FIXED,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title",
                description = LOREM_MEDIUM,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.FIXED,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
            Section(
                title = "Section title Section title Section title Section title Section title",
                description = LOREM_MEDIUM,
                completedFields = 2,
                totalFields = 3,
                state = SectionState.FIXED,
                errorCount = 0,
                warningCount = 0,
                content = { TestingFields() },
                onNextSection = { },
                onSectionClick = { },
            )
        }
    }
}

@Composable
private fun TestingFields() {
    var inputValue1 by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue("Input")) }
    var inputValue2 by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var inputValue3 by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    InputText(
        title = "Label",
        inputTextFieldValue = inputValue1,
        onValueChange = { inputValue1 = it ?: TextFieldValue() },
        state = InputShellState.UNFOCUSED,
    )
    InputText(
        title = "Label",
        inputTextFieldValue = inputValue2,
        onValueChange = { inputValue2 = it ?: TextFieldValue() },
        state = InputShellState.UNFOCUSED,
    )
    InputText(
        title = "Label",
        inputTextFieldValue = inputValue3,
        onValueChange = { inputValue3 = it ?: TextFieldValue() },
        state = InputShellState.UNFOCUSED,
    )
}
