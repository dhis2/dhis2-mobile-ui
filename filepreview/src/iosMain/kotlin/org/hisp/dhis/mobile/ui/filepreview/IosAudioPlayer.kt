package org.hisp.dhis.mobile.ui.filepreview

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.Foundation.NSError
import platform.darwin.NSObject

/**
 * [AudioPlayer] backed by [AVAudioPlayer]. The player is created lazily on the first [play], so
 * building it during composition does no I/O.
 */
@OptIn(ExperimentalForeignApi::class)
internal class IosAudioPlayer(
    private val source: FileSource,
) : AudioPlayer {
    private var player: AVAudioPlayer? = null
    private var pendingSeekMs = 0L
    private var failed = false

    override var onCompletion: (() -> Unit)? = null
    override var onError: (() -> Unit)? = null

    override val durationMs: Long
        get() = player?.let { (it.duration * 1000).toLong() } ?: 0L

    override val positionMs: Long
        get() = player?.let { (it.currentTime * 1000).toLong() } ?: pendingSeekMs

    override fun play() {
        if (failed) return
        val audioPlayer = player ?: createPlayer() ?: return
        if (pendingSeekMs > 0) {
            audioPlayer.currentTime = pendingSeekMs / 1000.0
            pendingSeekMs = 0L
        }
        audioPlayer.play()
    }

    override fun pause() {
        player?.pause()
    }

    override fun seekTo(positionMs: Long) {
        val audioPlayer = player
        if (audioPlayer != null) {
            audioPlayer.currentTime = positionMs / 1000.0
        } else {
            pendingSeekMs = positionMs
        }
    }

    override fun release() {
        player?.stop()
        player = null
    }

    private fun createPlayer(): AVAudioPlayer? =
        try {
            AVAudioPlayer(contentsOfURL = source.fileURL(), error = null).also { audioPlayer ->
                audioPlayer.delegate = PlayerDelegate()
                audioPlayer.prepareToPlay()
                player = audioPlayer
            }
        } catch (_: Exception) {
            failed = true
            onError?.invoke()
            null
        }

    private inner class PlayerDelegate :
        NSObject(),
        AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(
            player: AVAudioPlayer,
            successfully: Boolean,
        ) {
            player.currentTime = 0.0
            onCompletion?.invoke()
        }

        override fun audioPlayerDecodeErrorDidOccur(
            player: AVAudioPlayer,
            error: NSError?,
        ) {
            failed = true
            onError?.invoke()
        }
    }
}
