@file:OptIn(ExperimentalForeignApi::class)

package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemFailedToPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.seekToTime
import platform.CoreGraphics.CGRectZero
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.CoreMedia.kCMTimeZero
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.QuartzCore.CATransaction
import platform.UIKit.UIColor
import platform.UIKit.UIView
import platform.darwin.NSObjectProtocol

/**
 * [VideoPlayer] backed by [AVPlayer], drawn by an [AVPlayerLayer] that letterboxes the video,
 * so [aspectRatio] is never needed and stays null. The player is created on the first [play].
 */
internal class IosVideoPlayer(
    private val source: FileSource,
) : VideoPlayer {
    private var player: AVPlayer? = null
    private val observers = mutableListOf<NSObjectProtocol>()
    private var pendingSeekMs = 0L
    private var failed = false

    // Layer of the view on screen, if any: the player and the view are created independently.
    private var playerLayer: AVPlayerLayer? = null

    override val aspectRatio: Float? = null

    override var onCompletion: (() -> Unit)? = null
    override var onError: (() -> Unit)? = null

    override val durationMs: Long
        get() =
            player
                ?.currentItem
                ?.duration
                ?.let { CMTimeGetSeconds(it) }
                ?.takeUnless { it.isNaN() }
                ?.let { (it * 1000).toLong() } ?: 0L

    /** Also reports a file that cannot be loaded, since AVPlayer only signals it through its status. */
    override val positionMs: Long
        get() {
            val currentPlayer = player ?: return pendingSeekMs
            if (currentPlayer.currentItem?.status == AVPlayerItemStatusFailed) fail()
            return CMTimeGetSeconds(currentPlayer.currentTime())
                .takeUnless { it.isNaN() }
                ?.let { (it * 1000).toLong() } ?: 0L
        }

    override fun play() {
        if (failed) return
        val avPlayer = player ?: createPlayer()
        if (pendingSeekMs > 0) {
            avPlayer.seekTo(pendingSeekMs)
            pendingSeekMs = 0L
        }
        avPlayer.play()
    }

    override fun pause() {
        player?.pause()
    }

    override fun seekTo(positionMs: Long) {
        val avPlayer = player
        if (avPlayer != null) avPlayer.seekTo(positionMs) else pendingSeekMs = positionMs
    }

    override fun release() {
        player?.pause()
        observers.forEach { NSNotificationCenter.defaultCenter.removeObserver(it) }
        observers.clear()
        playerLayer?.player = null
        player = null
    }

    @Composable
    override fun VideoSurface(modifier: Modifier) {
        UIKitView(
            factory = {
                PlayerView().also { view ->
                    view.playerLayer.player = player
                    playerLayer = view.playerLayer
                }
            },
            modifier = modifier,
            onRelease = { view ->
                view.playerLayer.player = null
                if (playerLayer === view.playerLayer) playerLayer = null
            },
        )
    }

    private fun createPlayer(): AVPlayer {
        val item = AVPlayerItem(uRL = source.fileURL())
        val avPlayer = AVPlayer(playerItem = item)
        val center = NSNotificationCenter.defaultCenter
        val mainQueue = NSOperationQueue.mainQueue
        observers +=
            center.addObserverForName(AVPlayerItemDidPlayToEndTimeNotification, item, mainQueue) { _ ->
                avPlayer.seekToTime(kCMTimeZero.readValue())
                onCompletion?.invoke()
            }
        observers +=
            center.addObserverForName(AVPlayerItemFailedToPlayToEndTimeNotification, item, mainQueue) { _ -> fail() }
        player = avPlayer
        playerLayer?.player = avPlayer
        return avPlayer
    }

    private fun fail() {
        if (failed) return
        failed = true
        onError?.invoke()
    }
}

private fun AVPlayer.seekTo(positionMs: Long) {
    val zero = kCMTimeZero.readValue()
    seekToTime(CMTimeMakeWithSeconds(positionMs / 1000.0, 600), toleranceBefore = zero, toleranceAfter = zero)
}

/** View whose [playerLayer] follows its bounds. Taps go through to compose, which owns the controls. */
private class PlayerView : UIView(frame = CGRectZero.readValue()) {
    val playerLayer =
        AVPlayerLayer().apply {
            videoGravity = AVLayerVideoGravityResizeAspect
        }

    init {
        backgroundColor = UIColor.blackColor
        userInteractionEnabled = false
        layer.addSublayer(playerLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        // Without this the layer animates to its new size.
        CATransaction.begin()
        CATransaction.setDisableActions(true)
        playerLayer.frame = bounds
        CATransaction.commit()
    }
}
