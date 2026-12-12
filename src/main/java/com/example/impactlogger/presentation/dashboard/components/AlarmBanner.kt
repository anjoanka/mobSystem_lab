package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import com.example.impactlogger.presentation.theme.StatusRed

@Composable
fun AlarmBanner(gForce: Float, source: AlarmSource?, onReset: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StatusRed, contentColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🚨 КРИТИЧНИЙ СТАН", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Удар %.2f g · джерело: %s".format(gForce, source?.label() ?: "—"),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedButton(onClick = onReset) {
                Text("Скинути", color = Color.White)
            }
        }
    }
}

@Preview
@Composable
private fun AlarmBannerPreview() {
    ImpactLoggerTheme {
        AlarmBanner(gForce = 1.62f, source = AlarmSource.AI, onReset = {})
    }
}
