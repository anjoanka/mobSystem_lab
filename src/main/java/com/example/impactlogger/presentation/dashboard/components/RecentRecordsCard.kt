package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun RecentRecordsCard(records: List<SensorRecord>) {
    SectionCard(title = "Останні 5 записів БД") {
        if (records.isEmpty()) {
            Text("Записів ще немає", style = MaterialTheme.typography.bodyMedium)
        }
        records.forEach { RecordRow(record = it) }
        Text("☁️ відправлено в хмару · ⏳ в черзі · 🚨 спрацювання", style = MaterialTheme.typography.labelSmall)
    }
}

@Preview(showBackground = true)
@Composable
private fun RecentRecordsCardPreview() {
    ImpactLoggerTheme {
        RecentRecordsCard(records = PreviewData.records)
    }
}
