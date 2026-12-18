package com.tallyon.app.match.presentation.history.contract

import com.tallyon.app.core.presentation.base.UiEvent

sealed interface HistoryEvent : UiEvent {
    data object LaunchMatchClicked : HistoryEvent
    data object AddPlayerClicked : HistoryEvent
}
