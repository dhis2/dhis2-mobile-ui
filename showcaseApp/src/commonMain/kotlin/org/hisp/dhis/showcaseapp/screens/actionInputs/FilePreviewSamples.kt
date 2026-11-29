package org.hisp.dhis.showcaseapp.screens.actionInputs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.hisp.dhis.mobile.ui.designsystem.component.ColumnComponentContainer
import org.hisp.dhis.mobile.ui.designsystem.component.InputFileResource
import org.hisp.dhis.mobile.ui.designsystem.component.SupportingTextData
import org.hisp.dhis.mobile.ui.designsystem.component.UploadFileState
import org.hisp.dhis.mobile.ui.designsystem.resource.provideStringResource
import org.hisp.dhis.mobile.ui.filepreview.FilePreview
import org.hisp.dhis.mobile.ui.filepreview.FileSource
import org.hisp.dhis.mobile.ui.filepreview.previewType

private data class SampleFile(
    val title: String,
    val name: String,
    val mimeType: String?,
    val weight: String,
)

private val sampleFiles =
    listOf(
        SampleFile("Image", "sample_image.png", "image/png", "18kb"),
        SampleFile("PDF", "sample_report.pdf", "application/pdf", "3kb"),
        SampleFile("Video", "sample_video.mp4", "video/mp4", "446kb"),
        SampleFile("Audio", "sample_audio.m4a", "audio/mp4", "50kb"),
        // WAV also plays on desktop, where javax.sound cannot read M4A. Playing it pauses the M4A.
        SampleFile("Audio (WAV)", "sample_audio.wav", "audio/wav", "129kb"),
    )

/** InputFileResource with real previews of bundled sample files. */
@Composable
internal fun FilePreviewSamples() {
    val paths by rememberSampleFiles(*sampleFiles.map { it.name }.toTypedArray())

    ColumnComponentContainer("With file preview") {
        sampleFiles.forEach { sample ->
            SampleFileInput(sample, paths[sample.name])
        }
        SampleFileInput(
            SampleFile("File without preview", "notes.docx", null, "12kb"),
            path = "notes.docx",
        )
    }
}

@Composable
private fun SampleFileInput(
    sample: SampleFile,
    path: String?,
) {
    var state by remember { mutableStateOf(UploadFileState.LOADED) }
    var taps by remember { mutableIntStateOf(0) }
    val source = path?.let { FileSource(it, sample.mimeType) }

    InputFileResource(
        title = sample.title,
        buttonText = provideStringResource("add_file"),
        fileName = sample.name,
        fileWeight = sample.weight,
        uploadFileState = state,
        supportingText = if (taps > 0) listOf(SupportingTextData("Opened $taps time(s)")) else null,
        // Leave the slot empty for files without preview, so the field looks as it always did.
        preview = source?.takeIf { it.previewType() != null }?.let { { FilePreview(it) } },
        onFileClick = { taps++ },
        onSelectFile = { state = UploadFileState.LOADED },
        onUploadFile = {},
        onClear = { state = UploadFileState.ADD },
    )
}
