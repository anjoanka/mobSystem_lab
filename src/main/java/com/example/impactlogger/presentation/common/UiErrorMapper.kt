package com.example.impactlogger.presentation.common

import com.example.impactlogger.domain.error.BusinessException

object UiErrorMapper {
    const val GENERIC_MESSAGE = "Something went wrong"

    fun toMessage(error: Throwable): String = when (error) {
        is BusinessException -> error.message ?: GENERIC_MESSAGE
        else -> GENERIC_MESSAGE
    }
}
