package com.example.impactlogger.domain.processing

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CircularBufferTest {

    @Test
    fun `buffer is not full until capacity is reached`() {
        val buffer = CircularBuffer(3)
        buffer.add(1f)
        buffer.add(2f)
        assertFalse(buffer.isFull())
        assertEquals(2, buffer.size)
        assertArrayEquals(floatArrayOf(1f, 2f), buffer.toArray(), 0f)
    }

    @Test
    fun `oldest value is overwritten and order stays chronological`() {
        val buffer = CircularBuffer(3)
        listOf(1f, 2f, 3f, 4f, 5f).forEach { buffer.add(it) }
        assertTrue(buffer.isFull())
        assertArrayEquals(floatArrayOf(3f, 4f, 5f), buffer.toArray(), 0f)
    }

    @Test
    fun `clear empties the buffer`() {
        val buffer = CircularBuffer(2)
        buffer.add(1f)
        buffer.clear()
        assertEquals(0, buffer.size)
        assertEquals(0, buffer.toArray().size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero capacity is rejected`() {
        CircularBuffer(0)
    }
}
