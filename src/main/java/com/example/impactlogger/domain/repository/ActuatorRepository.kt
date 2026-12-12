package com.example.impactlogger.domain.repository

interface ActuatorRepository {
    val hasVibrator: Boolean
    val hasFlash: Boolean
    fun vibrate()
    fun setFlashlight(on: Boolean): Boolean
}
