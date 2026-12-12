package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.Prediction
import com.example.impactlogger.presentation.common.color
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.common.emoji
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.preview.PreviewData
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun CargoStateCard(prediction: Prediction?, isAiAvailable: Boolean) {
    SectionCard(title = "AI: стан вантажу") {
        if (!isAiAvailable) {
            Text("Модель не завантажена", color = MaterialTheme.colorScheme.error)
            return@SectionCard
        }
        val state = prediction?.state ?: CargoState.UNKNOWN
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(state.emoji(), fontSize = 36.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                if (prediction == null) "Збираю дані…" else "${state.label()} · %.0f%%".format(prediction.confidence * 100),
                style = MaterialTheme.typography.titleLarge,
                color = state.color()
            )
        }
        CargoState.MODEL_CLASSES.forEachIndexed { index, cls ->
            ProbabilityBar(
                label = cls.label(),
                probability = prediction?.probabilities?.getOrNull(index) ?: 0f,
                color = cls.color()
            )
        }
        if (prediction != null) {
            Text("inference: ${prediction.inferenceUs} мкс", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CargoStateCardPreview() {
    ImpactLoggerTheme {
        CargoStateCard(prediction = PreviewData.prediction, isAiAvailable = true)
    }
}
