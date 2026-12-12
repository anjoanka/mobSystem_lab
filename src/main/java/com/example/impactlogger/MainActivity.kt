package com.example.impactlogger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.impactlogger.analytics.AnalyticsScreen
import com.example.impactlogger.analytics.AnalyticsViewModel
import com.example.impactlogger.device.DeviceScreen
import com.example.impactlogger.device.DeviceViewModel
import com.example.impactlogger.monitor.ControlScreen
import com.example.impactlogger.monitor.MonitorAction
import com.example.impactlogger.monitor.MonitorScreen
import com.example.impactlogger.monitor.MonitorViewModel
import com.example.impactlogger.ui.theme.ImpactLoggerTheme

class MainActivity : ComponentActivity() {

    private val monitorVm: MonitorViewModel by viewModels()
    private val deviceVm: DeviceViewModel by viewModels()
    private val analyticsVm: AnalyticsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImpactLoggerTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }
                val titles = listOf("Монітор", "Пристрій", "Керування", "Аналітика")

                Scaffold(
                    topBar = {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            modifier = Modifier.statusBarsPadding()
                        ) {
                            titles.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title, maxLines = 1) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .consumeWindowInsets(padding)
                    ) {
                        when (selectedTab) {
                            0 -> MonitorScreen(monitorVm)
                            1 -> DeviceScreen(deviceVm)
                             2 -> ControlScreen(monitorVm)
                            3 -> AnalyticsScreen(analyticsVm)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        monitorVm.onAction(MonitorAction.Start)
    }

    override fun onPause() {
        monitorVm.onAction(MonitorAction.Stop)
        super.onPause()
    }
}