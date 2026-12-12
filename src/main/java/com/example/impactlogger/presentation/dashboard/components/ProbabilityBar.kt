package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import com.example.impactlogger.presentation.theme.StatusOrange

@Composable
fun ProbabilityBar(label: String, probability: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(64.dp), style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { probability.coerceIn(0f, 1f) },
            color = color,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
        )
        Text(
            "%.0f%%".format(probability * 100),
            modifier = Modifier
                .width(52.dp)
                .padding(start = 8.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProbabilityBarPreview() {
    ImpactLoggerTheme {
        ProbabilityBar(label = "Рух", probability = 0.86f, color = StatusOrange)
    }
}
