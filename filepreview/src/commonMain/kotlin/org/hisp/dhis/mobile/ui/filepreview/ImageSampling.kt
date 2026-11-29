package org.hisp.dhis.mobile.ui.filepreview

import kotlin.math.max

/**
 * Largest power of two to subsample an image by while keeping its largest side at or above
 * [maxSizePx], so large images are never decoded at full size.
 */
internal fun sampleSize(
    width: Int,
    height: Int,
    maxSizePx: Int,
): Int {
    var sample = 1
    while (max(width, height) / (sample * 2) >= maxSizePx) {
        sample *= 2
    }
    return sample
}
