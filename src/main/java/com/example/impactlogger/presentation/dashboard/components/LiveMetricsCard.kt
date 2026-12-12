package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import com.example.impactlogger.presentation.theme.StatusBlue
import com.example.impactlogger.presentation.theme.StatusOrange
import com.example.impactlogger.presentation.theme.StatusRed

@Composable
fun LiveMetricsCard(
    gForce: Float,
    tiltDeg: Float,
    x: Float,
    y: Float,
    z: Float,
    isSensorAvailable: Boolean
) {
    SectionCard(title = "Сенсор (після фільтра шуму)") {
        if (!isSensorAvailable) {
            Text("Акселерометр недоступний", color = MaterialTheme.colorScheme.error)
            return@SectionCard
        }
        val gColor = when {
            gForce >= 1.5f -> StatusRed
            gForce >= 1.15f -> StatusOrange
            else -> StatusBlue
        }
        Text("Перевантаження: %.2f g".format(gForce), style = MaterialTheme.typography.titleLarge, color = gColor)
        LinearProgressIndicator(
            progress = { (gForce / MAX_G).coerceIn(0f, 1f) },
            color = gColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )
        Text("Нахил: %.0f°".format(tiltDeg), style = MaterialTheme.typography.bodyLarge)
        Row {
            Text(
                "x %.2f   y %.2f   z %.2f м/с²".format(x, y, z),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

private const val MAX_G = 4f

@Preview(showBackground = true)
@Composable
private fun LiveMetricsCardPreview() {
    ImpactLoggerTheme {
        LiveMetricsCard(gForce = 1.32f, tiltDeg = 18f, x = 0.4f, y = 3.1f, z = 9.2f, isSensorAvailable = true)
    }
}
