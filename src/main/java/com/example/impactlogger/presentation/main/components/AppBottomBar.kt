package com.example.impactlogger.presentation.main.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.impactlogger.presentation.main.AppTab
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun AppBottomBar(selected: AppTab, onSelect: (AppTab) -> Unit) {
    NavigationBar {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Text(tab.icon, fontSize = 20.sp) },
                label = { Text(tab.title, maxLines = 1, fontSize = 11.sp) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBottomBarPreview() {
    ImpactLoggerTheme {
        AppBottomBar(selected = AppTab.DASHBOARD, onSelect = {})
    }
}
