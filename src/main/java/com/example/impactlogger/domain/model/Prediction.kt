package com.example.impactlogger.domain.model

data class Prediction(
    val state: CargoState,
    val confidence: Float,
    val probabilities: List<Float>,
    val inferenceUs: Long
)
