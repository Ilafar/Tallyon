package com.tallyon.app.player.presentation.leaderboard.contract

import com.tallyon.app.core.presentation.base.UiEvent

sealed interface LeaderboardEvent : UiEvent {
    data object StartMatchClicked : LeaderboardEvent
    data object AddPlayerClicked : LeaderboardEvent
}
