package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import org.hisp.dhis.mobile.filepreview.generated.resources.Res
import org.hisp.dhis.mobile.filepreview.generated.resources.file_preview_pages
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AudioPlayerBar
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewPlaceholder
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewThumbnail
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.jetbrains.compose.resources.pluralStringResource

/** Largest side requested for a thumbnail: about the width of the field on a phone. */
private val ThumbnailMaxSize = 320.dp

/**
 * Preview of a file, meant for the preview slot of
 * [org.hisp.dhis.mobile.ui.designsystem.component.InputFileResource]. It generates the
 * thumbnail and metadata off the main thread and shows the placeholder of the type meanwhile,
 * or when they cannot be generated.
 *
 * Draws nothing for files without a preview; check [FileSource.previewType] to leave the slot
 * empty in that case.
 * @param source: file to preview.
 * @param modifier: allows a modifier to be passed externally.
 */
@Composable
fun FilePreview(
    source: FileSource,
    modifier: Modifier = Modifier,
) {
    val type = remember(source) { source.previewType() } ?: return
    val maxSizePx = with(LocalDensity.current) { ThumbnailMaxSize.roundToPx() }
    val generator = LocalFilePreviewGenerator.current ?: rememberDefaultFilePreviewGenerator()
    val state by rememberFilePreview(
        source = source,
        type = type,
        maxSizePx = maxSizePx,
        generator = generator,
        cache = LocalThumbnailCache.current,
    )

    val ready = state as? FilePreviewState.Ready
    val thumbnail = ready?.thumbnail
    when {
        ready != null && thumbnail != null ->
            FilePreviewThumbnail(
                bitmap = thumbnail,
                type = type,
                label = ready.info.label(type),
                modifier = modifier,
            )
        ready != null && type == FilePreviewType.AUDIO ->
            AudioFilePreview(source, ready.info, generator, modifier)
        else -> FilePreviewPlaceholder(type = type, modifier = modifier)
    }
}

/** How often the position of a playing audio is read to move the slider. */
private const val POSITION_REFRESH_MS = 200L

@Composable
private fun AudioFilePreview(
    source: FileSource,
    info: MediaInfo,
    generator: FilePreviewGenerator,
    modifier: Modifier,
) {
    val coordinator = LocalAudioPlaybackCoordinator.current
    val controller =
        remember(source, generator, coordinator) {
            generator.audioPlayer(source)?.let { AudioPlaybackController(it, coordinator) }
        }
    if (controller == null || controller.hasError) {
        FilePreviewPlaceholder(type = FilePreviewType.AUDIO, modifier = modifier)
        return
    }

    DisposableEffect(controller) { onDispose { controller.release() } }
    // Stop the audio when the app goes to the background.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { controller.pause() }
    LaunchedEffect(controller, controller.isPlaying) {
        while (controller.isPlaying) {
            controller.refreshPosition()
            delay(POSITION_REFRESH_MS)
        }
    }

    val totalMs = (info.durationMs ?: 0L).takeIf { it > 0 } ?: controller.durationMs
    AudioPlayerBar(
        isPlaying = controller.isPlaying,
        progress = if (totalMs > 0) controller.positionMs.toFloat() / totalMs else 0f,
        elapsedTime = formatDuration(controller.positionMs),
        totalTime = formatDuration(totalMs),
        onPlayPause = controller::togglePlayPause,
        onSeek = { controller.seekTo(it, totalMs) },
        modifier = modifier,
    )
}

@Composable
private fun MediaInfo.label(type: FilePreviewType): String? =
    when (type) {
        FilePreviewType.PDF -> pageCount?.let { pluralStringResource(Res.plurals.file_preview_pages, it, it) }
        FilePreviewType.VIDEO -> durationMs?.let { formatDuration(it) }
        else -> null
    }
