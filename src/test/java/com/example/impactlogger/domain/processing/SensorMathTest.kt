package com.example.impactlogger.domain.processing

import org.junit.Assert.assertEquals
import org.junit.Test

class SensorMathTest {

    @Test
    fun `gForce of gravity vector is 1`() {
        assertEquals(1f, SensorMath.gForce(0f, 0f, SensorMath.GRAVITY), 0.001f)
    }

    @Test
    fun `magnitude uses all three axes`() {
        assertEquals(5f, SensorMath.magnitude(3f, 4f, 0f), 0.001f)
    }

    @Test
    fun `tilt is 0 when phone lies flat`() {
        assertEquals(0f, SensorMath.tiltDeg(0f, 0f, 9.81f), 0.01f)
    }

    @Test
    fun `tilt is 90 when phone stands on its side`() {
        assertEquals(90f, SensorMath.tiltDeg(9.81f, 0f, 0f), 0.01f)
    }

    @Test
    fun `tilt is 60 for real emulator values`() {
        assertEquals(60f, SensorMath.tiltDeg(-8.5f, 0f, 4.91f), 0.5f)
    }

    @Test
    fun `tilt of zero vector is 0`() {
        assertEquals(0f, SensorMath.tiltDeg(0f, 0f, 0f), 0f)
    }
}
