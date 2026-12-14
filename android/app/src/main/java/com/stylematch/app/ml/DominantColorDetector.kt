package com.stylematch.app.ml

import android.graphics.Bitmap
import kotlin.math.pow
import kotlin.math.sqrt

enum class FashionColor(
    val displayName: String,
    val hexCode: String,
    val argb: Long,
    val r: Int,
    val g: Int,
    val b: Int,
) {
    HITAM("Hitam", "#19191C", 0xFF19191C, 25, 25, 28),
    PUTIH("Putih", "#F2F2F0", 0xFFF2F2F0, 242, 242, 240),
    ABU_ABU("Abu-abu", "#878A8E", 0xFF878A8E, 135, 138, 142),
    NAVY("Navy", "#1E3058", 0xFF1E3058, 30, 48, 88),
    BIRU("Biru", "#3A76C8", 0xFF3A76C8, 58, 118, 200),
    KREM("Krem / Khaki", "#DAC6A5", 0xFFDAC6A5, 218, 198, 165),
    COKELAT("Cokelat", "#784E34", 0xFF784E34, 120, 78, 52),
    HIJAU_OLIVE("Hijau Olive", "#5C6E44", 0xFF5C6E44, 92, 110, 68),
    MERAH_MAROON("Merah / Maroon", "#9B2A34", 0xFF9B2A34, 155, 42, 52),
    KUNING_MUSTARD("Kuning / Mustard", "#D4A834", 0xFFD4A834, 212, 168, 52),
}

data class DominantColorResult(
    val fashionColor: FashionColor,
    val detectedRgb: Triple<Int, Int, Int>,
    val detectedHex: String,
)

object DominantColorDetector {

    private const val SAMPLE_SIZE = 48
    private const val CLUSTERS = 3
    private const val MAX_ITERATIONS = 10

    fun detectFromBitmap(bitmap: Bitmap): DominantColorResult {
        val width = bitmap.width
        val height = bitmap.height
        val cropX = (width * 0.25f).toInt().coerceIn(0, (width - 1).coerceAtLeast(0))
        val cropY = (height * 0.25f).toInt().coerceIn(0, (height - 1).coerceAtLeast(0))
        val cropW = (width * 0.50f).toInt().coerceIn(1, (width - cropX).coerceAtLeast(1))
        val cropH = (height * 0.50f).toInt().coerceIn(1, (height - cropY).coerceAtLeast(1))

        val centerCrop = Bitmap.createBitmap(bitmap, cropX, cropY, cropW, cropH)
        val scaled = Bitmap.createScaledBitmap(centerCrop, SAMPLE_SIZE, SAMPLE_SIZE, true)

        val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
        scaled.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)

        if (scaled != centerCrop) scaled.recycle()
        if (centerCrop != bitmap) centerCrop.recycle()

        return detectFromPixels(pixels)
    }

    /**
     * Ekstraksi warna dominan menggunakan K-Means (k=3) berbasis piksel RGB.
     * Dipisah dari Android Bitmap agar mudah diuji dengan unit test JVM.
     */
    fun detectFromPixels(argbPixels: IntArray): DominantColorResult {
        if (argbPixels.isEmpty()) {
            return DominantColorResult(
                fashionColor = FashionColor.ABU_ABU,
                detectedRgb = Triple(135, 138, 142),
                detectedHex = "#878A8E",
            )
        }

        val rVals = FloatArray(argbPixels.size)
        val gVals = FloatArray(argbPixels.size)
        val bVals = FloatArray(argbPixels.size)

        for (i in argbPixels.indices) {
            val px = argbPixels[i]
            rVals[i] = ((px shr 16) and 0xFF).toFloat()
            gVals[i] = ((px shr 8) and 0xFF).toFloat()
            bVals[i] = (px and 0xFF).toFloat()
        }

        val k = minOf(CLUSTERS, argbPixels.size)
        val centroidsR = FloatArray(k)
        val centroidsG = FloatArray(k)
        val centroidsB = FloatArray(k)

        // Inisialisasi deterministik merata di sepanjang array piksel
        for (c in 0 until k) {
            val seedIdx = (c * argbPixels.size) / k
            centroidsR[c] = rVals[seedIdx]
            centroidsG[c] = gVals[seedIdx]
            centroidsB[c] = bVals[seedIdx]
        }

        val assignments = IntArray(argbPixels.size)
        val counts = IntArray(k)

        repeat(MAX_ITERATIONS) {
            val sumR = FloatArray(k)
            val sumG = FloatArray(k)
            val sumB = FloatArray(k)
            counts.fill(0)

            for (i in argbPixels.indices) {
                var bestCluster = 0
                var bestDist = Float.MAX_VALUE
                for (c in 0 until k) {
                    val dr = rVals[i] - centroidsR[c]
                    val dg = gVals[i] - centroidsG[c]
                    val db = bVals[i] - centroidsB[c]
                    val dist = dr * dr + dg * dg + db * db
                    if (dist < bestDist) {
                        bestDist = dist
                        bestCluster = c
                    }
                }
                assignments[i] = bestCluster
                sumR[bestCluster] += rVals[i]
                sumG[bestCluster] += gVals[i]
                sumB[bestCluster] += bVals[i]
                counts[bestCluster]++
            }

            for (c in 0 until k) {
                if (counts[c] > 0) {
                    centroidsR[c] = sumR[c] / counts[c]
                    centroidsG[c] = sumG[c] / counts[c]
                    centroidsB[c] = sumB[c] / counts[c]
                }
            }
        }

        var dominantCluster = 0
        for (c in 1 until k) {
            if (counts[c] > counts[dominantCluster]) {
                dominantCluster = c
            }
        }

        val domR = centroidsR[dominantCluster].toInt().coerceIn(0, 255)
        val domG = centroidsG[dominantCluster].toInt().coerceIn(0, 255)
        val domB = centroidsB[dominantCluster].toInt().coerceIn(0, 255)
        val hex = String.format("#%02X%02X%02X", domR, domG, domB)
        val nearest = nearestFashionColor(domR, domG, domB)

        return DominantColorResult(
            fashionColor = nearest,
            detectedRgb = Triple(domR, domG, domB),
            detectedHex = hex,
        )
    }

    fun nearestFashionColor(r: Int, g: Int, b: Int): FashionColor {
        return FashionColor.entries.minBy { fc ->
            sqrt(
                (r - fc.r).toDouble().pow(2) +
                    (g - fc.g).toDouble().pow(2) +
                    (b - fc.b).toDouble().pow(2),
            )
        }
    }
}
