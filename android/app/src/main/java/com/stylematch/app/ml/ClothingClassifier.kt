package com.stylematch.app.ml

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

data class PredictionItem(
    val label: String,
    val confidence: Float,
)

data class ClassificationResult(
    val topPrediction: PredictionItem,
    val top3: List<PredictionItem>,
    val inferenceTimeMs: Long,
    val isLowConfidence: Boolean,
)

class ClothingClassifier(context: Context) {

    companion object {
        const val MODEL_FILENAME = "model_pakaian.tflite"
        const val LABELS_FILENAME = "labels.txt"
        const val INPUT_SIZE = 224
        const val LOW_CONFIDENCE_THRESHOLD = 0.45f
    }

    private var interpreter: Interpreter? = null
    private val labels: List<String>

    var loadErrorMessage: String? = null
        private set

    val isReady: Boolean
        get() = interpreter != null && labels.isNotEmpty()

    init {
        labels = loadLabels(context)
        try {
            val modelBuffer = loadModelBuffer(context)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(modelBuffer, options)
        } catch (e: Exception) {
            loadErrorMessage =
                "Model '$MODEL_FILENAME' belum tersedia di assets/. Jalankan notebook Colab terlebih dahulu, lalu salin model_pakaian.tflite ke app/src/main/assets/."
            interpreter = null
        }
    }

    private fun loadLabels(context: Context): List<String> {
        return try {
            context.assets.open(LABELS_FILENAME).bufferedReader().useLines { lines ->
                lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
            }
        } catch (e: Exception) {
            listOf(
                "dress", "hat", "longsleeve", "outwear", "pants",
                "shirt", "shoes", "shorts", "skirt", "t-shirt",
            )
        }
    }

    private fun loadModelBuffer(context: Context): ByteBuffer {
        return try {
            val afd = context.assets.openFd(MODEL_FILENAME)
            FileInputStream(afd.fileDescriptor).use { fis ->
                val channel = fis.channel
                val mapped: MappedByteBuffer = channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    afd.startOffset,
                    afd.declaredLength,
                )
                mapped
            }
        } catch (_: Exception) {
            val bytes = context.assets.open(MODEL_FILENAME).use { it.readBytes() }
            ByteBuffer.allocateDirect(bytes.size).apply {
                order(ByteOrder.nativeOrder())
                put(bytes)
                rewind()
            }
        }
    }

    fun classify(bitmap: Bitmap): ClassificationResult {
        val activeInterpreter = interpreter
            ?: throw IllegalStateException(loadErrorMessage ?: "Model TFLite belum siap.")

        val startMs = SystemClock.elapsedRealtime()
        val resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        val inputBuffer = bitmapToFloatBuffer(resized)
        if (resized != bitmap) resized.recycle()

        val numClasses = labels.size
        val outputArray = Array(1) { FloatArray(numClasses) }
        activeInterpreter.run(inputBuffer, outputArray)

        val elapsedMs = SystemClock.elapsedRealtime() - startMs
        val probabilities = outputArray[0]

        val sorted = probabilities.mapIndexed { index, prob ->
            val label = labels.getOrElse(index) { "kelas_$index" }
            PredictionItem(label = label, confidence = prob)
        }.sortedByDescending { it.confidence }

        val top = sorted.first()
        return ClassificationResult(
            topPrediction = top,
            top3 = sorted.take(3),
            inferenceTimeMs = elapsedMs,
            isLowConfidence = top.confidence < LOW_CONFIDENCE_THRESHOLD,
        )
    }

    /**
     * Mengonversi Bitmap 224x224 menjadi ByteBuffer Float32 [0f..255f] RGB.
     * Lapisan Rescaling(1/127.5, offset=-1) sudah tertanam di model TFLite MobileNetV2.
     */
    private fun bitmapToFloatBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * 3)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        for (pixel in pixels) {
            val r = ((pixel shr 16) and 0xFF).toFloat()
            val g = ((pixel shr 8) and 0xFF).toFloat()
            val b = (pixel and 0xFF).toFloat()
            buffer.putFloat(r)
            buffer.putFloat(g)
            buffer.putFloat(b)
        }
        buffer.rewind()
        return buffer
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}
