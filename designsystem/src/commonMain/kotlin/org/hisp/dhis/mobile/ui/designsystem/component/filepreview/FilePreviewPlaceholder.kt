package org.hisp.dhis.mobile.ui.designsystem.component.filepreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius

internal const val FILE_PREVIEW_PLACEHOLDER_TEST_TAG = "FILE_PREVIEW_PLACEHOLDER"

/**
 * DHIS2 File Preview Placeholder. Shown while a preview is being generated, or when it could
 * not be generated. It takes the same size as the final preview so the layout does not jump.
 * @param type: file family, which sets the icon and the size.
 * @param modifier: allows a modifier to be passed externally.
 */
@Composable
fun FilePreviewPlaceholder(
    type: FilePreviewType,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(if (type == FilePreviewType.AUDIO) AudioPlayerBarHeight else FilePreviewThumbnailHeight)
                .background(DHIS2Theme.colorScheme.surfaceContainerHigh, RoundedCornerShape(Radius.S))
                .testTag(FILE_PREVIEW_PLACEHOLDER_TEST_TAG),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = type.icon(),
            contentDescription = null,
            tint = DHIS2Theme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun FilePreviewType.icon(): ImageVector =
    when (this) {
        FilePreviewType.IMAGE -> Icons.Outlined.Image
        FilePreviewType.PDF -> Icons.Outlined.PictureAsPdf
        FilePreviewType.VIDEO -> Icons.Outlined.VideoFile
        FilePreviewType.AUDIO -> Icons.Outlined.AudioFile
    }
