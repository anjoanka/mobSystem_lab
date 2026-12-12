package com.example.impactlogger.data.actuator

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.VibrationEffect
import android.os.VibratorManager
import com.example.impactlogger.core.logging.AppLogger
import com.example.impactlogger.domain.repository.ActuatorRepository

class AndroidActuatorRepository(
    context: Context,
    private val logger: AppLogger
) : ActuatorRepository {

    private val appContext = context.applicationContext
    private val vibrator = appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
    private val cameraManager = appContext.getSystemService(CameraManager::class.java)

    override val hasVibrator: Boolean = vibrator?.hasVibrator() == true
    override val hasFlash: Boolean =
        appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)

    private val cameraId: String? = if (hasFlash) findFlashCamera() else null

    override fun vibrate() {
        val v = vibrator
        if (v == null || !hasVibrator) {
            logger.w(TAG, "Vibrator is not available")
            return
        }
        v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1))
        logger.d(TAG, "Vibration: alarm")
    }

    override fun setFlashlight(on: Boolean): Boolean {
        val id = cameraId
        if (id == null || cameraManager == null) {
            logger.w(TAG, "Flashlight is not available, virtual mode (${if (on) "ON" else "OFF"})")
            return false
        }
        return try {
            cameraManager.setTorchMode(id, on)
            logger.d(TAG, "Flashlight: ${if (on) "ON" else "OFF"}")
            true
        } catch (e: Exception) {
            logger.e(TAG, "Flashlight error", e)
            false
        }
    }

    private fun findFlashCamera(): String? = try {
        val manager = cameraManager
        manager?.cameraIdList?.firstOrNull { id ->
            manager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    } catch (e: Exception) {
        logger.e(TAG, "Camera lookup failed", e)
        null
    }

    companion object {
        const val TAG = "Actuator"
    }
}
