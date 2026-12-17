package com.tallyon.app.player.presentation.leaderboard.contract

import com.tallyon.app.core.presentation.base.UiEffect

sealed interface LeaderboardEffect : UiEffect {
    data object NavigateToMatch : LeaderboardEffect
    data object NavigateToAddPlayer : LeaderboardEffect
}
