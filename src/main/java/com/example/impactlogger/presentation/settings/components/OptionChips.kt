package com.example.impactlogger.presentation.settings.components

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.presentation.common.label
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun <T> OptionChips(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    enabled: Boolean = true
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(labelOf(option)) },
                enabled = enabled
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionChipsPreview() {
    ImpactLoggerTheme {
        OptionChips(
            options = RuleAction.entries,
            selected = RuleAction.VIBRATE,
            labelOf = { it.label() },
            onSelect = {}
        )
    }
}
