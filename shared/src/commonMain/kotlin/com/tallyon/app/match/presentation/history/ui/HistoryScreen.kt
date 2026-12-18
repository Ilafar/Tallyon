package com.tallyon.app.match.presentation.history.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem
import com.tallyon.app.core.presentation.theme.TallyonTheme
import com.tallyon.app.match.domain.model.MatchParticipant
import com.tallyon.app.match.domain.model.MatchRecord
import com.tallyon.app.match.presentation.components.MatchResultCard
import com.tallyon.app.match.presentation.history.contract.HistoryEffect
import com.tallyon.app.match.presentation.history.contract.HistoryEvent
import com.tallyon.app.match.presentation.history.contract.HistoryState
import com.tallyon.app.match.presentation.history.viewmodel.HistoryViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock.System

@Composable
fun HistoryRoot(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    viewModel: HistoryViewModel = koinViewModel(),
    onNavigateToMatch: () -> Unit = {},
    onNavigateToAddPlayer: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HistoryEffect.NavigateToMatch -> onNavigateToMatch()
                HistoryEffect.NavigateToAddPlayer -> onNavigateToAddPlayer()
            }
        }
    }

    HistoryScreen(
        modifier = modifier,
        contentPadding = contentPadding,
        state = state,
        onEvent = viewModel::setEvent,
    )
}

@Composable
private fun HistoryScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    state: HistoryState = HistoryState(),
    onEvent: (HistoryEvent) -> Unit = {},
) {
    val recordedMatches = state.matchRecords

    if (recordedMatches.isEmpty()) {
        EmptyHistoryContent(
            onLaunchMatch = { onEvent(HistoryEvent.LaunchMatchClicked) },
            onAddPlayers = { onEvent(HistoryEvent.AddPlayerClicked) },
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(recordedMatches, key = { it.id }) { match -> MatchResultCard(match = match) }
        }
    }
}

private fun sampleMatches(): List<MatchRecord> = listOf(
    MatchRecord(
        id = "m1",
        title = "Cyber Clash Showdown - Final 4",
        durationMinutes = 42,
        createdAt = System.now().toEpochMilliseconds(),
        participants = listOf(
            MatchParticipant(name = "Alex", emblem = PlayerEmblem.Thunder, accent = AccentColor.Emerald, score = 350, rank = 1),
            MatchParticipant(name = "Sarah", emblem = PlayerEmblem.Gamepad, accent = AccentColor.Cyan, score = 310, rank = 2),
            MatchParticipant(name = "Marcus", emblem = PlayerEmblem.Phoenix, accent = AccentColor.Magenta, score = 280, rank = 3),
            MatchParticipant(name = "Elena", emblem = PlayerEmblem.Shield, accent = AccentColor.Violet, score = 215, rank = 4),
        ),
    ),
    MatchRecord(
        id = "m2",
        title = "Neon Kart Grand Prix",
        durationMinutes = 28,
        createdAt = System.now().toEpochMilliseconds(),
        participants = listOf(
            MatchParticipant(name = "Zoe", emblem = PlayerEmblem.Thunder, accent = AccentColor.Emerald, score = 190, rank = 1),
            MatchParticipant(name = "Kai", emblem = PlayerEmblem.Skull, accent = AccentColor.Cyan, score = 165, rank = 2),
            MatchParticipant(name = "Liam", emblem = PlayerEmblem.Strike, accent = AccentColor.Magenta, score = 140, rank = 3),
        ),
    ),
    MatchRecord(
        id = "m3",
        title = "Board Battle Royale",
        durationMinutes = 55,
        createdAt = System.now().toEpochMilliseconds(),
        participants = listOf(
            MatchParticipant(name = "Maya", emblem = PlayerEmblem.Shield, accent = AccentColor.Cyan, score = 410, rank = 1),
            MatchParticipant(name = "Alex", emblem = PlayerEmblem.Thunder, accent = AccentColor.Emerald, score = 375, rank = 2),
            MatchParticipant(name = "Elena", emblem = PlayerEmblem.Shield, accent = AccentColor.Violet, score = 320, rank = 3),
            MatchParticipant(name = "Marcus", emblem = PlayerEmblem.Phoenix, accent = AccentColor.Magenta, score = 260, rank = 4),
        ),
    ),
)

@Preview
@Composable
private fun HistoryScreenPreview() {
    TallyonTheme {
        HistoryScreen(
            state = HistoryState(matchRecords = sampleMatches()),
        )
    }
}
