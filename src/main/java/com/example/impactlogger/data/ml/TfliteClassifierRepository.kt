package com.example.impactlogger.data.ml

import android.content.Context
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.Prediction
import com.example.impactlogger.domain.repository.ClassifierRepository
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TfliteClassifierRepository(
    context: Context,
    private val logger: AppLogger
) : ClassifierRepository {

    private val interpreter: Interpreter? = try {
        Interpreter(loadModelFile(context.applicationContext))
    } catch (e: Exception) {
        logger.e(TAG, "Model loading failed", e)
        null
    }

    override val isAvailable: Boolean get() = interpreter != null

    override fun classify(window: FloatArray): Prediction {
        val engine = interpreter ?: throw IllegalStateException("Model is not loaded")
        require(window.size == ClassifierRepository.WINDOW_SIZE) {
            "Window size must be ${ClassifierRepository.WINDOW_SIZE}, got ${window.size}"
        }
        val start = System.nanoTime()
        val input = arrayOf(window)
        val output = arrayOf(FloatArray(CargoState.MODEL_CLASSES.size))
        engine.run(input, output)
        val timeUs = (System.nanoTime() - start) / 1000

        val probabilities = output[0]
        val best = probabilities.indices.maxBy { probabilities[it] }
        return Prediction(
            state = CargoState.MODEL_CLASSES[best],
            confidence = probabilities[best],
            probabilities = probabilities.toList(),
            inferenceUs = timeUs
        )
    }

    override fun close() {
        interpreter?.close()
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
        const val TAG = "AI"
        const val MODEL_FILE = "impact_classifier.tflite"
    }
}
