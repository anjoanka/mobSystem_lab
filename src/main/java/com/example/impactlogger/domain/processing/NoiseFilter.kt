package com.example.impactlogger.domain.processing

import com.example.impactlogger.domain.model.AccelerometerSample
import kotlin.math.abs

class NoiseFilter(
    private val alpha: Float = DEFAULT_ALPHA,
    private val deadZoneG: Float = DEFAULT_DEAD_ZONE_G
) {
    private var gravity: AccelerometerSample? = null

    init {
        require(alpha in 0f..1f) { "alpha must be in 0..1" }
        require(deadZoneG >= 0f) { "deadZone must be >= 0" }
    }

    fun smooth(sample: AccelerometerSample): AccelerometerSample {
        val previous = gravity
        val result = if (previous == null) {
            sample
        } else {
            AccelerometerSample(
                x = previous.x + alpha * (sample.x - previous.x),
                y = previous.y + alpha * (sample.y - previous.y),
                z = previous.z + alpha * (sample.z - previous.z),
                timestamp = sample.timestamp
            )
        }
        gravity = result
        return result
    }

    fun denoiseGForce(gForce: Float): Float =
        if (abs(gForce - 1f) < deadZoneG) 1f else gForce

    fun reset() {
        gravity = null
    }

    companion object {
        const val DEFAULT_ALPHA = 0.2f
        const val DEFAULT_DEAD_ZONE_G = 0.03f
    }
}
