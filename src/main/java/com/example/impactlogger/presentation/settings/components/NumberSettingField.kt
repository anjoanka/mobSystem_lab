package com.example.impactlogger.presentation.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.impactlogger.domain.model.ValidationError
import com.example.impactlogger.presentation.common.message
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme

@Composable
fun NumberSettingField(
    label: String,
    value: String,
    suffix: String,
    hint: String,
    error: ValidationError?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        suffix = { Text(suffix) },
        isError = error != null,
        supportingText = { Text(error?.message() ?: hint) },
        keyboardOptions = keyboardOptions,
        singleLine = true
    )
}

@Preview(showBackground = true)
@Composable
private fun NumberSettingFieldPreview() {
    ImpactLoggerTheme {
        NumberSettingField(
            label = "Поріг удару",
            value = "12",
            suffix = "g",
            hint = "від 1.2 до 8.0",
            error = ValidationError.OutOfRange(1.2f, 8f),
            onValueChange = {}
        )
    }
}
