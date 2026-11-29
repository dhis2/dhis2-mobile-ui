package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.filepreview.generated.resources.Res
import org.hisp.dhis.mobile.filepreview.generated.resources.file_preview_pages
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
    val state by rememberFilePreview(
        source = source,
        type = type,
        maxSizePx = maxSizePx,
        generator = LocalFilePreviewGenerator.current ?: rememberDefaultFilePreviewGenerator(),
        cache = LocalThumbnailCache.current,
    )

    val ready = state as? FilePreviewState.Ready
    val thumbnail = ready?.thumbnail
    if (ready != null && thumbnail != null) {
        FilePreviewThumbnail(
            bitmap = thumbnail,
            type = type,
            label = ready.info.label(type),
            modifier = modifier,
        )
    } else {
        // Audio keeps its placeholder until the player is in place.
        FilePreviewPlaceholder(type = type, modifier = modifier)
    }
}

@Composable
private fun MediaInfo.label(type: FilePreviewType): String? =
    when (type) {
        FilePreviewType.PDF -> pageCount?.let { pluralStringResource(Res.plurals.file_preview_pages, it, it) }
        FilePreviewType.VIDEO -> durationMs?.let { formatDuration(it) }
        else -> null
    }
