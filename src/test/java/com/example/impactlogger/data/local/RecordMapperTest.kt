package com.example.impactlogger.data.local

import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.fakes.record
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordMapperTest {

    @Test
    fun `domain record survives round trip through entity`() {
        val original = record(id = 7, timestamp = 123, gForce = 1.7f, action = true, synced = true, state = CargoState.IMPACT)
        val entity = original.toEntity()
        assertEquals("IMPACT", entity.state)
        assertEquals(original, entity.toDomain())
    }

    @Test
    fun `unknown state in database becomes UNKNOWN`() {
        val entity = SensorRecordEntity(1, 1, 1f, 0f, "BROKEN", 0f, actionTriggered = false, synced = false)
        assertEquals(CargoState.UNKNOWN, entity.toDomain().state)
    }
}
