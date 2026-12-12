package com.example.impactlogger.monitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.impactlogger.helpers.ActivityClassifier

@Composable
fun AiInsightsCard(state: MonitorState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("AI Insights", style = MaterialTheme.typography.titleMedium)

            if (!state.isAiAvailable) {
                Text("Модель не завантажена", color = MaterialTheme.colorScheme.error)
                return@Column
            }

            val color = when (state.aiLabel) {
                ActivityClassifier.LABEL_IMPACT -> MaterialTheme.colorScheme.error
                ActivityClassifier.LABEL_MOTION -> Color(0xFFF57C00)
                else -> Color(0xFF388E3C)
            }
            Text(
                "Стан вантажу: ${state.aiLabel} (%.0f%%)".format(state.aiConfidence * 100),
                style = MaterialTheme.typography.titleSmall,
                color = color
            )

            ActivityClassifier.LABELS.forEachIndexed { i, label ->
                val p = state.aiProbabilities.getOrElse(i) { 0f }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, modifier = Modifier.width(60.dp), style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(
                        progress = { p },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                    )
                    Text(
                        "%.0f%%".format(p * 100),
                        modifier = Modifier
                            .width(48.dp)
                            .padding(start = 6.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                "Запис у БД: кожні ${state.recordIntervalMs} мс · inference: ${state.aiInferenceUs} мкс",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}