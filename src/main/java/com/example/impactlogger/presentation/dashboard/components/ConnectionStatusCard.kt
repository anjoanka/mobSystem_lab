package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.presentation.common.color
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.common.components.StatusRow
import com.example.impactlogger.presentation.common.formatTime
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.common.onOffColor
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import com.example.impactlogger.presentation.theme.StatusAmber
import com.example.impactlogger.presentation.theme.StatusGreen

@Composable
fun ConnectionStatusCard(
    cloudStatus: CloudStatus,
    lastSyncTime: Long?,
    pendingRecords: Int,
    cloudLedOn: Boolean,
    bleState: BleConnectionState,
    bleDeviceName: String?,
    recordIntervalMs: Long
) {
    SectionCard(title = "Зв'язок і дані") {
        StatusRow(label = "Хмара (Firebase)", value = cloudStatus.label(), color = cloudStatus.color())
        Text(
            "Остання синхронізація: ${lastSyncTime?.let { formatTime(it) } ?: "—"}",
            style = MaterialTheme.typography.labelSmall
        )
        StatusRow(
            label = "Черга в БД",
            value = "$pendingRecords записів",
            color = if (pendingRecords > 0) StatusAmber else StatusGreen
        )
        StatusRow(
            label = "Bluetooth",
            value = bleState.label() + (bleDeviceName?.let { " ($it)" } ?: ""),
            color = bleState.color()
        )
        StatusRow(label = "Лампа з хмари", value = if (cloudLedOn) "ON" else "OFF", color = onOffColor(cloudLedOn))
        Text("Запис у БД: кожні $recordIntervalMs мс", style = MaterialTheme.typography.labelSmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectionStatusCardPreview() {
    ImpactLoggerTheme {
        ConnectionStatusCard(
            cloudStatus = CloudStatus.Pending,
            lastSyncTime = null,
            pendingRecords = 42,
            cloudLedOn = false,
            bleState = BleConnectionState.Connected,
            bleDeviceName = "ImpactHub-01",
            recordIntervalMs = 500
        )
    }
}
