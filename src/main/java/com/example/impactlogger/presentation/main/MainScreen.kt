package com.example.impactlogger.presentation.main

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.impactlogger.presentation.analytics.AnalyticsScreen
import com.example.impactlogger.presentation.dashboard.DashboardScreen
import com.example.impactlogger.presentation.device.DeviceScreen
import com.example.impactlogger.presentation.main.components.AppBottomBar
import com.example.impactlogger.presentation.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(vm: MainViewModel = koinViewModel()) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is MainEvent.ShowMessage -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        bottomBar = { AppBottomBar(selected = selectedTab, onSelect = { selectedTab = it }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            when (selectedTab) {
                AppTab.DASHBOARD -> DashboardScreen()
                AppTab.DEVICE -> DeviceScreen()
                AppTab.ANALYTICS -> AnalyticsScreen()
                AppTab.SETTINGS -> SettingsScreen()
            }
        }
    }
}
