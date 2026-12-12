package com.example.impactlogger.domain.repository

import com.example.impactlogger.domain.model.Prediction

interface ClassifierRepository {
    val isAvailable: Boolean
    fun classify(window: FloatArray): Prediction
    fun close()

    companion object {
        const val WINDOW_SIZE = 20
    }
}
