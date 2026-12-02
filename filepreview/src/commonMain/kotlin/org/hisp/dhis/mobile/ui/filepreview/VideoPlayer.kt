package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform player of one video file. Like [AudioPlayer], creating it must not touch the file,
 * and the platform prepares the file in the background on the first [play].
 */
internal interface VideoPlayer : AudioPlayer {
    /** Width divided by height of the video, or null while unknown. Observable by compose. */
    val aspectRatio: Float?

    /** Platform view the frames are drawn on. */
    @Composable
    fun VideoSurface(modifier: Modifier)
}
