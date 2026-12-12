package com.example.impactlogger.presentation.common

import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.BleConnectionState
import com.example.impactlogger.domain.model.CargoState
import com.example.impactlogger.domain.model.CloudStatus
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.domain.model.RuleMetric
import com.example.impactlogger.domain.model.SettingsField
import com.example.impactlogger.domain.model.ValidationError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun CargoState.label(): String = when (this) {
    CargoState.CALM -> "Спокій"
    CargoState.MOTION -> "Рух"
    CargoState.IMPACT -> "Удар"
    CargoState.UNKNOWN -> "—"
}

fun CargoState.emoji(): String = when (this) {
    CargoState.CALM -> "📦"
    CargoState.MOTION -> "🚚"
    CargoState.IMPACT -> "💥"
    CargoState.UNKNOWN -> "⏳"
}

fun CloudStatus.label(): String = when (this) {
    CloudStatus.Idle -> "очікування"
    CloudStatus.Synced -> "синхронізовано"
    CloudStatus.Pending -> "немає мережі"
    CloudStatus.Error -> "помилка"
}

fun BleConnectionState.label(): String = when (this) {
    BleConnectionState.Disconnected -> "не підключено"
    BleConnectionState.Scanning -> "пошук…"
    BleConnectionState.Connecting -> "підключення…"
    BleConnectionState.Connected -> "підключено"
    BleConnectionState.Transferring -> "передача…"
}

fun AlarmSource.label(): String = when (this) {
    AlarmSource.THRESHOLD -> "поріг"
    AlarmSource.AI -> "AI"
    AlarmSource.TEST -> "тест"
}

fun RuleMetric.label(): String = when (this) {
    RuleMetric.G_FORCE -> "Перевантаження"
    RuleMetric.TILT -> "Нахил"
}

fun RuleMetric.unit(): String = when (this) {
    RuleMetric.G_FORCE -> "g"
    RuleMetric.TILT -> "°"
}

fun RuleAction.label(): String = when (this) {
    RuleAction.VIBRATE -> "Вібрація"
    RuleAction.FLASHLIGHT -> "Ліхтарик"
    RuleAction.RELAY -> "Реле"
    RuleAction.BLE_COMMAND -> "Команда BLE"
}

fun SettingsField.label(): String = when (this) {
    SettingsField.IMPACT_THRESHOLD -> "Поріг удару"
    SettingsField.TILT_LIMIT -> "Межа нахилу"
    SettingsField.AI_CONFIDENCE -> "Впевненість AI"
    SettingsField.RULE_THRESHOLD -> "Значення правила"
}

fun ValidationError.message(): String = when (this) {
    ValidationError.Empty -> "Поле не може бути порожнім"
    ValidationError.NotANumber -> "Введіть число"
    ValidationError.NotInteger -> "Введіть ціле число"
    is ValidationError.OutOfRange -> "Допустимо від ${formatNumber(min)} до ${formatNumber(max)}"
}

fun formatNumber(value: Float): String =
    if (value == value.toInt().toFloat()) value.toInt().toString() else value.toString()

fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
