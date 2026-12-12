package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.presentation.common.color
import com.example.impactlogger.presentation.common.components.StatusDot
import com.example.impactlogger.presentation.common.formatTime
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun RecordRow(record: SensorRecord) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color = record.state.color())
        Spacer(Modifier.width(8.dp))
        Text(formatTime(record.timestamp), style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.width(8.dp))
        Text(
            "${record.state.label()} · %.2f g · %.0f°".format(record.gForce, record.tiltDeg),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            (if (record.actionTriggered) "🚨" else "") + if (record.synced) "☁️" else "⏳",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RecordRowPreview() {
    ImpactLoggerTheme {
        RecordRow(record = PreviewData.records.first())
    }
}
