package org.hisp.dhis.mobile.ui.filepreview

import kotlinx.coroutines.test.runTest
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.junit.Assume.assumeNoException
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.swing.SwingUtilities
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopFilePreviewGeneratorTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val generator = DesktopFilePreviewGenerator()

    @Test
    fun imageThumbnailFitsTheRequestedSize() =
        runTest {
            val file = writeImage("wide.png", 400, 200)

            val thumbnail = generator.thumbnail(FileSource(file.path), FilePreviewType.IMAGE, maxSizePx = 100)

            assertNotNull(thumbnail)
            assertEquals(100, thumbnail.width)
            assertEquals(50, thumbnail.height)
        }

    @Test
    fun imageThumbnailAcceptsFileUris() =
        runTest {
            val file = writeImage("small.png", 40, 20)

            val thumbnail = generator.thumbnail(FileSource(file.toURI().toString()), FilePreviewType.IMAGE, maxSizePx = 100)

            assertEquals(40, thumbnail?.width)
        }

    @Test
    fun unsupportedImageFormatEndsUnavailable() =
        runTest {
            // Not an image ImageIO can read, like WebP or HEIC without extra plugins.
            val file = folder.newFile("photo.webp").apply { writeBytes(ByteArray(64) { it.toByte() }) }

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(FileSource(file.path), FilePreviewType.IMAGE, 100, generator))
        }

    @Test
    fun pdfThumbnailIsTheFirstPageWithThePageCount() =
        runTest {
            val file = writePdf("report.pdf", pages = 3)
            val source = FileSource(file.path)

            val state = loadFilePreview(source, FilePreviewType.PDF, 200, generator)

            assertIs<FilePreviewState.Ready>(state)
            val thumbnail = assertNotNull(state.thumbnail)
            assertEquals(150, thumbnail.width)
            assertEquals(200, thumbnail.height)
            assertEquals(3, state.info.pageCount)
            val pixel = IntArray(1)
            thumbnail.readPixels(pixel, startX = 0, startY = 0, width = 1, height = 1)
            assertEquals(Color.WHITE.rgb, pixel[0])
        }

    @Test
    fun brokenPdfEndsUnavailable() =
        runTest {
            val file = folder.newFile("broken.pdf").apply { writeText("not a pdf") }

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(FileSource(file.path), FilePreviewType.PDF, 200, generator))
        }

    @Test
    fun videoKeepsThePlaceholder() =
        runTest {
            val file = folder.newFile("clip.mp4")

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(FileSource(file.path), FilePreviewType.VIDEO, 200, generator))
        }

    @Test
    fun wavAudioHasDurationAndPlayer() =
        runTest {
            val file = writeWav("note.wav", seconds = 2)
            val source = FileSource(file.path)

            val state = loadFilePreview(source, FilePreviewType.AUDIO, 200, generator)

            assertIs<FilePreviewState.Ready>(state)
            assertDurationAbout(2_000, state.info.durationMs)
            assertNotNull(generator.audioPlayer(source))
        }

    @Test
    fun compressedAudioCannotBePlayed() =
        runTest {
            val file = folder.newFile("note.m4a").apply { writeBytes(ByteArray(64)) }
            val source = FileSource(file.path, "audio/mp4")

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(source, FilePreviewType.AUDIO, 200, generator))
            assertNull(generator.audioPlayer(source))
        }

    @Test
    fun fileStampFollowsTheFile() =
        runTest {
            val file = writeImage("stamp.png", 10, 10)
            val source = FileSource(file.path)
            val before = generator.fileStamp(source)

            file.appendBytes(ByteArray(10))
            file.setLastModified(file.lastModified() + 2_000)

            assertNotNull(before)
            assertTrue(before != generator.fileStamp(source))
            assertNull(generator.fileStamp(FileSource(File(folder.root, "missing.png").path)))
        }

    @Test
    fun audioPlayerPlaysToTheEnd() {
        val file = writeWav("short.wav", seconds = 1)
        val player = generator.audioPlayer(FileSource(file.path))!!
        val completed = CountDownLatch(1)

        SwingUtilities.invokeAndWait {
            player.onCompletion = { completed.countDown() }
            try {
                player.play()
            } catch (e: Exception) {
                // Machines without an audio output (CI) cannot open a clip.
                assumeNoException(e)
            }
        }

        assertTrue(completed.await(5, TimeUnit.SECONDS), "Audio did not finish")
        SwingUtilities.invokeAndWait {
            assertDurationAbout(1_000, player.durationMs)
            player.release()
        }
    }

    private fun writeImage(
        name: String,
        width: Int,
        height: Int,
    ): File {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        image.createGraphics().apply {
            color = Color.BLUE
            fillRect(0, 0, width, height)
            dispose()
        }
        return folder.newFile(name).also { ImageIO.write(image, "png", it) }
    }

    private fun writePdf(
        name: String,
        pages: Int,
    ): File {
        val file = folder.newFile(name)
        PDDocument().use { document ->
            repeat(pages) {
                val page = PDPage(PDRectangle(300f, 400f))
                document.addPage(page)
                PDPageContentStream(document, page).use { content ->
                    content.setNonStrokingColor(Color.BLUE)
                    content.addRect(50f, 300f, 200f, 50f)
                    content.fill()
                }
            }
            document.save(file)
        }
        return file
    }

    private fun writeWav(
        name: String,
        seconds: Int,
        sampleRate: Float = 8_000f,
    ): File {
        val samples = (seconds * sampleRate).toInt()
        val bytes = ByteArray(samples * 2)
        for (i in 0 until samples) {
            val value = (sin(2 * PI * 440 * i / sampleRate) * 6_000).toInt()
            bytes[i * 2] = value.toByte()
            bytes[i * 2 + 1] = (value shr 8).toByte()
        }
        val format = AudioFormat(sampleRate, 16, 1, true, false)
        val file = folder.newFile(name)
        AudioInputStream(ByteArrayInputStream(bytes), format, samples.toLong()).use {
            AudioSystem.write(it, AudioFileFormat.Type.WAVE, file)
        }
        return file
    }

    private fun assertDurationAbout(
        expectedMs: Long,
        actualMs: Long?,
    ) {
        assertNotNull(actualMs)
        assertTrue(abs(actualMs - expectedMs) <= 100, "Duration $actualMs ms, expected about $expectedMs ms")
    }
}
