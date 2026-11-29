package org.hisp.dhis.mobile.ui.filepreview

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class AndroidFilePreviewGeneratorTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val generator = AndroidFilePreviewGenerator(context)
    private val dir = File(context.cacheDir, "filepreview-test").apply { mkdirs() }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun videoThumbnailIsAFrameAndInfoHasTheDuration() =
        runTest {
            val file = File(dir, "clip.mp4").also { TestMedia.writeVideo(it, frames = 30, fps = 15) }
            val source = FileSource(file.path)

            val thumbnail = generator.thumbnail(source, FilePreviewType.VIDEO, maxSizePx = 160)
            val info = generator.mediaInfo(source, FilePreviewType.VIDEO)

            assertNotNull(thumbnail)
            assertEquals(160, maxOf(thumbnail!!.width, thumbnail.height))
            assertDurationAbout(2_000, info.durationMs)
        }

    @Test
    fun audioHasDurationAndNoThumbnail() =
        runTest {
            val file = File(dir, "note.m4a").also { TestMedia.writeAudio(it, seconds = 2) }
            val source = FileSource(file.path)

            assertNull(generator.thumbnail(source, FilePreviewType.AUDIO, maxSizePx = 160))
            assertDurationAbout(2_000, generator.mediaInfo(source, FilePreviewType.AUDIO).durationMs)
        }

    @Test
    fun brokenVideoEndsUnavailable() =
        runTest {
            val file = File(dir, "broken.mp4").apply { writeText("not a video") }

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(FileSource(file.path), FilePreviewType.VIDEO, 160, generator))
        }

    @Test
    fun audioPlayerPlaysToTheEnd() {
        val file = File(dir, "short.m4a").also { TestMedia.writeAudio(it, seconds = 1) }
        val player = generator.audioPlayer(FileSource(file.path))
        val completed = CountDownLatch(1)
        val instrumentation = InstrumentationRegistry.getInstrumentation()

        instrumentation.runOnMainSync {
            player.onCompletion = { completed.countDown() }
            player.play()
        }

        assertTrue("Audio did not finish", completed.await(10, TimeUnit.SECONDS))
        instrumentation.runOnMainSync {
            assertDurationAbout(1_000, player.durationMs)
            player.release()
        }
    }

    @Test
    fun audioPlayerReportsMissingFiles() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        lateinit var controller: AudioPlaybackController

        instrumentation.runOnMainSync {
            val player = generator.audioPlayer(FileSource(File(dir, "missing.m4a").path))
            controller = AudioPlaybackController(player, AudioPlaybackCoordinator())
            controller.play()
        }

        // The error may come synchronously or from the asynchronous preparation.
        var hasError = false
        repeat(50) {
            instrumentation.runOnMainSync { hasError = controller.hasError && !controller.isPlaying }
            if (hasError) return@repeat
            Thread.sleep(100)
        }
        assertTrue(hasError)
    }

    private fun assertDurationAbout(
        expectedMs: Long,
        actualMs: Long?,
    ) {
        assertNotNull(actualMs)
        assertTrue("Duration $actualMs ms, expected about $expectedMs ms", kotlin.math.abs(actualMs!! - expectedMs) <= 150)
    }

    @Test
    fun imageThumbnailFitsTheRequestedSize() =
        runTest {
            val file = writeImage("wide.png", 400, 200, Bitmap.CompressFormat.PNG)

            val thumbnail = generator.thumbnail(FileSource(file.path), FilePreviewType.IMAGE, maxSizePx = 100)

            assertNotNull(thumbnail)
            assertEquals(100, thumbnail!!.width)
            assertEquals(50, thumbnail.height)
        }

    @Test
    fun imageThumbnailFollowsTheExifOrientation() =
        runTest {
            val file = writeImage("rotated.jpg", 400, 200, Bitmap.CompressFormat.JPEG)
            ExifInterface(file.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }

            val thumbnail = generator.thumbnail(FileSource(file.path), FilePreviewType.IMAGE, maxSizePx = 100)

            assertNotNull(thumbnail)
            assertEquals(50, thumbnail!!.width)
            assertEquals(100, thumbnail.height)
        }

    @Test
    fun imageThumbnailAcceptsFileUris() =
        runTest {
            val file = writeImage("uri.png", 40, 20, Bitmap.CompressFormat.PNG)

            val thumbnail = generator.thumbnail(FileSource("file://${file.path}"), FilePreviewType.IMAGE, maxSizePx = 100)

            assertNotNull(thumbnail)
            assertEquals(40, thumbnail!!.width)
        }

    @Test
    fun pdfThumbnailIsTheFirstPageOnWhitePaper() =
        runTest {
            val file = writePdf("report.pdf", pages = 3)
            val source = FileSource(file.path)

            val thumbnail = generator.thumbnail(source, FilePreviewType.PDF, maxSizePx = 200)
            val info = generator.mediaInfo(source, FilePreviewType.PDF)

            assertNotNull(thumbnail)
            assertEquals(150, thumbnail!!.width)
            assertEquals(200, thumbnail.height)
            val pixels = IntArray(1)
            thumbnail.readPixels(pixels, startX = 0, startY = 0, width = 1, height = 1)
            assertEquals(Color.WHITE, pixels[0])
            assertEquals(3, info.pageCount)
        }

    @Test
    fun brokenPdfEndsUnavailable() =
        runTest {
            val file = File(dir, "broken.pdf").apply { writeText("not a pdf") }

            val state = loadFilePreview(FileSource(file.path), FilePreviewType.PDF, 200, generator)

            assertEquals(FilePreviewState.Unavailable, state)
        }

    @Test
    fun missingFileEndsUnavailableAndHasNoStamp() =
        runTest {
            val source = FileSource(File(dir, "missing.png").path)

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(source, FilePreviewType.IMAGE, 200, generator))
            assertNull(generator.fileStamp(source))
        }

    @Test
    fun fileStampChangesWhenTheFileChanges() =
        runTest {
            val file = writeImage("stamp.png", 10, 10, Bitmap.CompressFormat.PNG)
            val source = FileSource(file.path)
            val before = generator.fileStamp(source)

            file.writeBytes(file.readBytes() + ByteArray(10))
            file.setLastModified(file.lastModified() + 2_000)

            assertNotNull(before)
            assertTrue(before != generator.fileStamp(source))
        }

    @Test
    fun sampleSizeKeepsTheImageAboveTheRequestedSize() {
        assertEquals(1, sampleSize(400, 200, 300))
        assertEquals(2, sampleSize(400, 200, 200))
        assertEquals(4, sampleSize(4000, 3000, 960))
    }

    private fun writeImage(
        name: String,
        width: Int,
        height: Int,
        format: Bitmap.CompressFormat,
    ): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        return File(dir, name).apply { outputStream().use { bitmap.compress(format, 90, it) } }
    }

    private fun writePdf(
        name: String,
        pages: Int,
    ): File {
        val document = PdfDocument()
        repeat(pages) { index ->
            val page = document.startPage(PdfDocument.PageInfo.Builder(300, 400, index + 1).create())
            page.canvas.drawRect(50f, 50f, 250f, 100f, Paint().apply { color = Color.BLUE })
            document.finishPage(page)
        }
        val file = File(dir, name)
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }
}
