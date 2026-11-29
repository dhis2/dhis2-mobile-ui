package org.hisp.dhis.mobile.ui.filepreview

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AudioPlaybackTest {
    private val coordinator = AudioPlaybackCoordinator()

    @Test
    fun togglePlaysAndPauses() {
        val player = FakeAudioPlayer()
        val controller = AudioPlaybackController(player, coordinator)

        controller.togglePlayPause()
        assertTrue(controller.isPlaying)
        assertTrue(player.isPlaying)

        player.positionMs = 1_500
        controller.togglePlayPause()
        assertFalse(controller.isPlaying)
        assertFalse(player.isPlaying)
        assertEquals(1_500, controller.positionMs)
    }

    @Test
    fun playingOneAudioPausesTheOther() {
        val first = AudioPlaybackController(FakeAudioPlayer(), coordinator)
        val second = AudioPlaybackController(FakeAudioPlayer(), coordinator)

        first.play()
        second.play()

        assertFalse(first.isPlaying)
        assertTrue(second.isPlaying)
    }

    @Test
    fun pausedAudioDoesNotPauseTheNextOneLater() {
        val first = AudioPlaybackController(FakeAudioPlayer(), coordinator)
        val second = AudioPlaybackController(FakeAudioPlayer(), coordinator)

        first.play()
        first.pause()
        second.play()
        first.release()

        assertTrue(second.isPlaying)
    }

    @Test
    fun completionGoesBackToTheStart() {
        val player = FakeAudioPlayer()
        val controller = AudioPlaybackController(player, coordinator)
        controller.play()
        player.positionMs = 195_000

        player.complete()

        assertFalse(controller.isPlaying)
        assertEquals(0, controller.positionMs)
        assertEquals(0, player.positionMs)
    }

    @Test
    fun seekMovesToTheFractionOfTheDuration() {
        val player = FakeAudioPlayer(durationMs = 200_000)
        val controller = AudioPlaybackController(player, coordinator)

        controller.seekTo(0.25f)
        assertEquals(50_000, player.positionMs)

        controller.seekTo(2f, totalMs = 10_000)
        assertEquals(10_000, controller.positionMs)
    }

    @Test
    fun failureToPlayMarksTheError() {
        val player = FakeAudioPlayer().apply { failOnPlay = true }
        val controller = AudioPlaybackController(player, coordinator)

        controller.play()

        assertFalse(controller.isPlaying)
        assertTrue(controller.hasError)
    }

    @Test
    fun releaseStopsAndFreesThePlayer() {
        val player = FakeAudioPlayer()
        val controller = AudioPlaybackController(player, coordinator)
        controller.play()

        controller.release()

        assertFalse(controller.isPlaying)
        assertTrue(player.released)
    }
}
