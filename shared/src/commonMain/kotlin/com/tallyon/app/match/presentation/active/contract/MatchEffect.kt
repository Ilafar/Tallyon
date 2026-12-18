package com.tallyon.app.match.presentation.active.contract

import com.tallyon.app.core.presentation.base.UiEffect

sealed class MatchEffect : UiEffect {
    data object NavigateToAddPlayer : MatchEffect()
}
