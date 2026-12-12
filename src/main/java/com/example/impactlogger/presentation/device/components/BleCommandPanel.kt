package com.example.impactlogger.presentation.device.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.BleCommands
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.device.DeviceAction
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun BleCommandPanel(deviceName: String?, onAction: (DeviceAction) -> Unit) {
    SectionCard(title = "Підключено до: ${deviceName ?: "—"}") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onAction(DeviceAction.SendCommand(BleCommands.PING)) }) { Text("PING") }
            OutlinedButton(onClick = { onAction(DeviceAction.ReadStatus) }) { Text("Статус") }
            OutlinedButton(onClick = { onAction(DeviceAction.SendCommand(BleCommands.RESET)) }) { Text("RESET") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAction(DeviceAction.SendCommand(BleCommands.impact(2.5f))) }) { Text("Надіслати удар") }
            OutlinedButton(onClick = { onAction(DeviceAction.Disconnect) }) { Text("Відключити") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleCommandPanelPreview() {
    ImpactLoggerTheme {
        BleCommandPanel(deviceName = "ImpactHub-01", onAction = {})
    }
}
