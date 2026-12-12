package com.example.impactlogger.domain.model

sealed interface ValidationError {
    data object Empty : ValidationError
    data object NotANumber : ValidationError
    data object NotInteger : ValidationError
    data class OutOfRange(val min: Float, val max: Float) : ValidationError
}
