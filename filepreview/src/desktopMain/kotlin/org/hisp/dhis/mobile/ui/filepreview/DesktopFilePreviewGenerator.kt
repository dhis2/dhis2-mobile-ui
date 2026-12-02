package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.apache.pdfbox.Loader
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.net.URI
import javax.imageio.ImageIO
import javax.sound.sampled.AudioSystem
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Desktop (JVM) generator:
 * - images with ImageIO: JPEG, PNG, GIF and BMP; WebP, HEIC and SVG keep the placeholder, and
 *   the EXIF orientation is not applied;
 * - PDFs with Apache PDFBox;
 * - no video frames: there is no light way to decode video on the JVM;
 * - audio with javax.sound, which only reads WAV and AIFF.
 */
internal class DesktopFilePreviewGenerator : FilePreviewGenerator {
    override suspend fun thumbnail(
        source: FileSource,
        type: FilePreviewType,
        maxSizePx: Int,
    ): ImageBitmap? =
        when (type) {
            FilePreviewType.IMAGE -> readImage(source.file(), maxSizePx)
            FilePreviewType.PDF -> renderFirstPdfPage(source.file(), maxSizePx)
            FilePreviewType.VIDEO, FilePreviewType.AUDIO -> null
        }?.toComposeImageBitmap()

    override suspend fun mediaInfo(
        source: FileSource,
        type: FilePreviewType,
    ): MediaInfo =
        when (type) {
            FilePreviewType.PDF -> MediaInfo(pageCount = Loader.loadPDF(source.file()).use { it.numberOfPages })
            FilePreviewType.AUDIO -> MediaInfo(durationMs = audioDurationMs(source.file()))
            FilePreviewType.IMAGE, FilePreviewType.VIDEO -> MediaInfo()
        }

    override suspend fun fileStamp(source: FileSource): FileStamp? {
        val file = source.file()
        return if (file.isFile) FileStamp(file.length(), file.lastModified()) else null
    }

    override fun audioPlayer(source: FileSource): AudioPlayer? = if (source.isPlayableAudio()) DesktopAudioPlayer(source.file()) else null

    // Video playback on desktop is not supported yet: the thumbnail stays.
    override fun videoPlayer(source: FileSource): VideoPlayer? = null

    /** Reads only every n-th pixel of large images, so they are never decoded at full size. */
    private fun readImage(
        file: File,
        maxSizePx: Int,
    ): BufferedImage? =
        ImageIO.createImageInputStream(file)?.use { input ->
            val reader = ImageIO.getImageReaders(input).asSequence().firstOrNull() ?: return null
            try {
                reader.input = input
                val sample = sampleSize(reader.getWidth(0), reader.getHeight(0), maxSizePx)
                val param = reader.defaultReadParam.apply { setSourceSubsampling(sample, sample, 0, 0) }
                reader.read(0, param)?.scaledToFit(maxSizePx)
            } finally {
                reader.dispose()
            }
        }

    /** Password-protected PDFs throw InvalidPasswordException, handled by the caller. */
    private fun renderFirstPdfPage(
        file: File,
        maxSizePx: Int,
    ): BufferedImage? =
        Loader.loadPDF(file).use { document ->
            if (document.numberOfPages == 0) return null
            val box = document.getPage(0).cropBox
            // Scale 1 renders at 72 dpi, one pixel per PDF point.
            val scale = maxSizePx / max(box.width, box.height)
            PDFRenderer(document).renderImage(0, scale, ImageType.RGB)
        }

    private fun audioDurationMs(file: File): Long? {
        val format = AudioSystem.getAudioFileFormat(file)
        val frames = format.frameLength.takeIf { it > 0 } ?: return null
        return (frames * 1000L / format.format.frameRate).toLong()
    }
}

internal fun FileSource.file(): File = if (path.startsWith("file:")) File(URI(path)) else File(path)

private val playableAudioExtensions = setOf("wav", "aif", "aiff")

private fun FileSource.isPlayableAudio(): Boolean {
    val mime = mimeType?.substringBefore(';')?.trim()?.lowercase()
    return mime in setOf("audio/wav", "audio/x-wav", "audio/wave", "audio/aiff", "audio/x-aiff") ||
        path.substringAfterLast('.', "").lowercase() in playableAudioExtensions
}

private fun BufferedImage.scaledToFit(maxSizePx: Int): BufferedImage {
    val largestSide = max(width, height)
    if (largestSide <= maxSizePx) return this
    val scale = maxSizePx.toFloat() / largestSide
    val scaled =
        BufferedImage(
            (width * scale).roundToInt().coerceAtLeast(1),
            (height * scale).roundToInt().coerceAtLeast(1),
            BufferedImage.TYPE_INT_ARGB,
        )
    val graphics = scaled.createGraphics()
    try {
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        graphics.drawImage(this, 0, 0, scaled.width, scaled.height, null)
    } finally {
        graphics.dispose()
    }
    return scaled
}
