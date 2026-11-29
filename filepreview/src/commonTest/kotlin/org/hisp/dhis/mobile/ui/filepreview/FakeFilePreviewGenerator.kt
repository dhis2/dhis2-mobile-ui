package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.ui.graphics.ImageBitmap
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType

/** Generator with canned answers that counts its calls. */
internal class FakeFilePreviewGenerator(
    var thumbnail: ImageBitmap? = ImageBitmap(4, 4),
    var mediaInfo: MediaInfo = MediaInfo(),
    var stamp: FileStamp? = FileStamp(sizeBytes = 1, lastModifiedMs = 1),
    var error: Exception? = null,
) : FilePreviewGenerator {
    var thumbnailCalls = 0
        private set
    var mediaInfoCalls = 0
        private set

    override suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap? {
        thumbnailCalls++
        error?.let { throw it }
        return thumbnail
    }

    override suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo {
        mediaInfoCalls++
        error?.let { throw it }
        return mediaInfo
    }

    override suspend fun fileStamp(source: FileSource): FileStamp? = stamp
}
