package com.tallyon.app.match.presentation.active.contract

import com.tallyon.app.core.presentation.base.UiEvent

sealed class MatchEvent : UiEvent {
    // Open
    data object OpenStartGameDialog : MatchEvent()
    data object OpenLockRoundDialog : MatchEvent()
    data class OpenEditScoreDialog(val playerId: Int) : MatchEvent()

    // Click
    data class AdjustScoreClicked(val playerId: Int, val delta: Int) : MatchEvent()
    data class StartNewGameClicked(val gameName: String, val totalRounds: String) : MatchEvent()
    data class ConfirmLockRoundClicked(val resetScores: Boolean) : MatchEvent()
    data object AddPlayerClicked : MatchEvent()
    data object FinishGameClicked : MatchEvent()

    // Dismiss
    data object DismissEdit : MatchEvent()
    data object DismissLockRound : MatchEvent()
    data object DismissStartGame : MatchEvent()
    data object DismissGameResult : MatchEvent()
}
