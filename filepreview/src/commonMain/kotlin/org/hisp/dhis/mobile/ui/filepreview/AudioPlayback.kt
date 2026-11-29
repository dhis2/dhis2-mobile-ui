package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Platform audio player of one file. Creating it must not touch the file: it is created during
 * composition, and the platform prepares the file in the background on the first [play].
 * All calls happen on the main thread.
 */
internal interface AudioPlayer {
    /** Duration in milliseconds, or 0 while unknown. */
    val durationMs: Long

    /** Current position in milliseconds. */
    val positionMs: Long

    /** Called when the audio reaches its end. */
    var onCompletion: (() -> Unit)?

    /** Called when the file cannot be played. */
    var onError: (() -> Unit)?

    fun play()

    fun pause()

    fun seekTo(positionMs: Long)

    fun release()
}

/**
 * Playback state of one audio field, observable by compose. Wraps an [AudioPlayer] and asks the
 * [coordinator] before playing, so only one field plays at a time.
 */
internal class AudioPlaybackController(
    private val player: AudioPlayer,
    private val coordinator: AudioPlaybackCoordinator,
) {
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var hasError by mutableStateOf(false)
        private set

    val durationMs: Long get() = player.durationMs

    init {
        player.onCompletion = {
            isPlaying = false
            positionMs = 0L
            player.seekTo(0L)
            coordinator.release(this)
        }
        player.onError = {
            isPlaying = false
            hasError = true
            coordinator.release(this)
        }
    }

    fun togglePlayPause() = if (isPlaying) pause() else play()

    fun play() {
        coordinator.claim(this)
        try {
            player.play()
            isPlaying = true
        } catch (_: Exception) {
            player.onError?.invoke()
        }
    }

    fun pause() {
        if (isPlaying) {
            player.pause()
            positionMs = player.positionMs
            isPlaying = false
        }
        coordinator.release(this)
    }

    /** Moves to [fraction] (0 to 1) of [totalMs], which falls back to the player's duration. */
    fun seekTo(
        fraction: Float,
        totalMs: Long = durationMs,
    ) {
        positionMs = (fraction.coerceIn(0f, 1f) * totalMs).toLong()
        player.seekTo(positionMs)
    }

    /** Reads the position from the player; called periodically while playing. */
    fun refreshPosition() {
        positionMs = player.positionMs
    }

    fun release() {
        pause()
        player.release()
    }
}

/** Makes sure only one audio plays at a time across the fields of a form. */
internal class AudioPlaybackCoordinator {
    private var current: AudioPlaybackController? = null

    fun claim(controller: AudioPlaybackController) {
        val previous = current
        current = controller
        if (previous != null && previous !== controller) {
            previous.pause()
        }
    }

    fun release(controller: AudioPlaybackController) {
        if (current === controller) current = null
    }
}

internal val LocalAudioPlaybackCoordinator = staticCompositionLocalOf { AudioPlaybackCoordinator() }
