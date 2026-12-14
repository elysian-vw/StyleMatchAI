package com.stylematch.app

import com.stylematch.app.domain.Occasion
import com.stylematch.app.domain.OutfitRecommender
import com.stylematch.app.ml.FashionColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OutfitRecommenderTest {

    @Test
    fun generatesThreeRecommendedItemsAndPaletteForEveryCategoryAndOccasion() {
        val categories = listOf(
            "dress", "hat", "longsleeve", "outwear", "pants",
            "shirt", "shoes", "shorts", "skirt", "t-shirt",
        )
        for (cat in categories) {
            for (occasion in Occasion.entries) {
                val rec = OutfitRecommender.recommend(cat, FashionColor.NAVY, occasion)
                assertEquals(3, rec.recommendedItems.size)
                assertEquals(3, rec.matchingPalette.size)
                assertTrue(rec.stylingTip.isNotBlank())
            }
        }
    }

    @Test
    fun translatesKnownLabelsToIndonesianDisplayNames() {
        assertEquals("Kemeja (Shirt)", OutfitRecommender.getCategoryDisplayName("shirt"))
        assertEquals("Kaos (T-Shirt)", OutfitRecommender.getCategoryDisplayName("t-shirt"))
    }
}
