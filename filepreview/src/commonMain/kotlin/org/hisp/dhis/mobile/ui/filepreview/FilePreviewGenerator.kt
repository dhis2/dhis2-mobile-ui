package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType

/** Metadata shown next to a preview. Fields that do not apply to the file type are null. */
internal data class MediaInfo(
    val durationMs: Long? = null,
    val pageCount: Int? = null,
)

/** Identifies one version of a file, so a cached preview is dropped when the file changes. */
internal data class FileStamp(
    val sizeBytes: Long,
    val lastModifiedMs: Long,
)

/**
 * Reads files and platform APIs to build previews. Every call may block, so callers run it off
 * the main thread. Any call can throw; the caller then falls back to the placeholder.
 */
internal interface FilePreviewGenerator {
    /** Thumbnail scaled to fit in a [maxSizePx] square, or null when it cannot be generated. */
    suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap?

    suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo

    /** Size and modification date of the file, or null when they cannot be read. */
    suspend fun fileStamp(source: FileSource): FileStamp?

    /**
     * Player for an audio file, or null when the platform cannot play it. Must not touch the
     * file: it is called during composition.
     */
    fun audioPlayer(source: FileSource): AudioPlayer?

    /**
     * Player for a video file, or null when the platform cannot play it. Must not touch the
     * file: it is called during composition.
     */
    fun videoPlayer(source: FileSource): VideoPlayer?
}

/** Generator that previews nothing, used until a platform has its own implementation. */
internal object UnsupportedFilePreviewGenerator : FilePreviewGenerator {
    override suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap? = null

    override suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo = MediaInfo()

    override suspend fun fileStamp(source: FileSource): FileStamp? = null

    override fun audioPlayer(source: FileSource): AudioPlayer? = null

    override fun videoPlayer(source: FileSource): VideoPlayer? = null
}

/** Platform generator used by default. Composable because some platforms need the context. */
@Composable
internal expect fun rememberDefaultFilePreviewGenerator(): FilePreviewGenerator

/** Lets tests and previews swap the platform generator for a fake one. Null = platform default. */
internal val LocalFilePreviewGenerator = staticCompositionLocalOf<FilePreviewGenerator?> { null }
