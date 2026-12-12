package com.example.impactlogger.presentation.common

import androidx.compose.ui.graphics.Color
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.presentation.theme.StatusAmber
import com.example.impactlogger.presentation.theme.StatusGreen
import com.example.impactlogger.presentation.theme.StatusGrey
import com.example.impactlogger.presentation.theme.StatusOrange
import com.example.impactlogger.presentation.theme.StatusRed

fun CargoState.color(): Color = when (this) {
    CargoState.CALM -> StatusGreen
    CargoState.MOTION -> StatusOrange
    CargoState.IMPACT -> StatusRed
    CargoState.UNKNOWN -> StatusGrey
}

fun CloudStatus.color(): Color = when (this) {
    CloudStatus.Idle -> StatusGrey
    CloudStatus.Synced -> StatusGreen
    CloudStatus.Pending -> StatusAmber
    CloudStatus.Error -> StatusRed
}

fun BleConnectionState.color(): Color = when (this) {
    BleConnectionState.Connected, BleConnectionState.Transferring -> StatusGreen
    BleConnectionState.Scanning, BleConnectionState.Connecting -> StatusAmber
    BleConnectionState.Disconnected -> StatusRed
}

fun onOffColor(on: Boolean): Color = if (on) StatusGreen else StatusGrey
