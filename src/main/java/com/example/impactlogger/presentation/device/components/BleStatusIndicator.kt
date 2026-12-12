package com.example.impactlogger.presentation.device.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.presentation.common.color
import com.example.impactlogger.presentation.common.components.StatusRow
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun BleStatusIndicator(bleState: BleConnectionState) {
    StatusRow(label = "Статус", value = bleState.label(), color = bleState.color())
}

@Preview(showBackground = true)
@Composable
private fun BleStatusIndicatorPreview() {
    ImpactLoggerTheme {
        BleStatusIndicator(bleState = BleConnectionState.Connecting)
    }
}
