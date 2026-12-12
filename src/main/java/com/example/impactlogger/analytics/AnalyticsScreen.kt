package com.example.impactlogger.analytics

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.impactlogger.repository.SensorRecord
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val G_COLOR = android.graphics.Color.rgb(25, 118, 210)
private val TILT_COLOR = android.graphics.Color.rgb(245, 124, 0)
private val ALARM_COLOR = android.graphics.Color.rgb(211, 47, 47)

@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AnalyticsEvent.ShowMessage ->
                    Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    AnalyticsContent(state = state, onAction = vm::onAction)
}

@Composable
fun AnalyticsContent(state: AnalyticsState, onAction: (AnalyticsAction) -> Unit) {
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Аналітика", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Останні ${state.points.size} записів з локальної БД",
            style = MaterialTheme.typography.bodySmall
        )

        SensorChart(
            points = state.points,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Записів у БД: ${state.totalCount}", modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { onAction(AnalyticsAction.Clear) }) {
                Text("Очистити")
            }
        }

        Text("Історія спрацювань", style = MaterialTheme.typography.titleMedium)
        if (state.alarms.isEmpty()) {
            Text("Спрацювань ще не було", style = MaterialTheme.typography.bodySmall)
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(state.alarms, key = { it.id }) { record ->
                Text(
                    text = timeFmt.format(Date(record.timestamp)) +
                            "  —  удар %.2f g, нахил %.0f°".format(record.sensorValue, record.tiltDeg),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun SensorChart(points: List<SensorRecord>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setNoDataText("Немає даних. Відкрийте вкладку «Монітор»")
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setLabelCount(4, false)
                axisLeft.axisMinimum = 0f
                axisRight.axisMinimum = 0f
                axisRight.axisMaximum = 180f
            }
        },
        update = { chart ->
            if (points.isEmpty()) {
                chart.clear()
                return@AndroidView
            }

            val start = points.first().timestamp
            val gEntries = points.map { Entry((it.timestamp - start) / 1000f, it.sensorValue) }
            val tiltEntries = points.map { Entry((it.timestamp - start) / 1000f, it.tiltDeg) }

            val gSet = LineDataSet(gEntries, "Перевантаження, g").apply {
                axisDependency = YAxis.AxisDependency.LEFT
                color = G_COLOR
                lineWidth = 2f
                circleRadius = 4f
                setDrawCircleHole(false)
                setDrawValues(false)
                setCircleColors(points.map {
                    if (it.actionTriggered) ALARM_COLOR else android.graphics.Color.TRANSPARENT
                })
            }

            val tiltSet = LineDataSet(tiltEntries, "Нахил, °").apply {
                axisDependency = YAxis.AxisDependency.RIGHT
                color = TILT_COLOR
                lineWidth = 2f
                setDrawCircles(false)
                setDrawValues(false)
            }

            chart.xAxis.valueFormatter = object : ValueFormatter() {
                private val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                override fun getFormattedValue(value: Float): String {
                    return fmt.format(Date(start + (value * 1000).toLong()))
                }
            }

            chart.data = LineData(gSet, tiltSet)
            chart.notifyDataSetChanged()
            chart.invalidate()
        }
    )
}