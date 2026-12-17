package com.tallyon.app.player.presentation.leaderboard.contract

import com.tallyon.app.core.presentation.base.UiState
import com.tallyon.app.player.domain.model.RankingEntry

data class LeaderboardState(
    val rankings: List<RankingEntry> = emptyList(),
    val isLoading: Boolean = false,
) : UiState {
    val top3: List<RankingEntry> get() = rankings.take(3)
    val rest: List<RankingEntry> get() = rankings.drop(3)
}
