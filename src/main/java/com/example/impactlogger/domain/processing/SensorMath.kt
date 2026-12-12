package com.example.impactlogger.domain.processing

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.sqrt

object SensorMath {
    const val GRAVITY = 9.80665f

    fun magnitude(x: Float, y: Float, z: Float): Float = sqrt(x * x + y * y + z * z)

    fun gForce(x: Float, y: Float, z: Float): Float = magnitude(x, y, z) / GRAVITY

    fun tiltDeg(x: Float, y: Float, z: Float): Float {
        val length = magnitude(x, y, z)
        if (length == 0f) return 0f
        val cos = (z / length).coerceIn(-1f, 1f)
        return acos(cos) * 180f / PI.toFloat()
    }
}
