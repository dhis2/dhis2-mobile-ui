package org.hisp.dhis.mobile.ui.filepreview

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ThumbnailCacheTest {
    private fun key(name: String) = ThumbnailCache.Key(FileSource(name), maxSizePx = 100)

    private fun entry(stamp: Long) =
        ThumbnailCache.Entry(
            stamp = FileStamp(sizeBytes = stamp, lastModifiedMs = stamp),
            state = FilePreviewState.Ready(thumbnail = null, info = MediaInfo()),
        )

    @Test
    fun returnsWhatWasPut() {
        val cache = ThumbnailCache()
        cache.put(key("a"), entry(1))

        assertEquals(entry(1), cache.get(key("a")))
        assertNull(cache.get(key("b")))
    }

    @Test
    fun sameFileAtAnotherSizeIsAnotherEntry() {
        val cache = ThumbnailCache()
        cache.put(key("a"), entry(1))

        assertNull(cache.get(ThumbnailCache.Key(FileSource("a"), maxSizePx = 200)))
    }

    @Test
    fun putReplacesTheEntryOfTheSameKey() {
        val cache = ThumbnailCache()
        cache.put(key("a"), entry(1))
        cache.put(key("a"), entry(2))

        assertEquals(entry(2), cache.get(key("a")))
        assertEquals(1, cache.size)
    }

    @Test
    fun evictsTheLeastRecentlyUsedEntry() {
        val cache = ThumbnailCache(maxEntries = 2)
        cache.put(key("a"), entry(1))
        cache.put(key("b"), entry(2))
        cache.get(key("a"))
        cache.put(key("c"), entry(3))

        assertNotNull(cache.get(key("a")))
        assertNull(cache.get(key("b")))
        assertNotNull(cache.get(key("c")))
        assertEquals(2, cache.size)
    }
}
