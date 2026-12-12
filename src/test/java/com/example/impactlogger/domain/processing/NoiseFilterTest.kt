package com.example.impactlogger.domain.processing

import com.example.impactlogger.domain.model.AccelerometerSample
import org.junit.Assert.assertEquals
import org.junit.Test

class NoiseFilterTest {

    @Test
    fun `first sample passes without smoothing`() {
        val filter = NoiseFilter(alpha = 0.2f)
        val sample = AccelerometerSample(1f, 2f, 3f)
        assertEquals(sample, filter.smooth(sample))
    }

    @Test
    fun `low pass moves only part of the way to a new value`() {
        val filter = NoiseFilter(alpha = 0.2f)
        filter.smooth(AccelerometerSample(0f, 0f, 10f))
        val result = filter.smooth(AccelerometerSample(10f, 0f, 0f))
        assertEquals(2f, result.x, 0.001f)
        assertEquals(8f, result.z, 0.001f)
    }

    @Test
    fun `reset forgets previous gravity`() {
        val filter = NoiseFilter(alpha = 0.2f)
        filter.smooth(AccelerometerSample(0f, 0f, 10f))
        filter.reset()
        val sample = AccelerometerSample(10f, 0f, 0f)
        assertEquals(sample, filter.smooth(sample))
    }

    @Test
    fun `small jitter inside dead zone becomes exactly 1g`() {
        val filter = NoiseFilter(deadZoneG = 0.03f)
        assertEquals(1f, filter.denoiseGForce(1.02f), 0f)
        assertEquals(1f, filter.denoiseGForce(0.98f), 0f)
    }

    @Test
    fun `real movement outside dead zone is kept`() {
        val filter = NoiseFilter(deadZoneG = 0.03f)
        assertEquals(1.5f, filter.denoiseGForce(1.5f), 0f)
        assertEquals(0.5f, filter.denoiseGForce(0.5f), 0f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `alpha outside range is rejected`() {
        NoiseFilter(alpha = 1.5f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative dead zone is rejected`() {
        NoiseFilter(deadZoneG = -0.1f)
    }
}
