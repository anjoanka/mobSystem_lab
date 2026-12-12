package com.example.impactlogger.presentation.analytics.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.presentation.common.formatTime
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun AlarmHistoryItem(record: SensorRecord) {
    Text(
        text = formatTime(record.timestamp) + "  —  удар %.2f g, нахил %.0f°".format(record.gForce, record.tiltDeg),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun AlarmHistoryItemPreview() {
    ImpactLoggerTheme {
        AlarmHistoryItem(record = PreviewData.records.first())
    }
}
