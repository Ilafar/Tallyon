package com.tallyon.app.match.presentation.active.viewmodel

import androidx.lifecycle.viewModelScope
import com.tallyon.app.core.presentation.base.BaseViewModel
import com.tallyon.app.core.presentation.util.toUiText
import com.tallyon.app.match.domain.model.Game
import com.tallyon.app.match.domain.usecase.AddNewGameUseCase
import com.tallyon.app.match.domain.usecase.AdjustScoreUseCase
import com.tallyon.app.match.domain.usecase.CompleteActiveGameUseCase
import com.tallyon.app.match.domain.usecase.LockRoundUseCase
import com.tallyon.app.match.domain.usecase.ObserveActiveGameUseCase
import com.tallyon.app.match.domain.usecase.ObserveMatchPlayersUseCase
import com.tallyon.app.match.presentation.active.contract.MatchEffect
import com.tallyon.app.match.presentation.active.contract.MatchEvent
import com.tallyon.app.match.presentation.active.contract.MatchState
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MatchViewModel(
    private val observeMatchPlayersUseCase: ObserveMatchPlayersUseCase,
    private val observeActiveGameUseCase: ObserveActiveGameUseCase,
    private val lockRoundUseCase: LockRoundUseCase,
    private val completeActiveGameUseCase: CompleteActiveGameUseCase,
    private val addNewGameUseCase: AddNewGameUseCase,
    private val adjustScoreUseCase: AdjustScoreUseCase,
) : BaseViewModel<MatchEvent, MatchState, MatchEffect>() {

    init {
        observePlayers()
        observeActiveGame()
    }

    override fun createInitialState(): MatchState = MatchState()

    override fun handleEvent(event: MatchEvent) {
        when (event) {
            is MatchEvent.AdjustScoreClicked -> {
                adjustPlayerScore(
                    delta = event.delta,
                    playerId = event.playerId,
                )
                setState { copy(editingPlayerId = null) }
            }

            is MatchEvent.OpenEditScoreDialog -> {
                setState { copy(editingPlayerId = event.playerId) }
            }

            MatchEvent.DismissEdit -> {
                setState { copy(editingPlayerId = null) }
            }

            MatchEvent.OpenLockRoundDialog -> {
                setState { copy(isLockRoundConfirmationVisible = true) }
            }

            is MatchEvent.ConfirmLockRoundClicked -> {
                setState { copy(isLockRoundConfirmationVisible = false) }
                lockRound(resetScores = event.resetScores)
            }

            MatchEvent.DismissLockRound -> {
                setState { copy(isLockRoundConfirmationVisible = false) }
            }

            MatchEvent.OpenStartGameDialog -> {
                if (currentState.hasMinimumPlayers) {
                    setState {
                        copy(
                            completedMatch = null,
                            isStartGameDialogVisible = true,
                        )
                    }
                } else {
                    setState { copy(completedMatch = null) }
                    sendSnackbar("Minimum 2 players required")
                }
            }

            MatchEvent.DismissStartGame -> {
                setState { copy(isStartGameDialogVisible = false) }
            }

            MatchEvent.DismissGameResult -> {
                setState { copy(completedMatch = null) }
            }

            is MatchEvent.StartNewGameClicked -> addNewActiveGame(
                name = event.gameName,
                maxRounds = event.totalRounds,
            )

            MatchEvent.AddPlayerClicked -> {
                setEffect { MatchEffect.NavigateToAddPlayer }
            }

            MatchEvent.FinishGameClicked -> {
                completeActiveGame()
            }
        }
    }

    private fun adjustPlayerScore(
        delta: Int,
        playerId: Int,
    ) {
        launchWithResult(
            block = {
                adjustScoreUseCase(
                    AdjustScoreUseCase.Params(
                        playerId = playerId,
                        delta = delta,
                    )
                )
            },
            onSuccess = {},
            onError = { error -> sendSnackbar(error.toUiText()) },
        )
    }

    private fun lockRound(resetScores: Boolean) {
        launchWithResult(
            block = {
                lockRoundUseCase(LockRoundUseCase.Params(resetScores = resetScores))
            },
            onSuccess = { sendSnackbar("Round locked successfully") },
            onError = { error -> sendSnackbar(error.toUiText()) },
        )
    }

    private fun completeActiveGame() {
        launchWithResult(
            block = {
                completeActiveGameUseCase(currentState.players)
            },
            onSuccess = { completedMatch ->
                setState { copy(completedMatch = completedMatch) }
                sendSnackbar("Game completed!")
            },
            onError = { error -> sendSnackbar(error.toUiText()) },
        )
    }

    private fun addNewActiveGame(
        name: String,
        maxRounds: String,
    ) {
        launchWithResult(
            block = {
                addNewGameUseCase(
                    Game(
                        name = name,
                        maxRounds = maxRounds.toIntOrNull() ?: 0,
                    )
                )
            },
            onSuccess = {
                setState { copy(isStartGameDialogVisible = false) }
                sendSnackbar("Game created successfully")
            },
            onError = { error -> sendSnackbar(error.toUiText()) },
        )
    }

    private fun observePlayers() {
        observeMatchPlayersUseCase()
            .catch { sendSnackbar("Failed to observe players") }
            .onEach { roster ->
                setState { copy(players = roster) }
            }
            .launchIn(viewModelScope)
    }

    private fun observeActiveGame() {
        observeActiveGameUseCase()
            .catch { sendSnackbar("Failed to observe active game $it") }
            .onEach { game -> setState { copy(game = game) } }
            .launchIn(viewModelScope)
    }
}
