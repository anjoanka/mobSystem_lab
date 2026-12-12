package com.example.impactlogger.domain.model

sealed interface SyncResult {
    data class Success(val sent: Int, val pending: Int) : SyncResult
    data class Offline(val pending: Int) : SyncResult
    data class Failed(val sent: Int, val pending: Int, val error: Throwable) : SyncResult
}
