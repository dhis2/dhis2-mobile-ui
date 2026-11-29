package org.hisp.dhis.mobile.ui.filepreview

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * In-memory LRU cache of generated previews, so they are not generated again on every
 * recomposition or when the user comes back to the form. An entry is only valid for the
 * [FileStamp] it was generated from.
 *
 * Not thread safe: it is only used from the composition and its main-thread coroutines.
 */
internal class ThumbnailCache(
    private val maxEntries: Int = DEFAULT_MAX_ENTRIES,
) {
    data class Key(
        val source: FileSource,
        val maxSizePx: Int,
    )

    data class Entry(
        val stamp: FileStamp,
        val state: FilePreviewState.Ready,
    )

    // Insertion order doubles as access order: get() moves the entry to the end.
    private val entries = LinkedHashMap<Key, Entry>()

    val size: Int get() = entries.size

    fun get(key: Key): Entry? {
        val entry = entries.remove(key) ?: return null
        entries[key] = entry
        return entry
    }

    fun put(
        key: Key,
        entry: Entry,
    ) {
        entries.remove(key)
        entries[key] = entry
        while (entries.size > maxEntries) {
            entries.remove(entries.keys.first())
        }
    }

    companion object {
        // Each thumbnail is at most a few MB, so this keeps the cache in the tens of MB.
        const val DEFAULT_MAX_ENTRIES = 16
    }
}

private val sharedThumbnailCache = ThumbnailCache()

internal val LocalThumbnailCache = staticCompositionLocalOf { sharedThumbnailCache }
