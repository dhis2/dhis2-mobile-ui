package org.hisp.dhis.mobile.ui.filepreview

import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent
import javax.swing.SwingUtilities

/**
 * [AudioPlayer] backed by a javax.sound [Clip], for WAV and AIFF files. The clip is opened on the
 * first [play]; it loads the whole file in memory, which is fine for short field recordings.
 */
internal class DesktopAudioPlayer(
    private val file: File,
) : AudioPlayer {
    private var clip: Clip? = null
    private var pendingSeekMs = 0L

    override var onCompletion: (() -> Unit)? = null
    override var onError: (() -> Unit)? = null

    override val durationMs: Long
        get() = clip?.microsecondLength?.div(1000) ?: 0L

    override val positionMs: Long
        get() = clip?.microsecondPosition?.div(1000) ?: pendingSeekMs

    override fun play() {
        val clip = clip ?: openClip()
        if (clip.framePosition >= clip.frameLength) clip.framePosition = 0
        clip.start()
    }

    override fun pause() {
        clip?.stop()
    }

    override fun seekTo(positionMs: Long) {
        pendingSeekMs = positionMs
        clip?.microsecondPosition = positionMs * 1000
    }

    override fun release() {
        clip?.close()
        clip = null
    }

    private fun openClip(): Clip {
        val clip = AudioSystem.getClip()
        AudioSystem.getAudioInputStream(file).use { clip.open(it) }
        clip.microsecondPosition = pendingSeekMs * 1000
        clip.addLineListener { event ->
            // STOP also fires on pause(): only the end of the audio counts as completion.
            if (event.type == LineEvent.Type.STOP && clip.framePosition >= clip.frameLength) {
                // Line events come from the audio thread; the controller lives on the main one.
                SwingUtilities.invokeLater { onCompletion?.invoke() }
            }
        }
        this.clip = clip
        return clip
    }
}
