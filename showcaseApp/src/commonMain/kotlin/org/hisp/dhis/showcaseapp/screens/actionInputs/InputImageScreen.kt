package org.hisp.dhis.showcaseapp.screens.actionInputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mobile_ui.showcaseapp.generated.resources.Res
import mobile_ui.showcaseapp.generated.resources.sample
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnScreenContainer
import org.hisp.dhis.mobile.ui.designsystem.component.ImageBlock
import org.hisp.dhis.mobile.ui.designsystem.component.InputImage
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.UploadState
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun InputImageScreen() {
    ColumnScreenContainer(title = ActionInputs.INPUT_IMAGE.label) {
        ColumnComponentContainer(subTitle = "Basic Input Image ") {
            var uploadState by rememberSaveable { mutableStateOf(UploadState.ADD) }
            val sampleImage = provideSampleImage()
            val scope = rememberCoroutineScope()

            InputImage(
                title = "Label",
                uploadState = uploadState,
                load = { sampleImage },
                painterFor = { remember { it } },
                onDownloadButtonClick = {},
                onShareButtonClick = {},
                onClear = {
                    uploadState = UploadState.ADD
                },
                onAddButtonClick = {
                    scope.launch {
                        uploadState = UploadState.UPLOADING
                        delay(1000.milliseconds)
                        uploadState = UploadState.LOADED
                    }
                },
            )
        }

        ColumnComponentContainer(subTitle = "Disabled Input Image without data ") {
            val uploadState1 by rememberSaveable { mutableStateOf(UploadState.ADD) }
            InputImage(
                title = "Label",
                state = InputShellState.DISABLED,
                uploadState = uploadState1,
                load = { },
                onDownloadButtonClick = {},
                onShareButtonClick = {},
                onClear = {},
                onAddButtonClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Disabled Input Image with data ") {
            val uploadState2 by rememberSaveable { mutableStateOf(UploadState.LOADED) }
            val sampleImage2 = provideSampleImage()
            InputImage(
                title = "Label",
                state = InputShellState.DISABLED,
                uploadState = uploadState2,
                load = { sampleImage2 },
                painterFor = { it },
                onDownloadButtonClick = {},
                onShareButtonClick = {},
                onClear = { },
                onAddButtonClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Input Image with file path (invalid path)") {
            var uploadState3 by rememberSaveable { mutableStateOf(UploadState.LOADED) }
            val scope3 = rememberCoroutineScope()

            InputImage(
                title = "Label",
                uploadState = uploadState3,
                imageFilePath = "/invalid/path/does-not-exist.png",
                onDownloadButtonClick = {},
                onShareButtonClick = {},
                onClear = {
                    uploadState3 = UploadState.ADD
                },
                onAddButtonClick = {
                    scope3.launch {
                        uploadState3 = UploadState.UPLOADING
                        delay(1000.milliseconds)
                        uploadState3 = UploadState.LOADED
                    }
                },
            )
        }

        ColumnComponentContainer(subTitle = "Image Block") {
            val sampleImage3 = provideSampleImage()
            ImageBlock(
                title = "Label",
                load = { sampleImage3 },
                painterFor = { remember { it } },
                onDownloadButtonClick = {},
                onShareButtonClick = {},
            )
        }

        ColumnComponentContainer(subTitle = "Image Block with share action only") {
            val sampleImage4 = provideSampleImage()
            ImageBlock(
                title = "Label",
                load = { sampleImage4 },
                painterFor = { remember { it } },
                shareOnly = true,
                onDownloadButtonClick = {},
                onShareButtonClick = {},
            )
        }
    }
}

@Composable
private fun provideSampleImage(): Painter = painterResource(Res.drawable.sample)
