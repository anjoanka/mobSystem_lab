package com.example.impactlogger.presentation.device.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun DeviceItem(device: BleDevice, onConnect: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleMedium)
                Text("${device.address}  RSSI: ${device.rssi} dBm", style = MaterialTheme.typography.labelSmall)
            }
            Button(onClick = onConnect) { Text("Підключити") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceItemPreview() {
    ImpactLoggerTheme {
        DeviceItem(device = BleDevice("ImpactHub-01", "AA:BB:CC:11:22:33", -58), onConnect = {})
    }
}
