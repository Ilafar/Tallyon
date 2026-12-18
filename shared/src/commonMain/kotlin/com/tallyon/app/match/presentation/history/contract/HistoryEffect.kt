package com.tallyon.app.match.presentation.history.contract

import com.tallyon.app.core.presentation.base.UiEffect

sealed interface HistoryEffect : UiEffect {
    data object NavigateToMatch : HistoryEffect
    data object NavigateToAddPlayer : HistoryEffect
}
