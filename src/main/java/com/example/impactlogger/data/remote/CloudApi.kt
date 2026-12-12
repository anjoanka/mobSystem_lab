package com.example.impactlogger.data.remote

import com.example.impactlogger.data.remote.dto.ControlCommandDto
import com.example.impactlogger.data.remote.dto.PushResponseDto
import com.example.impactlogger.data.remote.dto.SensorRecordDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface CloudApi {

    @POST("sensor_data.json")
    suspend fun sendRecord(@Body record: SensorRecordDto): PushResponseDto

    @GET("control.json")
    suspend fun getControl(): Response<ControlCommandDto>
}
