package com.tallyon.app.player.presentation.leaderboard.viewmodel

import androidx.lifecycle.viewModelScope
import com.tallyon.app.core.presentation.base.BaseViewModel
import com.tallyon.app.player.domain.usecase.ObserveLeaderboardUseCase
import com.tallyon.app.player.presentation.leaderboard.contract.LeaderboardEffect
import com.tallyon.app.player.presentation.leaderboard.contract.LeaderboardEvent
import com.tallyon.app.player.presentation.leaderboard.contract.LeaderboardState
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class LeaderboardViewModel(
    private val observeLeaderboardUseCase: ObserveLeaderboardUseCase,
) : BaseViewModel<LeaderboardEvent, LeaderboardState, LeaderboardEffect>() {

    init {
        observeLeaderboard()
    }

    override fun createInitialState(): LeaderboardState = LeaderboardState()

    override fun handleEvent(event: LeaderboardEvent) {
        when (event) {
            LeaderboardEvent.StartMatchClicked -> {
                setEffect { LeaderboardEffect.NavigateToMatch }
            }

            LeaderboardEvent.AddPlayerClicked -> {
                setEffect { LeaderboardEffect.NavigateToAddPlayer }
            }
        }
    }

    private fun observeLeaderboard() {
        observeLeaderboardUseCase()
            .catch { sendSnackbar("Failed to fetch leaderboard") }
            .onEach { rankings ->
                setState { copy(rankings = rankings) }
            }
            .launchIn(viewModelScope)
    }
}
