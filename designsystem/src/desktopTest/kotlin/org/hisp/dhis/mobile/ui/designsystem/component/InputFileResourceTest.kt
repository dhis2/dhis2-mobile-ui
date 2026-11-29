package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AUDIO_PLAYER_PLAY_BUTTON_TEST_TAG
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AUDIO_PLAYER_TIME_TEST_TAG
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AudioPlayerBar
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FILE_PREVIEW_PLACEHOLDER_TEST_TAG
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewPlaceholder
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class InputFileResourceTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun shouldShowLoaderAfterUploadFile() {
        rule.setContent {
            var state by remember { mutableStateOf(UploadFileState.LOADED) }

            InputFileResource(
                title = "Label",
                buttonText = provideStringResource("add_file"),
                fileName = "filename.extension",
                fileWeight = "524kb",
                uploadFileState = state,
                onSelectFile = {},
                onUploadFile = { state = UploadFileState.UPLOADING },
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_BUTTON_TEST_TAG).performClick()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + PROGRESS_INDICATOR_TEST_TAG).assertExists()
    }

    @Test
    fun shouldShowClearButtonAndHelperWhenFileIsSelected() {
        val testFileName = "filename.extension"
        val testFileWeight = "524kb"

        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = provideStringResource("add_file"),
                fileName = testFileName,
                fileWeight = testFileWeight,
                uploadFileState = UploadFileState.LOADED,
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assertExists()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_WEIGHT_TEST_TAG).assertExists()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assert(hasText(testFileName))
    }

    @Test
    fun shouldDisplayButtonWithCustomText() {
        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = "select a file",
                fileName = "filename.extension",
                fileWeight = "524kb",
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG).assertExists()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG).assert(hasText("select a file"))
    }

    @Test
    fun shouldChangeFileNameAndFileWeightAfterModifyIt() {
        val newFileName = "test_file"
        val newFileWeight = "512gb"

        rule.setContent {
            var state by remember { mutableStateOf(UploadFileState.LOADED) }

            var testFileName by rememberSaveable { mutableStateOf("filename.extension") }
            var testFileWeight by rememberSaveable { mutableStateOf("524kb") }

            InputFileResource(
                title = "Label",
                buttonText = provideStringResource("add_file"),
                fileName = testFileName,
                fileWeight = testFileWeight,
                uploadFileState = state,
                onSelectFile = {
                    testFileName = newFileName
                    testFileWeight = newFileWeight
                    state = UploadFileState.LOADED
                },
                onUploadFile = {
                },
                onClear = {
                    state = UploadFileState.ADD
                },
            )
        }
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assert(hasText("filename.extension"))
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_WEIGHT_TEST_TAG).assert(hasText(" 524kb"))
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + CLEAR_BUTTON_TEST_TAG).performClick()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG).performClick()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assert(hasText("test_file"))
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_WEIGHT_TEST_TAG).assert(hasText(" 512gb"))
    }

    @Test
    fun shouldAppearIconTextButtonWhenUploadIsCancelled() {
        rule.setContent {
            var state by remember { mutableStateOf(UploadFileState.LOADED) }

            InputFileResource(
                title = "Label",
                buttonText = "add file",
                fileName = "filename.extension",
                fileWeight = "524kb",
                uploadFileState = state,
                onSelectFile = {},
                onUploadFile = {},
                onClear = {
                    state = UploadFileState.ADD
                },
            )
        }
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + CLEAR_BUTTON_TEST_TAG).assertExists()

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + CLEAR_BUTTON_TEST_TAG).performClick()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG).assertExists()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG).assert(hasText("add file"))
    }

    @Test
    fun shouldShowPreviewOnlyWhenLoaded() {
        var state by mutableStateOf(UploadFileState.LOADED)

        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = "add file",
                fileName = "filename.pdf",
                fileWeight = "524kb",
                uploadFileState = state,
                preview = { FilePreviewPlaceholder(type = FilePreviewType.PDF) },
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + PREVIEW_TEST_TAG).assertExists()
        rule.onNodeWithTag(FILE_PREVIEW_PLACEHOLDER_TEST_TAG).assertExists()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assertExists()

        state = UploadFileState.MISSING
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + PREVIEW_TEST_TAG).assertDoesNotExist()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assertExists()
    }

    @Test
    fun shouldNotShowPreviewWhenSlotIsEmpty() {
        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = "add file",
                fileName = "filename.pdf",
                fileWeight = "524kb",
                uploadFileState = UploadFileState.LOADED,
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + PREVIEW_TEST_TAG).assertDoesNotExist()
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).assertExists()
    }

    @Test
    fun shouldCallOnFileClickWhenPreviewIsClicked() {
        var clicks = 0

        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = "add file",
                fileName = "filename.pdf",
                fileWeight = "524kb",
                uploadFileState = UploadFileState.LOADED,
                preview = { FilePreviewPlaceholder(type = FilePreviewType.PDF) },
                onFileClick = { clicks++ },
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + PREVIEW_TEST_TAG).assertHasClickAction().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun shouldCallOnFileClickWhenFileNameIsClickedWithoutPreview() {
        var clicks = 0

        rule.setContent {
            InputFileResource(
                title = "Label",
                buttonText = "add file",
                fileName = "filename.docx",
                fileWeight = "524kb",
                uploadFileState = UploadFileState.LOADED,
                onFileClick = { clicks++ },
                onSelectFile = {},
                onUploadFile = {},
            )
        }

        // The clickable row merges its children, so the file name is only in the unmerged tree.
        rule.onNodeWithTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG, useUnmergedTree = true).performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun shouldShowPlayOrPauseInAudioPlayerBar() {
        var playing by mutableStateOf(false)

        rule.setContent {
            AudioPlayerBar(
                isPlaying = playing,
                progress = 0.5f,
                elapsedTime = "1:00",
                totalTime = "2:00",
                onPlayPause = { playing = !playing },
                onSeek = {},
            )
        }

        rule.onNodeWithTag(AUDIO_PLAYER_TIME_TEST_TAG).assert(hasText("1:00 / 2:00"))
        rule.onNodeWithContentDescription("Play").assertExists()
        rule.onNodeWithTag(AUDIO_PLAYER_PLAY_BUTTON_TEST_TAG).performClick()
        rule.onNodeWithContentDescription("Pause").assertExists()
    }
}
