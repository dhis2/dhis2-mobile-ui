package org.hisp.dhis.mobile.ui.filepreview

import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PreviewTypeTest {
    @Test
    fun mimeTypeDecidesTheType() {
        assertEquals(FilePreviewType.IMAGE, FileSource("file", "image/jpeg").previewType())
        assertEquals(FilePreviewType.PDF, FileSource("file", "application/pdf").previewType())
        assertEquals(FilePreviewType.VIDEO, FileSource("file", "video/quicktime").previewType())
        assertEquals(FilePreviewType.AUDIO, FileSource("file", "audio/mpeg").previewType())
    }

    @Test
    fun mimeTypeWinsOverExtension() {
        assertEquals(FilePreviewType.PDF, FileSource("/files/scan.jpg", "application/pdf").previewType())
    }

    @Test
    fun mimeTypeIgnoresCaseAndParameters() {
        assertEquals(FilePreviewType.IMAGE, FileSource("file", " Image/PNG ; charset=binary").previewType())
    }

    @Test
    fun extensionIsUsedWhenMimeTypeIsMissingOrUnknown() {
        assertEquals(FilePreviewType.IMAGE, FileSource("/files/photo.JPG").previewType())
        assertEquals(FilePreviewType.AUDIO, FileSource("/files/note.m4a", "application/octet-stream").previewType())
        assertEquals(FilePreviewType.VIDEO, FileSource("https://host/clip.mp4?token=a.b").previewType())
    }

    @Test
    fun filesWithoutPreviewHaveNoType() {
        assertNull(FileSource("/files/report.docx").previewType())
        assertNull(FileSource("/files/data.csv", "text/csv").previewType())
        assertNull(FileSource("/files.v2/README").previewType())
        assertNull(FileSource("content://media/external/42").previewType())
    }
}
