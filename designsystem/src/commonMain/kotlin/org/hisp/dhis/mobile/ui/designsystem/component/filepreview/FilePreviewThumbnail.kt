package org.hisp.dhis.mobile.ui.designsystem.component.filepreview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing

internal const val FILE_PREVIEW_THUMBNAIL_TEST_TAG = "FILE_PREVIEW_THUMBNAIL"
internal const val FILE_PREVIEW_LABEL_TEST_TAG = "FILE_PREVIEW_LABEL"
internal const val FILE_PREVIEW_PLAY_ICON_TEST_TAG = "FILE_PREVIEW_PLAY_ICON"

/** Height shared by thumbnails and their placeholders, so the field does not jump when it loads. */
internal val FilePreviewThumbnailHeight = 160.dp

private val OverlayScrim = Color.Black.copy(alpha = 0.6f)

/**
 * DHIS2 File Preview Thumbnail. Shows an already generated thumbnail of an image, PDF or video.
 * It performs no file I/O: the caller provides the bitmap and the already formatted label.
 * @param bitmap: thumbnail to show.
 * @param type: file family. [FilePreviewType.IMAGE] is cropped to fill the box,
 * [FilePreviewType.PDF] is fitted inside it and [FilePreviewType.VIDEO] shows a play icon.
 * [FilePreviewType.AUDIO] has no thumbnail: use [AudioPlayerBar] instead.
 * @param label: optional formatted text drawn over the thumbnail, such as the number of pages
 * of a PDF ("12 pages") or the duration of a video ("1:05").
 * @param modifier: allows a modifier to be passed externally.
 */
@Composable
fun FilePreviewThumbnail(
    bitmap: ImageBitmap,
    type: FilePreviewType,
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(FilePreviewThumbnailHeight)
                .clip(RoundedCornerShape(Radius.S))
                .background(DHIS2Theme.colorScheme.surfaceContainerHigh)
                .testTag(FILE_PREVIEW_THUMBNAIL_TEST_TAG),
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = if (type == FilePreviewType.PDF) ContentScale.Fit else ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        if (type == FilePreviewType.VIDEO) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .size(Spacing.Spacing48)
                        .background(OverlayScrim, CircleShape)
                        .testTag(FILE_PREVIEW_PLAY_ICON_TEST_TAG),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
        }
        label?.let {
            ThumbnailLabel(
                text = it,
                alignment = if (type == FilePreviewType.VIDEO) Alignment.BottomEnd else Alignment.BottomStart,
            )
        }
    }
}

@Composable
private fun BoxScope.ThumbnailLabel(
    text: String,
    alignment: Alignment,
) {
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        modifier =
            Modifier
                .align(alignment)
                .padding(Spacing.Spacing8)
                .background(OverlayScrim, RoundedCornerShape(Radius.XS))
                .padding(horizontal = Spacing.Spacing6, vertical = Spacing.Spacing2)
                .testTag(FILE_PREVIEW_LABEL_TEST_TAG),
    )
}
