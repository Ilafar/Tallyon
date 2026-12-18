package com.tallyon.app.match.presentation.active.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tallyon.app.core.presentation.components.AlertDialogCompact
import com.tallyon.app.core.presentation.components.GlassCard
import com.tallyon.app.core.presentation.components.GradientPrimaryButton
import com.tallyon.app.core.presentation.theme.TallyonTheme
import com.tallyon.app.match.presentation.active.contract.MatchEffect
import com.tallyon.app.match.presentation.active.contract.MatchEvent
import com.tallyon.app.match.presentation.active.contract.MatchState
import com.tallyon.app.match.presentation.active.viewmodel.MatchViewModel
import com.tallyon.app.match.presentation.components.MatchResultCard
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MatchRoot(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    viewModel: MatchViewModel = koinViewModel(),
    onNavigateToAddPlayer: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MatchEffect.NavigateToAddPlayer -> onNavigateToAddPlayer()
            }
        }
    }

    MatchScreen(
        modifier = modifier,
        contentPadding = contentPadding,
        listState = listState,
        state = state,
        onEvent = viewModel::setEvent,
    )
}

@Composable
private fun MatchScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    listState: LazyListState = rememberLazyListState(),
    state: MatchState,
    onEvent: (MatchEvent) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            ArenaRadarCard(
                gameTitle = state.game?.name.orEmpty(),
                roundLabel = state.roundLabel,
                players = state.players,
                isGameStarted = state.isGameStarted,
                onCenterTap = {
                    if (state.isGameStarted) {
                        onEvent(MatchEvent.FinishGameClicked)
                    } else {
                        onEvent(MatchEvent.OpenStartGameDialog)
                    }
                },
            )
        }

        if (state.isGameStarted) {
            items(state.players, key = { it.id }) { player ->
                PlayerScoreEntryCard(
                    player = player,
                    onAdjust = { delta ->
                        onEvent(
                            MatchEvent.AdjustScoreClicked(
                                playerId = player.id,
                                delta = delta,
                            )
                        )
                    },
                    onCustomEdit = { onEvent(MatchEvent.OpenEditScoreDialog(player.id)) },
                )
            }
        }
        if (state.isGameStarted && state.hasMinimumPlayers) {
            item {
                if (!state.isFinalRound) {
                    GradientPrimaryButton(
                        modifier = Modifier.fillMaxSize(),
                        text = "Lock Round ${state.game?.currentRound}",
                        onClick = { onEvent(MatchEvent.OpenLockRoundDialog) },
                        icon = Icons.Filled.DoneAll,
                    )
                }
            }
        }
        item {
            if (!state.hasMinimumPlayers) {
                NoPlayerInfoBanner(onAddPlayerClick = { onEvent(MatchEvent.AddPlayerClicked) })
            }
        }
    }

    if (state.isStartGameDialogVisible) {
        StartGame(
            onStartGame = { gameName, totalRounds ->
                onEvent(MatchEvent.StartNewGameClicked(gameName, totalRounds))
            },
            onDismiss = { onEvent(MatchEvent.DismissStartGame) },
        )
    }

    val completedMatch = state.completedMatch
    if (completedMatch != null) {
        Dialog(
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
            onDismissRequest = { onEvent(MatchEvent.DismissGameResult) },
        ) {
            GlassCard {
                MatchResultCard(match = completedMatch)
                GradientPrimaryButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    text = "New game",
                    onClick = { onEvent(MatchEvent.OpenStartGameDialog) },
                )
            }
        }
    }

    if (state.isLockRoundConfirmationVisible) {
        AlertDialogCompact(
            title = "Lock Round",
            text = "Reset player points for next round?",
            dismissText = "Continue without reset",
            confirmText = "Reset",
            onDismiss = { onEvent(MatchEvent.DismissLockRound) },
            onConfirm = { onEvent(MatchEvent.ConfirmLockRoundClicked(resetScores = true)) },
            onDecline = { onEvent(MatchEvent.ConfirmLockRoundClicked(resetScores = false)) },
        )
    }

    val editingPlayer = state.editingPlayer
    if (editingPlayer != null) {
        CustomScoreDialog(
            currentScore = editingPlayer.score,
            onDismiss = { onEvent(MatchEvent.DismissEdit) },
            onConfirm = { newScore ->
                onEvent(
                    MatchEvent.AdjustScoreClicked(
                        playerId = editingPlayer.id,
                        delta = newScore,
                    )
                )
            },
        )
    }
}

@Preview
@Composable
private fun MatchScreenPreview() {
    TallyonTheme {
        MatchScreen(state = MatchState())
    }
}
