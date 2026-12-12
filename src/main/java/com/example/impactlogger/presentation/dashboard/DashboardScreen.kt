package com.example.impactlogger.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.presentation.dashboard.components.AlarmBanner
import com.example.impactlogger.presentation.dashboard.components.CargoStateCard
import com.example.impactlogger.presentation.dashboard.components.ConnectionStatusCard
import com.example.impactlogger.presentation.dashboard.components.LiveMetricsCard
import com.example.impactlogger.presentation.dashboard.components.QuickActionsCard
import com.example.impactlogger.presentation.dashboard.components.RecentRecordsCard
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(vm: DashboardViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    DashboardContent(state = state, onAction = vm::onAction)
}

@Composable
fun DashboardContent(state: DashboardState, onAction: (DashboardAction) -> Unit) {
    val engine = state.engine
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Impact Logger", style = MaterialTheme.typography.headlineSmall)
        Text(
            if (engine.isRunning) "● Система активна" else "⏸ На паузі",
            style = MaterialTheme.typography.bodyMedium
        )

        if (engine.alarmActive) {
            AlarmBanner(
                gForce = engine.lastAlarmG,
                source = engine.alarmSource,
                onReset = { onAction(DashboardAction.ResetAlarm) }
            )
        }

        CargoStateCard(prediction = engine.prediction, isAiAvailable = engine.isAiAvailable)

        LiveMetricsCard(
            gForce = engine.gForce,
            tiltDeg = engine.tiltDeg,
            x = engine.x,
            y = engine.y,
            z = engine.z,
            isSensorAvailable = engine.isSensorAvailable
        )

        ConnectionStatusCard(
            cloudStatus = engine.cloudStatus,
            lastSyncTime = engine.lastSyncTime,
            pendingRecords = state.pendingRecords,
            cloudLedOn = engine.cloudLedOn,
            bleState = state.bleState,
            bleDeviceName = state.bleDeviceName,
            recordIntervalMs = engine.recordIntervalMs
        )

        QuickActionsCard(
            flashlightOn = engine.flashlightOn,
            relayOn = engine.relayOn,
            hasFlash = engine.hasFlash,
            customRuleActive = engine.customRuleActive,
            onAction = onAction
        )

        RecentRecordsCard(records = state.recentRecords)
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun DashboardContentPreview() {
    ImpactLoggerTheme {
        DashboardContent(
            state = DashboardState(
                engine = PreviewData.engineState,
                bleState = BleConnectionState.Connected,
                bleDeviceName = "ImpactHub-01",
                recentRecords = PreviewData.records,
                pendingRecords = 3
            ),
            onAction = {}
        )
    }
}
