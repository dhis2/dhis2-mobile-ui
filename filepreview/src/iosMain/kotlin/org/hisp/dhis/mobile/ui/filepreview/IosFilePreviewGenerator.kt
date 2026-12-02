@file:OptIn(ExperimentalForeignApi::class)

package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import platform.AVFoundation.AVAssetImageGenerator
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.duration
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGSizeMake
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileModificationDate
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.timeIntervalSince1970
import platform.PDFKit.PDFDocument
import platform.PDFKit.kPDFDisplayBoxMediaBox
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.posix.memcpy
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * iOS generator:
 * - images decoded with UIImage (backed by ImageIO) and downscaled with Skia;
 * - PDFs with PDFKit, which renders the thumbnail at the target size directly;
 * - video frames with AVFoundation, which also scales while decoding;
 * - audio playback with AVFoundation (see [IosAudioPlayer]); no waveform thumbnail;
 * - video playback with AVPlayer (see [IosVideoPlayer]).
 */
internal class IosFilePreviewGenerator : FilePreviewGenerator {
    override suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap? =
        when (type) {
            FilePreviewType.IMAGE -> imageThumbnail(source, maxSizePx)
            FilePreviewType.PDF -> pdfThumbnail(source, maxSizePx)
            FilePreviewType.VIDEO -> videoFrame(source, maxSizePx)
            FilePreviewType.AUDIO -> null
        }

    override suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo =
        when (type) {
            FilePreviewType.PDF -> MediaInfo(pageCount = pdfDocument(source).pageCount().toInt())
            FilePreviewType.VIDEO, FilePreviewType.AUDIO -> MediaInfo(durationMs = assetDurationMs(source))
            FilePreviewType.IMAGE -> MediaInfo()
        }

    override suspend fun fileStamp(source: FileSource): FileStamp? {
        val attributes = NSFileManager.defaultManager.attributesOfItemAtPath(source.filePath(), null) ?: return null
        val size = attributes[NSFileSize] as? NSNumber ?: return null
        val modified = attributes[NSFileModificationDate] as? NSDate ?: return null
        return FileStamp(size.longLongValue, (modified.timeIntervalSince1970 * 1000).toLong())
    }

    override fun audioPlayer(source: FileSource): AudioPlayer = IosAudioPlayer(source)

    override fun videoPlayer(source: FileSource): VideoPlayer = IosVideoPlayer(source)

    private fun imageThumbnail(
        source: FileSource,
        maxSizePx: Int,
    ): ImageBitmap? {
        val uiImage = UIImage.imageWithContentsOfFile(source.filePath()) ?: return null
        return uiImage.toSkiaImage().scaledToFit(maxSizePx).toComposeImageBitmap()
    }

    private fun pdfThumbnail(
        source: FileSource,
        maxSizePx: Int,
    ): ImageBitmap? {
        val document = pdfDocument(source)
        if (document.pageCount().toInt() == 0) return null
        val page = document.pageAtIndex(0u) ?: return null
        val (width, height) = page.boundsForBox(kPDFDisplayBoxMediaBox).useContents { size.width to size.height }
        if (width <= 0.0 || height <= 0.0) return null
        val scale = maxSizePx / max(width, height)
        val size = CGSizeMake(width * scale, height * scale)
        return page.thumbnailOfSize(size, forBox = kPDFDisplayBoxMediaBox).toSkiaImage().toComposeImageBitmap()
    }

    /** A frame about one second in (or halfway, for shorter clips), avoiding black first frames. */
    private fun videoFrame(
        source: FileSource,
        maxSizePx: Int,
    ): ImageBitmap? {
        val asset = AVURLAsset(source.fileURL(), null)
        val generator = AVAssetImageGenerator(asset)
        generator.appliesPreferredTrackTransform = true
        generator.maximumSize = CGSizeMake(maxSizePx.toDouble(), maxSizePx.toDouble())
        val targetSeconds = minOf(1.0, CMTimeGetSeconds(asset.duration) / 2)
        val time = CMTimeMakeWithSeconds(targetSeconds, 600)
        val cgImage = generator.copyCGImageAtTime(time, null, null) ?: return null
        return try {
            UIImage.imageWithCGImage(cgImage).toSkiaImage().toComposeImageBitmap()
        } finally {
            CGImageRelease(cgImage)
        }
    }

    private fun pdfDocument(source: FileSource): PDFDocument = PDFDocument(source.fileURL())

    private fun assetDurationMs(source: FileSource): Long? {
        val asset = AVURLAsset(source.fileURL(), null)
        val seconds = CMTimeGetSeconds(asset.duration)
        return if (seconds.isNaN()) null else (seconds * 1000).roundToLong()
    }
}

internal fun FileSource.filePath(): String = if (path.startsWith("file://")) NSURL(string = path).path.orEmpty() else path

internal fun FileSource.fileURL(): NSURL = if (path.startsWith("file://")) NSURL(string = path) else NSURL.fileURLWithPath(path)

private fun UIImage.toSkiaImage(): Image {
    val data = UIImagePNGRepresentation(this) ?: error("Could not get PNG representation")
    return Image.makeFromEncoded(data.toByteArray())
}

private fun Image.scaledToFit(maxSizePx: Int): Image {
    val largestSide = max(width, height)
    if (largestSide <= maxSizePx) return this
    val scale = maxSizePx.toFloat() / largestSide
    val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
    val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
    val surface = Surface.makeRasterN32Premul(targetWidth, targetHeight)
    surface.canvas.drawImageRect(
        this,
        Rect.makeWH(width.toFloat(), height.toFloat()),
        Rect.makeWH(targetWidth.toFloat(), targetHeight.toFloat()),
        Paint(),
    )
    return surface.makeImageSnapshot()
}

internal fun NSData.toByteArray(): ByteArray {
    val length = this.length.toInt()
    val byteArray = ByteArray(length)
    byteArray.usePinned { pinned ->
        memcpy(pinned.addressOf(0), this.bytes, this.length)
    }
    return byteArray
}
