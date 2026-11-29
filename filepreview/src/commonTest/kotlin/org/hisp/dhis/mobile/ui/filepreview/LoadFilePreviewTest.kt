package org.hisp.dhis.mobile.ui.filepreview

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.hisp.dhis.mobile.ui.designsystem.component.filepreview.FilePreviewType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class LoadFilePreviewTest {
    private val source = FileSource("/files/report.pdf", "application/pdf")

    @Test
    fun readyWithThumbnailAndInfo() =
        runTest {
            val generator = FakeFilePreviewGenerator(mediaInfo = MediaInfo(pageCount = 12))

            val state = loadFilePreview(source, FilePreviewType.PDF, 100, generator)

            assertIs<FilePreviewState.Ready>(state)
            assertNotNull(state.thumbnail)
            assertEquals(12, state.info.pageCount)
        }

    @Test
    fun imagesDoNotAskForMediaInfo() =
        runTest {
            val generator = FakeFilePreviewGenerator()

            val state = loadFilePreview(source, FilePreviewType.IMAGE, 100, generator)

            assertIs<FilePreviewState.Ready>(state)
            assertEquals(0, generator.mediaInfoCalls)
        }

    @Test
    fun audioIsReadyWithoutThumbnail() =
        runTest {
            val generator = FakeFilePreviewGenerator(mediaInfo = MediaInfo(durationMs = 1_000))

            val state = loadFilePreview(source, FilePreviewType.AUDIO, 100, generator)

            assertIs<FilePreviewState.Ready>(state)
            assertNull(state.thumbnail)
            assertEquals(1_000, state.info.durationMs)
            assertEquals(0, generator.thumbnailCalls)
        }

    @Test
    fun unavailableWhenThereIsNoThumbnail() =
        runTest {
            val generator = FakeFilePreviewGenerator(thumbnail = null)

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(source, FilePreviewType.VIDEO, 100, generator))
        }

    @Test
    fun unavailableWhenGenerationFails() =
        runTest {
            val generator = FakeFilePreviewGenerator(error = IllegalStateException("password protected"))

            assertEquals(FilePreviewState.Unavailable, loadFilePreview(source, FilePreviewType.PDF, 100, generator))
        }

    @Test
    fun cancellationIsNotSwallowed() =
        runTest {
            val generator = FakeFilePreviewGenerator(error = CancellationException("left the form"))

            assertFailsWith<CancellationException> {
                loadFilePreview(source, FilePreviewType.PDF, 100, generator)
            }
        }
}
