package org.hisp.dhis.mobile.ui.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.InputFileResource
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AudioPlayerBar
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewPlaceholder
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewThumbnail
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.junit.Rule
import org.junit.Test

class FilePreviewSnapshotTest {
    @get:Rule
    val paparazzi = paparazzi()

    @Test
    fun launchFilePreviewThumbnails() {
        paparazzi.themedSnapshots {
            ColumnComponentContainer(modifier = Modifier.padding(Spacing.Spacing10)) {
                FilePreviewThumbnail(bitmap = sampleBitmap(640, 360), type = FilePreviewType.IMAGE)
                FilePreviewThumbnail(bitmap = sampleBitmap(210, 297), type = FilePreviewType.PDF, label = "12 pages")
                FilePreviewThumbnail(bitmap = sampleBitmap(640, 360), type = FilePreviewType.VIDEO, label = "1:05")
            }
        }
    }

    @Test
    fun launchFilePreviewPlaceholders() {
        paparazzi.themedSnapshots {
            ColumnComponentContainer(modifier = Modifier.padding(Spacing.Spacing10)) {
                FilePreviewType.entries.forEach {
                    FilePreviewPlaceholder(type = it)
                }
            }
        }
    }

    @Test
    fun launchAudioPlayerBar() {
        paparazzi.themedSnapshots {
            ColumnComponentContainer(modifier = Modifier.padding(Spacing.Spacing10)) {
                AudioPlayerBar(
                    isPlaying = false,
                    progress = 0f,
                    elapsedTime = "0:00",
                    totalTime = "3:15",
                    onPlayPause = {},
                    onSeek = {},
                )
                AudioPlayerBar(
                    isPlaying = true,
                    progress = 0.35f,
                    elapsedTime = "1:08",
                    totalTime = "3:15",
                    onPlayPause = {},
                    onSeek = {},
                )
                AudioPlayerBar(
                    isPlaying = false,
                    progress = 0.35f,
                    elapsedTime = "1:08",
                    totalTime = "3:15",
                    onPlayPause = {},
                    onSeek = {},
                    enabled = false,
                )
            }
        }
    }

    @Test
    fun launchInputFileResourceWithPreview() {
        paparazzi.themedSnapshots {
            ColumnComponentContainer(modifier = Modifier.padding(Spacing.Spacing10)) {
                InputFileResource(
                    title = "Report",
                    buttonText = "Add file",
                    fileName = "report.pdf",
                    fileWeight = "524kb",
                    uploadFileState = UploadFileState.LOADED,
                    preview = {
                        FilePreviewThumbnail(bitmap = sampleBitmap(210, 297), type = FilePreviewType.PDF, label = "12 pages")
                    },
                    onFileClick = {},
                    onSelectFile = {},
                    onUploadFile = {},
                )
                InputFileResource(
                    title = "Interview",
                    buttonText = "Add file",
                    fileName = "interview.mp3",
                    fileWeight = "2.1MB",
                    uploadFileState = UploadFileState.LOADED,
                    preview = { FilePreviewPlaceholder(type = FilePreviewType.AUDIO) },
                    onSelectFile = {},
                    onUploadFile = {},
                )
                InputFileResource(
                    title = "Missing file",
                    buttonText = "Add file",
                    fileName = "photo.jpg",
                    fileWeight = "1.2MB",
                    uploadFileState = UploadFileState.MISSING,
                    preview = { FilePreviewPlaceholder(type = FilePreviewType.IMAGE) },
                    onSelectFile = {},
                    onUploadFile = {},
                )
            }
        }
    }
}

/** Deterministic two-tone bitmap standing in for a generated thumbnail. */
private fun sampleBitmap(
    width: Int,
    height: Int,
): ImageBitmap {
    val bitmap = ImageBitmap(width, height)
    val canvas = Canvas(bitmap)
    canvas.drawRect(Rect(Offset.Zero, Size(width.toFloat(), height.toFloat())), Paint().apply { color = Color(0xFF90CAF9) })
    canvas.drawRect(
        Rect(Offset(width * 0.25f, height * 0.25f), Size(width * 0.5f, height * 0.5f)),
        Paint().apply { color = Color(0xFF1565C0) },
    )
    return bitmap
}
