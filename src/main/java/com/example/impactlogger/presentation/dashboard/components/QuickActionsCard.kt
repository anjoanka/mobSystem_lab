package com.example.impactlogger.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.common.components.SwitchLine
import com.example.impactlogger.presentation.dashboard.DashboardAction
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun QuickActionsCard(
    flashlightOn: Boolean,
    relayOn: Boolean,
    hasFlash: Boolean,
    customRuleActive: Boolean,
    onAction: (DashboardAction) -> Unit
) {
    SectionCard(title = "Швидке керування") {
        SwitchLine(
            label = "Ліхтарик" + if (hasFlash) "" else " (віртуальний)",
            checked = flashlightOn,
            onChange = { onAction(DashboardAction.SetFlashlight(it)) }
        )
        SwitchLine(
            label = "Реле",
            checked = relayOn,
            onChange = { onAction(DashboardAction.SetRelay(it)) }
        )
        if (customRuleActive) {
            Text("⚡ Власне правило зараз активне", style = MaterialTheme.typography.bodyMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAction(DashboardAction.TestAlarm) }) { Text("Тест тривоги") }
            OutlinedButton(onClick = { onAction(DashboardAction.ResetAlarm) }) { Text("Скинути") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickActionsCardPreview() {
    ImpactLoggerTheme {
        QuickActionsCard(flashlightOn = true, relayOn = false, hasFlash = true, customRuleActive = true, onAction = {})
    }
}
