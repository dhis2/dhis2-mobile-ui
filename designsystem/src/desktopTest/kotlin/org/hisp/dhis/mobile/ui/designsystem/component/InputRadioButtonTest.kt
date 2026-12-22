package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.hisp.dhis.mobile.ui.designsystem.theme.SurfaceColor
import org.junit.Rule
import org.junit.Test

class InputRadioButtonTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun shouldDisplayRadioInputCorrectly() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                itemSelected = selectedItem,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_LEGEND").assertDoesNotExist()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_SUPPORTING_TEXT").assertDoesNotExist()
    }

    @Test
    fun shouldAllowUserSelectionWhenEnabled() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                itemSelected = selectedItem,
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_1").performClick()
        rule.onNodeWithTag("RADIO_BUTTON_1").assertIsSelected()
    }

    @Test
    fun shouldNotAllowUserSelectionWhenDisabled() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                state = InputShellState.DISABLED,
                itemSelected = selectedItem,
                onItemSelected = {
                    selectedItem = it
                },
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_1").performClick()
        rule.onNodeWithTag("RADIO_BUTTON_1").assertIsNotSelected()
    }

    @Test
    fun shouldShowClearButtonWhenItemSelected() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                itemSelected = selectedItem,
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").assertExists()
    }

    @Test
    fun shouldHideClearButtonWhenNoItemIsSelected() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(null)
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").assertDoesNotExist()
    }

    @Test
    fun shouldHideClearButtonWhenDisabled() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                state = InputShellState.DISABLED,
                itemSelected = selectedItem,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                onItemSelected = {
                    selectedItem = it
                },
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").assertDoesNotExist()
    }

    @Test
    fun shouldClearSelectionWhenClearButtonIsClickedAndHideClearButton() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                modifier = Modifier.testTag("RADIO_BUTTON_INPUT"),
                itemSelected = selectedItem,
                onItemSelected = {
                    selectedItem = it
                },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").performClick()
        rule.onNodeWithTag("RADIO_BUTTON_0").assertIsNotSelected()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_CLEAR_BUTTON").assertDoesNotExist()
    }

    @Test
    fun shouldShowLegendCorrectly() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                legendData = LegendData(SurfaceColor.CustomGreen, "Legend"),
                onItemSelected = {},
                state = InputShellState.UNFOCUSED,
            )
        }

        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_LEGEND").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_LEGEND").assertHasNoClickAction()
    }

    @Test
    fun shouldShowSupportingTextCorrectly() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                )
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                supportingText = listOf(SupportingTextData("Supporting text", SupportingTextState.DEFAULT)),
                onItemSelected = {},
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("RADIO_BUTTON_INPUT_SUPPORTING_TEXT").assertExists()
    }

    @Test
    fun shouldSetValueFromBottomSheet() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                    RadioButtonData("3", selected = false, enabled = true, textInput = "Option 4"),
                    RadioButtonData("4", selected = false, enabled = true, textInput = "Option 5"),
                    RadioButtonData("5", selected = false, enabled = true, textInput = "Option 6"),
                    RadioButtonData("6", selected = false, enabled = true, textInput = "Option 7"),
                    RadioButtonData("7", selected = false, enabled = true, textInput = "Option 8"),
                    RadioButtonData("8", selected = false, enabled = true, textInput = "Option 9"),
                )
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                onItemSelected = {},
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("RADIO_BUTTON_INPUT").assertExists()
        rule.onNodeWithTag("INPUT_RADIO_BUTTON_DROPDOWN_TEXT").assertExists()
        rule.onNodeWithTag("INPUT_MULTI_SELECT_CLICKABLE").performClick()
        rule.onNodeWithTag("INPUT_OPTIONS_BOTTOM_SHEET").assertExists()
    }

    @Test
    fun shouldShowBottomSheetForLargeOptions() {
        rule.setContent {
            val radioButtonData =
                listOf(
                    RadioButtonData("0", selected = false, enabled = true, textInput = "Option 1"),
                    RadioButtonData("1", selected = false, enabled = true, textInput = "Option 2"),
                    RadioButtonData("2", selected = false, enabled = true, textInput = "Option 3"),
                    RadioButtonData("3", selected = false, enabled = true, textInput = "Option 4"),
                    RadioButtonData("4", selected = false, enabled = true, textInput = "Option 5"),
                    RadioButtonData("5", selected = false, enabled = true, textInput = "Option 6"),
                    RadioButtonData("6", selected = false, enabled = true, textInput = "Option 7"),
                    RadioButtonData("7", selected = false, enabled = true, textInput = "Option 8"),
                    RadioButtonData("8", selected = false, enabled = true, textInput = "Option 9"),
                )
            var selectedItem by remember {
                mutableStateOf<RadioButtonData?>(radioButtonData[0])
            }
            InputRadioButton(
                title = "Label",
                radioButtonData = radioButtonData,
                itemSelected = selectedItem,
                onItemSelected = { selectedItem = it },
                state = InputShellState.UNFOCUSED,
            )
        }
        rule.onNodeWithTag("INPUT_MULTI_SELECT_CLICKABLE").performClick()
        rule.onNodeWithTag("RADIO_BUTTON_2").performClick()
        rule.onNodeWithTag("OPTIONS_BOTTOM_SHEET_DONE_BUTTON").performClick()
        rule.onNodeWithTag("INPUT_RADIO_BUTTON_DROPDOWN_TEXT").assertTextEquals("Option 3")
    }
}
