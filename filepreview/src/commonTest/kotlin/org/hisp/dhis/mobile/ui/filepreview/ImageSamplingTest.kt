package org.hisp.dhis.mobile.ui.filepreview

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageSamplingTest {
    @Test
    fun keepsTheLargestSideAtOrAboveTheRequestedSize() {
        assertEquals(1, sampleSize(400, 200, 300))
        assertEquals(2, sampleSize(400, 200, 200))
        assertEquals(4, sampleSize(4000, 3000, 960))
        assertEquals(1, sampleSize(100, 100, 960))
    }
}
