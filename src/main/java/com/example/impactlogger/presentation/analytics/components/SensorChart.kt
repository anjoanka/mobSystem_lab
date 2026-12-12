package com.example.impactlogger.presentation.analytics.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.impactlogger.domain.model.SensorRecord
import com.example.impactlogger.presentation.preview.PreviewData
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

private val G_COLOR = android.graphics.Color.rgb(21, 101, 192)
private val TILT_COLOR = android.graphics.Color.rgb(239, 108, 0)
private val ALARM_COLOR = android.graphics.Color.rgb(198, 40, 40)

@Composable
fun SensorChart(points: List<SensorRecord>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setNoDataText("Немає даних. Відкрийте вкладку «Головна»")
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
            val gEntries = points.map { Entry((it.timestamp - start) / 1000f, it.gForce) }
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
                override fun getFormattedValue(value: Float): String =
                    fmt.format(Date(start + (value * 1000).toLong()))
            }
            chart.data = LineData(gSet, tiltSet)
            chart.notifyDataSetChanged()
            chart.invalidate()
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SensorChartPreview() {
    SensorChart(
        points = PreviewData.chartRecords,
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    )
}
