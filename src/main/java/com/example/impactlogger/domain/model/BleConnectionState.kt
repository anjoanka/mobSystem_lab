package com.example.impactlogger.domain.model

enum class BleConnectionState {
    Disconnected,
    Scanning,
    Connecting,
    Connected,
    Transferring;

    val isConnected: Boolean
        get() = this == Connected || this == Transferring
}
