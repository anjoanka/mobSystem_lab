package com.example.impactlogger.domain.model

import java.util.Locale

object BleCommands {
    const val PING = "PING"
    const val GET_STATUS = "GET_STATUS"
    const val RESET = "RESET"
    const val RULE = "RULE:TRIGGERED"

    fun impact(gForce: Float): String = String.format(Locale.US, "IMPACT:%.2f", gForce)
}
