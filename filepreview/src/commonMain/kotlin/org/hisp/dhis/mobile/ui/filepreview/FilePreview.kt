package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import org.hisp.dhis.mobile.filepreview.generated.resources.Res
import org.hisp.dhis.mobile.filepreview.generated.resources.file_preview_pages
import org.hisp.dhis.mobile.filepreview.generated.resources.file_preview_play_video
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.AudioPlayerBar
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewPlaceholder
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewThumbnail
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Largest side requested for a thumbnail: about the width of the field on a phone. */
private val ThumbnailMaxSize = 320.dp

/** Height of a playing video: the same as its thumbnail, so the field does not jump. */
private val VideoHeight = 160.dp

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
        ready != null && thumbnail != null && type == FilePreviewType.VIDEO ->
            VideoFilePreview(source, thumbnail, ready.info, generator, modifier)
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
    PlaybackEffects(controller)
    PlaybackBar(controller, info, modifier)
}

/**
 * Video thumbnail that turns into an inline player when tapped. Falls back to the thumbnail
 * when the platform cannot play the file.
 */
@Composable
private fun VideoFilePreview(
    source: FileSource,
    thumbnail: ImageBitmap,
    info: MediaInfo,
    generator: FilePreviewGenerator,
    modifier: Modifier,
) {
    var started by remember(source, generator) { mutableStateOf(false) }
    var failed by remember(source, generator) { mutableStateOf(false) }
    if (!started || failed) {
        val playLabel = stringResource(Res.string.file_preview_play_video)
        FilePreviewThumbnail(
            bitmap = thumbnail,
            type = FilePreviewType.VIDEO,
            label = info.label(FilePreviewType.VIDEO),
            modifier =
                modifier
                    .clip(RoundedCornerShape(Radius.S))
                    .clickable(enabled = !failed, onClickLabel = playLabel, role = Role.Button) { started = true },
        )
        return
    }

    val coordinator = LocalAudioPlaybackCoordinator.current
    // Created only once the user asks to play, so a form full of videos opens no players.
    val player = remember(source, generator) { generator.videoPlayer(source) }
    val controller = remember(player, coordinator) { player?.let { AudioPlaybackController(it, coordinator) } }
    if (player == null || controller == null || controller.hasError) {
        SideEffect { failed = true }
        return
    }
    PlaybackEffects(controller)
    LaunchedEffect(controller) { controller.play() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Spacing4),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(VideoHeight)
                    .clip(RoundedCornerShape(Radius.S))
                    .background(Color.Black)
                    .clickable(onClick = controller::togglePlayPause),
            contentAlignment = Alignment.Center,
        ) {
            val ratio = player.aspectRatio
            player.VideoSurface(
                if (ratio != null && ratio > 0f) Modifier.aspectRatio(ratio) else Modifier.fillMaxSize(),
            )
        }
        PlaybackBar(controller, info, Modifier)
    }
}

/** Releases the player when it leaves the composition, pauses it in the background and tracks its position. */
@Composable
private fun PlaybackEffects(controller: AudioPlaybackController) {
    DisposableEffect(controller) { onDispose { controller.release() } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { controller.pause() }
    LaunchedEffect(controller, controller.isPlaying) {
        while (controller.isPlaying) {
            controller.refreshPosition()
            delay(POSITION_REFRESH_MS)
        }
    }
}

@Composable
private fun PlaybackBar(
    controller: AudioPlaybackController,
    info: MediaInfo,
    modifier: Modifier,
) {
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
