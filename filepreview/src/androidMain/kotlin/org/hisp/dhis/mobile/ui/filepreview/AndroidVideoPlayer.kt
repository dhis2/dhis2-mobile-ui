package org.hisp.dhis.mobile.ui.filepreview

import android.content.Context
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * [VideoPlayer] backed by [MediaPlayer], drawing on a [TextureView] so it is clipped and moved
 * like any other composable, unlike a SurfaceView.
 */
internal class AndroidVideoPlayer(
    context: Context,
    source: FileSource,
) : AndroidAudioPlayer(context, source, AudioAttributes.CONTENT_TYPE_MOVIE),
    VideoPlayer {
    override var aspectRatio by mutableStateOf<Float?>(null)
        private set

    // The view and the player are created independently: whichever comes last connects them.
    private var surface: Surface? = null

    override fun configure(mediaPlayer: MediaPlayer) {
        surface?.let(mediaPlayer::setSurface)
        mediaPlayer.setOnVideoSizeChangedListener { _, width, height ->
            if (width > 0 && height > 0) aspectRatio = width.toFloat() / height
        }
    }

    @Composable
    override fun VideoSurface(modifier: Modifier) {
        AndroidView(
            factory = { context ->
                TextureView(context).apply { surfaceTextureListener = SurfaceListener() }
            },
            modifier = modifier,
        )
    }

    private inner class SurfaceListener : TextureView.SurfaceTextureListener {
        override fun onSurfaceTextureAvailable(
            texture: SurfaceTexture,
            width: Int,
            height: Int,
        ) {
            val newSurface = Surface(texture)
            surface = newSurface
            player?.setSurface(newSurface)
        }

        override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
            player?.setSurface(null)
            surface?.release()
            surface = null
            return true
        }

        override fun onSurfaceTextureSizeChanged(
            texture: SurfaceTexture,
            width: Int,
            height: Int,
        ) = Unit

        override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
    }
}
