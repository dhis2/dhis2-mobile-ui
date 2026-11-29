package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType

internal sealed interface FilePreviewState {
    /** The preview is being generated: the placeholder of the type is shown. */
    data object Loading : FilePreviewState

    /**
     * The preview is ready. [thumbnail] is null only for audio, which has no thumbnail.
     */
    data class Ready(
        val thumbnail: ImageBitmap?,
        val info: MediaInfo,
    ) : FilePreviewState

    /** The preview could not be generated: the placeholder of the type stays. */
    data object Unavailable : FilePreviewState
}

/**
 * Generates the preview of [source]. Never throws apart from cancellation: any failure, such as
 * a password-protected PDF, ends in [FilePreviewState.Unavailable].
 */
internal suspend fun loadFilePreview(
    source: FileSource,
    type: FilePreviewType,
    maxSizePx: Int,
    generator: FilePreviewGenerator,
): FilePreviewState =
    try {
        val thumbnail = if (type == FilePreviewType.AUDIO) null else generator.thumbnail(source, type, maxSizePx)
        when {
            type != FilePreviewType.AUDIO && thumbnail == null -> FilePreviewState.Unavailable
            type == FilePreviewType.IMAGE -> FilePreviewState.Ready(thumbnail, MediaInfo())
            else -> FilePreviewState.Ready(thumbnail, generator.mediaInfo(source, type))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        FilePreviewState.Unavailable
    }

private suspend fun FilePreviewGenerator.safeFileStamp(source: FileSource): FileStamp? =
    try {
        fileStamp(source)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

/**
 * Preview state of [source], generated off the main thread. A cached preview of the same
 * file version is shown straight away; a stale one stays on screen until the new one is ready.
 */
@Composable
internal fun rememberFilePreview(
    source: FileSource,
    type: FilePreviewType,
    maxSizePx: Int,
    generator: FilePreviewGenerator,
    cache: ThumbnailCache,
): State<FilePreviewState> {
    val key = ThumbnailCache.Key(source, maxSizePx)
    val initialValue = remember(key, cache) { cache.get(key)?.state ?: FilePreviewState.Loading }
    return produceState(
        initialValue = initialValue,
        key,
        type,
        generator,
        cache,
    ) {
        val stamp = withContext(Dispatchers.IO) { generator.safeFileStamp(source) }
        val cached = cache.get(key)
        if (stamp != null && cached?.stamp == stamp) {
            value = cached.state
            return@produceState
        }
        val result = withContext(Dispatchers.IO) { loadFilePreview(source, type, maxSizePx, generator) }
        if (stamp != null && result is FilePreviewState.Ready) {
            cache.put(key, ThumbnailCache.Entry(stamp, result))
        }
        value = result
    }
}
