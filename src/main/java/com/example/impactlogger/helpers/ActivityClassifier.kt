package com.example.impactlogger.helpers

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class Prediction(
    val label: String,
    val confidence: Float,
    val probabilities: FloatArray,
    val inferenceUs: Long
)

class ActivityClassifier(context: Context) {

    private val interpreter: Interpreter = Interpreter(loadModelFile(context))

    fun classify(sensorWindow: FloatArray): Prediction {
        val start = System.nanoTime()
        val input = arrayOf(sensorWindow)
        val output = arrayOf(FloatArray(LABELS.size))
        interpreter.run(input, output)
        val time = (System.nanoTime() - start) / 1000

        val probabilities = output[0]
        val best = probabilities.indices.maxBy { probabilities[it] }
        return Prediction(LABELS[best], probabilities[best], probabilities, time)
    }

    fun close() {
        interpreter.close()
    }

    private fun loadModelFile(context: Context): ByteBuffer {
        val bytes = context.assets.open(MODEL_FILE).use { it.readBytes() }
        return ByteBuffer.allocateDirect(bytes.size)
            .order(ByteOrder.nativeOrder())
            .apply {
                put(bytes)
                rewind()
            }
    }

    companion object {
        const val MODEL_FILE = "impact_classifier.tflite"
        const val WINDOW_SIZE = 20
        const val LABEL_CALM = "Спокій"
        const val LABEL_MOTION = "Рух"
        const val LABEL_IMPACT = "Удар"
        val LABELS = listOf(LABEL_CALM, LABEL_MOTION, LABEL_IMPACT)
    }
}