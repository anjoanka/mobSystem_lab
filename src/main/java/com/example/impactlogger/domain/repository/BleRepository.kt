package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BleRepository {
    val state: StateFlow<BleConnectionState>
    val connectedDevice: StateFlow<BleDevice?>

    fun isSupported(device: BleDevice): Boolean
    suspend fun scan(): List<BleDevice>
    suspend fun connect(device: BleDevice)
    fun disconnect()
    suspend fun send(command: String): String
    suspend fun readStatus(): String
    fun notifications(): Flow<String>
}
