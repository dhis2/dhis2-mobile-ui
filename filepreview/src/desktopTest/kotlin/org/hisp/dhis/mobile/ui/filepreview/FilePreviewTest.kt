package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Test tags of the designsystem composables, which are internal to that module.
private const val THUMBNAIL_TAG = "FILE_PREVIEW_THUMBNAIL"
private const val PLACEHOLDER_TAG = "FILE_PREVIEW_PLACEHOLDER"
private const val TIMEOUT_MS = 5_000L

@OptIn(ExperimentalTestApi::class)
class FilePreviewTest {
    @get:Rule
    val rule = createComposeRule()

    private fun setPreview(
        source: FileSource,
        generator: FilePreviewGenerator,
        cache: ThumbnailCache = ThumbnailCache(),
    ) {
        rule.setContent {
            CompositionLocalProvider(
                LocalFilePreviewGenerator provides generator,
                LocalThumbnailCache provides cache,
            ) {
                FilePreview(source)
            }
        }
    }

    @Test
    fun showsTheThumbnailWithThePageCount() {
        setPreview(
            FileSource("/files/report.pdf"),
            FakeFilePreviewGenerator(mediaInfo = MediaInfo(pageCount = 12)),
        )

        rule.waitUntilAtLeastOneExists(hasTestTag(THUMBNAIL_TAG), TIMEOUT_MS)
        rule.waitUntilAtLeastOneExists(hasText("12 pages"), TIMEOUT_MS)
    }

    @Test
    fun showsTheVideoDuration() {
        setPreview(
            FileSource("/files/clip.mp4"),
            FakeFilePreviewGenerator(mediaInfo = MediaInfo(durationMs = 65_000)),
        )

        rule.waitUntilAtLeastOneExists(hasText("1:05"), TIMEOUT_MS)
    }

    @Test
    fun keepsThePlaceholderWhenThePreviewIsUnavailable() {
        val generator = FakeFilePreviewGenerator(thumbnail = null)
        setPreview(FileSource("/files/clip.mp4"), generator)

        rule.waitUntil(TIMEOUT_MS) { generator.thumbnailCalls == 1 }
        rule.waitForIdle()
        rule.onNodeWithTag(PLACEHOLDER_TAG).assertExists()
        rule.onNodeWithTag(THUMBNAIL_TAG).assertDoesNotExist()
    }

    @Test
    fun drawsNothingForFilesWithoutPreview() {
        val generator = FakeFilePreviewGenerator()
        setPreview(FileSource("/files/report.docx"), generator)

        rule.onRoot().onChildren().assertCountEquals(0)
        assertEquals(0, generator.thumbnailCalls)
    }

    @Test
    fun reusesTheCachedPreviewOfTheSameFileVersion() {
        val generator = FakeFilePreviewGenerator()
        val cache = ThumbnailCache()
        val source = FileSource("/files/photo.jpg")
        cache.put(
            ThumbnailCache.Key(source, maxSizePx = 320),
            ThumbnailCache.Entry(generator.stamp!!, FilePreviewState.Ready(generator.thumbnail, MediaInfo())),
        )
        setPreview(source, generator, cache)

        rule.onNodeWithTag(THUMBNAIL_TAG).assertExists()
        rule.waitForIdle()
        assertEquals(0, generator.thumbnailCalls)
    }

    @Test
    fun audioShowsThePlayerWithItsDuration() {
        val generator = FakeFilePreviewGenerator(mediaInfo = MediaInfo(durationMs = 195_000))
        setPreview(FileSource("/files/interview.mp3"), generator)

        rule.waitUntilAtLeastOneExists(hasText("0:00 / 3:15"), TIMEOUT_MS)
        rule.onNodeWithContentDescription("Play").performClick()
        rule.onNodeWithContentDescription("Pause").assertExists()
        assertTrue(generator.audioPlayer!!.isPlaying)
    }

    @Test
    fun audioKeepsThePlaceholderWhenItCannotBePlayed() {
        val generator = FakeFilePreviewGenerator(mediaInfo = MediaInfo(durationMs = 1_000)).apply { audioPlayer = null }
        setPreview(FileSource("/files/interview.mp3"), generator)

        rule.waitUntil(TIMEOUT_MS) { generator.mediaInfoCalls == 1 }
        rule.waitForIdle()
        rule.onNodeWithTag(PLACEHOLDER_TAG).assertExists()
    }

    @Test
    fun audioPlayerIsReleasedWhenThePreviewLeaves() {
        val generator = FakeFilePreviewGenerator(mediaInfo = MediaInfo(durationMs = 1_000))
        var show by mutableStateOf(true)
        rule.setContent {
            CompositionLocalProvider(
                LocalFilePreviewGenerator provides generator,
                LocalThumbnailCache provides ThumbnailCache(),
            ) {
                if (show) FilePreview(FileSource("/files/interview.mp3"))
            }
        }
        rule.waitUntilAtLeastOneExists(hasContentDescription("Play"), TIMEOUT_MS)
        rule.onNodeWithContentDescription("Play").performClick()

        show = false
        rule.waitForIdle()

        assertTrue(generator.audioPlayer!!.released)
    }
}
