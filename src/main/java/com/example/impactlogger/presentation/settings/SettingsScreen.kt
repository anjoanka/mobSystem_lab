package com.example.impactlogger.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.impactlogger.domain.model.AppSettings
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.ValidationError
import com.example.impactlogger.presentation.common.components.SectionCard
import com.example.impactlogger.presentation.settings.components.CustomRuleCard
import com.example.impactlogger.presentation.settings.components.NumberSettingField
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(vm: SettingsViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is SettingsEvent.ShowMessage -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    SettingsContent(state = state, onAction = vm::onAction)
}

@Composable
fun SettingsContent(state: SettingsState, onAction: (SettingsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Налаштування", style = MaterialTheme.typography.headlineSmall)

        SectionCard(title = "Пороги тривоги") {
            NumberSettingField(
                label = "Поріг удару",
                value = state.input.impactThreshold,
                suffix = "g",
                hint = "від ${AppSettings.MIN_IMPACT_THRESHOLD_G} до ${AppSettings.MAX_IMPACT_THRESHOLD_G}",
                error = state.errors[SettingsField.IMPACT_THRESHOLD],
                onValueChange = { onAction(SettingsAction.ImpactThresholdChanged(it)) }
            )
            NumberSettingField(
                label = "Межа нахилу для реле",
                value = state.input.tiltLimit,
                suffix = "°",
                hint = "від ${AppSettings.MIN_TILT_LIMIT_DEG.toInt()} до ${AppSettings.MAX_TILT_LIMIT_DEG.toInt()}",
                error = state.errors[SettingsField.TILT_LIMIT],
                onValueChange = { onAction(SettingsAction.TiltLimitChanged(it)) }
            )
            NumberSettingField(
                label = "Мінімальна впевненість AI",
                value = state.input.aiConfidence,
                suffix = "%",
                hint = "ціле від ${AppSettings.MIN_AI_CONFIDENCE} до ${AppSettings.MAX_AI_CONFIDENCE}",
                error = state.errors[SettingsField.AI_CONFIDENCE],
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                onValueChange = { onAction(SettingsAction.AiConfidenceChanged(it)) }
            )
        }

        CustomRuleCard(
            input = state.input,
            error = state.errors[SettingsField.RULE_THRESHOLD],
            onAction = onAction
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAction(SettingsAction.Save) }, enabled = state.canSave) {
                Text("Зберегти")
            }
            OutlinedButton(onClick = { onAction(SettingsAction.ResetDefaults) }) {
                Text("Стандартні")
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun SettingsContentPreview() {
    ImpactLoggerTheme {
        SettingsContent(state = SettingsState(hasChanges = true), onAction = {})
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun SettingsContentErrorsPreview() {
    ImpactLoggerTheme {
        SettingsContent(
            state = SettingsState(
                hasChanges = true,
                errors = mapOf(
                    SettingsField.IMPACT_THRESHOLD to ValidationError.OutOfRange(1.2f, 8f),
                    SettingsField.AI_CONFIDENCE to ValidationError.Empty
                )
            ),
            onAction = {}
        )
    }
}
