package com.example.impactlogger.data.remote

import com.example.impactlogger.data.remote.dto.ControlCommandDto
import com.example.impactlogger.data.remote.dto.PushResponseDto
import com.example.impactlogger.data.remote.dto.SensorRecordDto
import com.example.impactlogger.data.remote.dto.TYPE_IMPACT
import com.example.impactlogger.data.remote.dto.TYPE_STATE
import com.example.impactlogger.data.remote.dto.toDto
import com.example.impactlogger.fakes.record
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

private class FakeCloudApi : CloudApi {
    val sent = mutableListOf<SensorRecordDto>()
    var pushName: String? = "-key"
    var control: Response<ControlCommandDto> = Response.success(ControlCommandDto(true))

    override suspend fun sendRecord(record: SensorRecordDto): PushResponseDto {
        sent += record
        return PushResponseDto(pushName)
    }

    override suspend fun getControl(): Response<ControlCommandDto> = control
}

class FirebaseCloudRepositoryTest {

    private val api = FakeCloudApi()
    private val repository = FirebaseCloudRepository(api, "device-1")

    @Test
    fun `upload sends dto and returns firebase key`() = runTest {
        assertEquals("-key", repository.upload(record(action = true)))
        assertEquals("device-1", api.sent.single().deviceId)
        assertEquals(TYPE_IMPACT, api.sent.single().type)
    }

    @Test(expected = IllegalStateException::class)
    fun `empty key is an error`() = runTest {
        api.pushName = null
        repository.upload(record())
    }

    @Test
    fun `led status is read from control node`() = runTest {
        assertTrue(repository.fetchLedStatus())
        api.control = Response.success(null)
        assertFalse(repository.fetchLedStatus())
        api.control = Response.success(ControlCommandDto(null))
        assertFalse(repository.fetchLedStatus())
    }

    @Test(expected = IllegalStateException::class)
    fun `http error is thrown`() = runTest {
        api.control = Response.error(500, "".toResponseBody(null))
        repository.fetchLedStatus()
    }

    @Test
    fun `regular record is a state report`() {
        val dto = record(gForce = 1.2f).toDto("d")
        assertEquals(TYPE_STATE, dto.type)
        assertEquals(1.2f, dto.value, 0f)
        assertEquals("CALM", dto.state)
    }
}
