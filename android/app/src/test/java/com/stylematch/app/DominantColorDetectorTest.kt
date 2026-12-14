package com.stylematch.app

import com.stylematch.app.ml.DominantColorDetector
import com.stylematch.app.ml.FashionColor
import org.junit.Assert.assertEquals
import org.junit.Test

class DominantColorDetectorTest {

    @Test
    fun detectsNavyDominantColorWhenNavyPixelsMajority() {
        val navyPixel = (0xFF shl 24) or (30 shl 16) or (48 shl 8) or 88
        val whitePixel = (0xFF shl 24) or (242 shl 16) or (242 shl 8) or 240
        val pixels = IntArray(100) { idx -> if (idx < 80) navyPixel else whitePixel }

        val result = DominantColorDetector.detectFromPixels(pixels)
        assertEquals(FashionColor.NAVY, result.fashionColor)
    }

    @Test
    fun mapsNearBlackToHitam() {
        val nearBlack = DominantColorDetector.nearestFashionColor(20, 22, 25)
        assertEquals(FashionColor.HITAM, nearBlack)
    }

    @Test
    fun mapsCreamRgbToKrem() {
        val krem = DominantColorDetector.nearestFashionColor(215, 195, 162)
        assertEquals(FashionColor.KREM, krem)
    }
}
