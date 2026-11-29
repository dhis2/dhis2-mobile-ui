package org.hisp.dhis.mobile.ui.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.clear
import org.hisp.dhis.mobile.designsystem.generated.resources.download
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState.ADD
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState.LOADED
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState.MISSING
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState.UPLOADING
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

internal const val INPUT_FILE_TEST_TAG = "INPUT_FILE_RESOURCE_"
internal const val CLEAR_BUTTON_TEST_TAG = "CLEAR_BUTTON"
internal const val UPLOAD_BUTTON_TEST_TAG = "UPLOAD_BUTTON"
internal const val ADD_BUTTON_TEST_TAG = "ADD_BUTTON"
internal const val PROGRESS_INDICATOR_TEST_TAG = "PROGRESS_INDICATOR"
internal const val UPLOAD_TEXT_FILE_NAME_TEST_TAG = "UPLOAD_TEXT_FILE_NAME"
internal const val UPLOAD_TEXT_FILE_WEIGHT_TEST_TAG = "UPLOAD_TEXT_FILE_WEIGHT"
internal const val SUPPORTING_TEXT_TEST_TAG = "SUPPORTING_TEXT"
internal const val PREVIEW_TEST_TAG = "PREVIEW"

/**
 * DHIS2 Input File Resource. Wraps DHIS · [InputShell].
 * @param title: controls the text to be shown for the title.
 * @param buttonText: text to be used for action button.
 * @param fileName: text to be used for file name.
 * @param fileWeight: text to be used for file weight.
 * @param onSelectFile: callback for when user wants to download file.
 * @param onUploadFile: callback for user to upload file.
 * @param onClear: callback for user to delete file.
 * @param inputShellState: Manages the InputShell state.
 * @param supportingText: is a list of SupportingTextData that
 * manages all the messages to be shown.
 * @param legendData: manages the legendComponent.
 * @param uploadFileState: the state of the component, can be
 * [UPLOADING], [LOADED] or [ADD].
 * @param inputStyle: manages the InputShell style.
 * @param modifier: allows a modifier to be passed externally.
 * @param isRequired: whether the field is required or not.
 * @param preview: optional preview of the file, shown above the file name only in the
 * [LOADED] state. When null the field only shows the file name and weight.
 * See the composables in the filepreview package.
 * @param onFileClick: optional callback for when the user taps the file. It makes the preview
 * clickable, or the file name row when there is no preview.
 */
@Composable
fun InputFileResource(
    title: String,
    buttonText: String,
    fileName: String? = null,
    fileWeight: String? = null,
    onSelectFile: () -> Unit,
    onUploadFile: () -> Unit,
    onClear: () -> Unit = {},
    uploadFileState: UploadFileState = ADD,
    inputShellState: InputShellState = InputShellState.UNFOCUSED,
    inputStyle: InputStyle = InputStyle.DarkInputStyle,
    supportingText: List<SupportingTextData>? = null,
    legendData: LegendData? = null,
    isRequired: Boolean = false,
    preview: (@Composable () -> Unit)? = null,
    onFileClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }

    val primaryButton: @Composable (() -> Unit)? =
        if (uploadFileState == LOADED && inputShellState != InputShellState.DISABLED) {
            {
                IconButton(
                    modifier = Modifier.testTag(INPUT_FILE_TEST_TAG + CLEAR_BUTTON_TEST_TAG),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = stringResource(Res.string.clear),
                        )
                    },
                    onClick = {
                        onClear.invoke()
                    },
                )
            }
        } else {
            null
        }

    val secondaryButton: @Composable (() -> Unit)? =
        if (uploadFileState == LOADED) {
            {
                SquareIconButton(
                    modifier = Modifier.testTag(INPUT_FILE_TEST_TAG + UPLOAD_BUTTON_TEST_TAG),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = stringResource(Res.string.download),
                        )
                    },
                ) {
                    focusRequester.requestFocus()
                    onUploadFile.invoke()
                }
            }
        } else {
            null
        }

    InputShell(
        title,
        state = inputShellState,
        legend = {
            legendData?.let {
                Legend(legendData, modifier.testTag("INPUT_FILE_RESOURCE_LEGEND"))
            }
        },
        supportingText = supportingText,
        supportingTextTestTag = INPUT_FILE_TEST_TAG + SUPPORTING_TEXT_TEST_TAG,
        inputField = {
            when (uploadFileState) {
                ADD -> {
                    ButtonBlock(
                        modifier = Modifier.padding(top = Spacing.Spacing8, bottom = Spacing.Spacing8),
                        primaryButton = {
                            Button(
                                state =
                                    ButtonState(
                                        text = buttonText,
                                        enabled = inputShellState != InputShellState.DISABLED,
                                        style = ButtonStyle.KEYBOARDKEY,
                                    ),
                                modifier =
                                    Modifier
                                        .testTag(INPUT_FILE_TEST_TAG + ADD_BUTTON_TEST_TAG)
                                        .padding(end = Spacing.Spacing16)
                                        .fillMaxWidth(),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Outlined.FileUpload,
                                        contentDescription = null,
                                    )
                                },
                            ) {
                                focusRequester.requestFocus()
                                onSelectFile.invoke()
                            }
                        },
                    )
                }
                UPLOADING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            Modifier
                                .padding(top = Spacing.Spacing8, bottom = Spacing.Spacing8)
                                .size(Spacing.Spacing48),
                        ) {
                            ProgressIndicator(
                                modifier = Modifier.testTag(INPUT_FILE_TEST_TAG + PROGRESS_INDICATOR_TEST_TAG),
                                type = ProgressIndicatorType.CIRCULAR,
                            )
                        }
                    }
                }
                LOADED, MISSING -> {
                    val showPreview = uploadFileState == LOADED && preview != null
                    if (showPreview) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(top = Spacing.Spacing8, bottom = Spacing.Spacing4)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Radius.S))
                                    .clickableIfNotNull(onFileClick)
                                    .testTag(INPUT_FILE_TEST_TAG + PREVIEW_TEST_TAG),
                        ) {
                            preview()
                        }
                    }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickableIfNotNull(onFileClick.takeUnless { showPreview }),
                        horizontalArrangement = spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        fileName?.let {
                            Text(
                                text = it,
                                color =
                                    if (inputShellState !=
                                        InputShellState.DISABLED
                                    ) {
                                        DHIS2Theme.colorScheme.onSurface
                                    } else {
                                        DHIS2Theme.extendedColors.onDisabledSurface
                                    },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_NAME_TEST_TAG).weight(1f),
                            )
                        }
                        fileWeight?.let {
                            Text(
                                text = " $it",
                                color = DHIS2Theme.extendedColors.onDisabledSurface,
                                maxLines = 1,
                                modifier = Modifier.testTag(INPUT_FILE_TEST_TAG + UPLOAD_TEXT_FILE_WEIGHT_TEST_TAG),
                            )
                        }
                    }
                }
            }
        },
        primaryButton = primaryButton,
        secondaryButton = secondaryButton,
        isRequiredField = isRequired,
        modifier = modifier.focusRequester(focusRequester),
        inputStyle = inputStyle,
    )
}

/**
 * Only adds the click semantics when there is a callback: a disabled clickable still merges the
 * semantics of its children, which would hide their test tags and texts.
 */
private fun Modifier.clickableIfNotNull(onClick: (() -> Unit)?): Modifier = if (onClick != null) clickable(onClick = onClick) else this

enum class UploadFileState {
    ADD,
    UPLOADING,
    LOADED,
    MISSING,
}
