package org.hisp.dhis.mobile.ui.designsystem.component.filepreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.hisp.dhis.mobile.designsystem.generated.resources.Res
import org.hisp.dhis.mobile.designsystem.generated.resources.pause
import org.hisp.dhis.mobile.designsystem.generated.resources.play
import org.hisp.dhis.mobile.ui.designsystem.component.IconButton
import org.hisp.dhis.mobile.ui.designsystem.theme.DHIS2Theme
import org.hisp.dhis.mobile.ui.designsystem.theme.Radius
import org.hisp.dhis.mobile.ui.designsystem.theme.Spacing
import org.jetbrains.compose.resources.stringResource

internal const val AUDIO_PLAYER_BAR_TEST_TAG = "AUDIO_PLAYER_BAR"
internal const val AUDIO_PLAYER_PLAY_BUTTON_TEST_TAG = "AUDIO_PLAYER_PLAY_BUTTON"
internal const val AUDIO_PLAYER_SLIDER_TEST_TAG = "AUDIO_PLAYER_SLIDER"
internal const val AUDIO_PLAYER_TIME_TEST_TAG = "AUDIO_PLAYER_TIME"

internal val AudioPlayerBarHeight = 56.dp

/**
 * DHIS2 Audio Player Bar. Reflects the state of an audio player owned by the caller and
 * reports the user actions; it does not play anything by itself.
 * @param isPlaying: whether the audio is playing, which switches the play/pause icon.
 * @param progress: playback position, from 0 to 1.
 * @param elapsedTime: formatted elapsed time, for example "0:42".
 * @param totalTime: formatted total duration, for example "3:15".
 * @param onPlayPause: callback for when the play/pause button is clicked.
 * @param onSeek: callback with the new position, from 0 to 1, while the user moves the slider.
 * @param enabled: whether the controls react to the user.
 * @param modifier: allows a modifier to be passed externally.
 */
@Composable
fun AudioPlayerBar(
    isPlaying: Boolean,
    progress: Float,
    elapsedTime: String,
    totalTime: String,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(AudioPlayerBarHeight)
                .background(DHIS2Theme.colorScheme.surfaceContainerHigh, RoundedCornerShape(Radius.S))
                .padding(end = Spacing.Spacing12)
                .testTag(AUDIO_PLAYER_BAR_TEST_TAG),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Spacing4),
    ) {
        IconButton(
            enabled = enabled,
            modifier = Modifier.testTag(AUDIO_PLAYER_PLAY_BUTTON_TEST_TAG),
            icon = {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                )
            },
            onClick = onPlayPause,
        )
        Slider(
            value = progress.coerceIn(0f, 1f),
            onValueChange = onSeek,
            enabled = enabled,
            colors =
                SliderDefaults.colors(
                    thumbColor = DHIS2Theme.colorScheme.primary,
                    activeTrackColor = DHIS2Theme.colorScheme.primary,
                    inactiveTrackColor = DHIS2Theme.colorScheme.outlineVariant,
                    activeTickColor = DHIS2Theme.colorScheme.onPrimary,
                    inactiveTickColor = DHIS2Theme.colorScheme.primary,
                ),
            modifier = Modifier.weight(1f).testTag(AUDIO_PLAYER_SLIDER_TEST_TAG),
        )
        Text(
            text = "$elapsedTime / $totalTime",
            style = MaterialTheme.typography.labelMedium,
            color = DHIS2Theme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.testTag(AUDIO_PLAYER_TIME_TEST_TAG),
        )
    }
}
