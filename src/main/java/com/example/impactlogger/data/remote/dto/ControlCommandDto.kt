package com.example.impactlogger.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ControlCommandDto(
    @SerializedName("led_status") val ledStatus: Boolean? = null
)
