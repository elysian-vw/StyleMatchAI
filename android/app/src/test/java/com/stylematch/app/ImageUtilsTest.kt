package com.stylematch.app

import com.stylematch.app.util.ImageUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageUtilsTest {

    @Test
    fun keepsDimensionsWhenWithinMaxLimit() {
        assertEquals(1024 to 768, ImageUtils.computeScaledDimensions(1024, 768, 1024))
        assertEquals(800 to 600, ImageUtils.computeScaledDimensions(800, 600, 1024))
    }

    @Test
    fun scalesDownLargePortraitAndLandscapeProportionally() {
        assertEquals(1024 to 512, ImageUtils.computeScaledDimensions(4096, 2048, 1024))
        assertEquals(512 to 1024, ImageUtils.computeScaledDimensions(2048, 4096, 1024))
    }

    @Test
    fun computesPowerOfTwoInSampleSize() {
        assertEquals(1, ImageUtils.calculateInSampleSize(1024, 1024, 1024))
        assertEquals(2, ImageUtils.calculateInSampleSize(4000, 3000, 1024))
    }
}
