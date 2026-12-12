package com.example.impactlogger.domain.model

enum class CargoState {
    CALM,
    MOTION,
    IMPACT,
    UNKNOWN;

    companion object {
        val MODEL_CLASSES = listOf(CALM, MOTION, IMPACT)

        fun fromName(name: String?): CargoState =
            entries.firstOrNull { it.name == name } ?: UNKNOWN
    }
}
