package com.example.impactlogger.core

import com.example.impactlogger.core.coroutines.DefaultDispatcherProvider
import com.example.impactlogger.core.time.SystemTimeProvider
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreTest {

    @Test
    fun `system time is close to current time`() {
        val diff = kotlin.math.abs(SystemTimeProvider().now() - System.currentTimeMillis())
        assertTrue(diff < 1000)
    }

    @Test
    fun `default dispatchers`() {
        val provider = DefaultDispatcherProvider()
        assertSame(Dispatchers.IO, provider.io)
        assertSame(Dispatchers.Default, provider.default)
    }
}
