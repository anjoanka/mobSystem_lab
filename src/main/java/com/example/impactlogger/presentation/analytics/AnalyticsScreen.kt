package com.example.impactlogger.presentation.analytics

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.impactlogger.presentation.analytics.components.AlarmHistoryItem
import com.example.impactlogger.presentation.analytics.components.SensorChart
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AnalyticsEvent.ShowMessage -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    AnalyticsContent(state = state, onAction = vm::onAction)
}

@Composable
fun AnalyticsContent(state: AnalyticsState, onAction: (AnalyticsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Аналітика", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Останні ${state.points.size} записів з локальної БД",
            style = MaterialTheme.typography.bodyMedium
        )

        SensorChart(
            points = state.points,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Записів у БД: ${state.totalCount}", modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { onAction(AnalyticsAction.Clear) }) { Text("Очистити") }
        }

        Text("Історія спрацювань", style = MaterialTheme.typography.titleMedium)
        if (state.alarms.isEmpty()) {
            Text("Спрацювань ще не було", style = MaterialTheme.typography.bodyMedium)
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.alarms, key = { it.id }) { AlarmHistoryItem(record = it) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsContentPreview() {
    ImpactLoggerTheme {
        AnalyticsContent(
            state = AnalyticsState(
                points = PreviewData.chartRecords,
                alarms = PreviewData.records.filter { it.actionTriggered },
                totalCount = 1141
            ),
            onAction = {}
        )
    }
}
