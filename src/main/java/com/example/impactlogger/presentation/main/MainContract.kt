package com.example.impactlogger.presentation.main

sealed interface MainEvent {
    data class ShowMessage(val text: String) : MainEvent
}
