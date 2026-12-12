package com.example.impactlogger.presentation.device

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.BleDevice
import com.example.impactlogger.presentation.device.components.BleCommandPanel
import com.example.impactlogger.presentation.device.components.BleStatusIndicator
import com.example.impactlogger.presentation.device.components.BleTerminal
import com.example.impactlogger.presentation.device.components.DeviceItem
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun DeviceScreen(vm: DeviceViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is DeviceEvent.ShowMessage -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    DeviceContent(state = state, onAction = vm::onAction)
}

@Composable
fun DeviceContent(state: DeviceState, onAction: (DeviceAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Розумний хаб (BLE)", style = MaterialTheme.typography.headlineSmall)
        BleStatusIndicator(bleState = state.bleState)

        if (!state.bleState.isConnected) {
            Button(
                onClick = { onAction(DeviceAction.StartScan) },
                enabled = state.bleState == BleConnectionState.Disconnected
            ) {
                Text("Пошук пристроїв")
            }
            if (state.bleState == BleConnectionState.Scanning || state.bleState == BleConnectionState.Connecting) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.devices.forEach { device ->
                DeviceItem(device = device, onConnect = { onAction(DeviceAction.Connect(device)) })
            }
        } else {
            BleCommandPanel(deviceName = state.connectedDevice?.name, onAction = onAction)
        }

        BleTerminal(
            lines = state.log,
            onClear = { onAction(DeviceAction.ClearLog) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceContentPreview() {
    ImpactLoggerTheme {
        DeviceContent(
            state = DeviceState(
                devices = listOf(
                    BleDevice("ImpactHub-01", "AA:BB:CC:11:22:33", -58),
                    BleDevice("Mi Smart Band 7", "D4:5E:9A:40:7C:01", -81)
                ),
                log = listOf("12:00:01  Пошук пристроїв...", "12:00:03  Знайдено пристроїв: 2")
            ),
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceContentConnectedPreview() {
    ImpactLoggerTheme {
        DeviceContent(
            state = DeviceState(
                bleState = BleConnectionState.Connected,
                connectedDevice = BleDevice("ImpactHub-01", "AA:BB:CC:11:22:33", -58),
                log = listOf("12:01:10  → PING", "12:01:10  ← PONG", "12:01:13  ← NOTIFY: battery=99%")
            ),
            onAction = {}
        )
    }
}
