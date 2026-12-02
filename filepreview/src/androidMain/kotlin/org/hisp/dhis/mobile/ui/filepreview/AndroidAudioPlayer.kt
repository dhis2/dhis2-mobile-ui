package org.hisp.dhis.mobile.ui.filepreview

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer

/**
 * [AudioPlayer] backed by [MediaPlayer]. The player is created and prepared asynchronously on
 * the first [play], so building it during composition does no I/O.
 */
internal open class AndroidAudioPlayer(
    private val context: Context,
    private val source: FileSource,
    private val contentType: Int = AudioAttributes.CONTENT_TYPE_MUSIC,
) : AudioPlayer {
    protected var player: MediaPlayer? = null
        private set
    private var prepared = false
    private var playWhenReady = false
    private var pendingSeekMs = 0L

    override var onCompletion: (() -> Unit)? = null
    override var onError: (() -> Unit)? = null

    override val durationMs: Long
        get() =
            player
                ?.takeIf { prepared }
                ?.duration
                ?.toLong()
                ?.coerceAtLeast(0L) ?: 0L

    override val positionMs: Long
        get() = player?.takeIf { prepared }?.currentPosition?.toLong() ?: pendingSeekMs

    override fun play() {
        playWhenReady = true
        val mediaPlayer = player ?: createPlayer()
        if (prepared) mediaPlayer.start()
    }

    override fun pause() {
        playWhenReady = false
        player?.takeIf { prepared && it.isPlaying }?.pause()
    }

    override fun seekTo(positionMs: Long) {
        pendingSeekMs = positionMs
        player?.takeIf { prepared }?.seekTo(positionMs.toInt())
    }

    override fun release() {
        player?.release()
        player = null
        prepared = false
        playWhenReady = false
    }

    /** Hook to set up the player before it is prepared. */
    protected open fun configure(mediaPlayer: MediaPlayer) = Unit

    private fun createPlayer(): MediaPlayer =
        MediaPlayer().also { mediaPlayer ->
            player = mediaPlayer
            mediaPlayer.setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(contentType)
                    .build(),
            )
            mediaPlayer.setOnPreparedListener {
                prepared = true
                if (pendingSeekMs > 0) it.seekTo(pendingSeekMs.toInt())
                if (playWhenReady) it.start()
            }
            mediaPlayer.setOnCompletionListener { onCompletion?.invoke() }
            mediaPlayer.setOnErrorListener { _, _, _ ->
                release()
                onError?.invoke()
                true
            }
            configure(mediaPlayer)
            try {
                val uri = source.contentUri()
                if (uri != null) {
                    mediaPlayer.setDataSource(context, uri)
                } else {
                    mediaPlayer.setDataSource(source.filePath())
                }
                mediaPlayer.prepareAsync()
            } catch (e: Exception) {
                release()
                throw e
            }
        }
}
