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

    /** Player handed out for audio files; null means the platform cannot play them. */
    var audioPlayer: FakeAudioPlayer? = FakeAudioPlayer()

    override fun audioPlayer(source: FileSource): AudioPlayer? = audioPlayer

    override fun videoPlayer(source: FileSource): VideoPlayer? = null
}

/** Player that only records what it is asked to do. */
internal class FakeAudioPlayer(
    override val durationMs: Long = 195_000,
) : AudioPlayer {
    var isPlaying = false
        private set
    var released = false
        private set
    var failOnPlay = false
    override var positionMs = 0L
    override var onCompletion: (() -> Unit)? = null
    override var onError: (() -> Unit)? = null

    override fun play() {
        if (failOnPlay) throw IllegalStateException("cannot play")
        isPlaying = true
    }

    override fun pause() {
        isPlaying = false
    }

    override fun seekTo(positionMs: Long) {
        this.positionMs = positionMs
    }

    override fun release() {
        isPlaying = false
        released = true
    }

    fun complete() {
        isPlaying = false
        onCompletion?.invoke()
    }
}
