package com.tallyon.app.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tallyon.app.core.presentation.components.AppBottomNavBar
import com.tallyon.app.core.presentation.components.AppDestination
import com.tallyon.app.core.presentation.components.TopAppBar
import com.tallyon.app.core.presentation.snackbar.ObserveAsEvents
import com.tallyon.app.core.presentation.snackbar.SnackbarController
import com.tallyon.app.core.presentation.theme.TallyonTheme
import com.tallyon.app.match.presentation.active.ui.MatchRoot
import com.tallyon.app.match.presentation.active.viewmodel.MatchViewModel
import com.tallyon.app.match.presentation.history.ui.HistoryRoot
import com.tallyon.app.player.presentation.leaderboard.ui.LeaderboardRoot
import com.tallyon.app.player.presentation.roster.ui.AddPlayerRoot
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    TallyonTheme {
        var destination by remember { mutableStateOf(AppDestination.Match) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val matchViewModel: MatchViewModel = koinViewModel()
        val matchListState = rememberLazyListState()

        ObserveAsEvents(
            flow = SnackbarController.events,
            key1 = snackbarHostState,
        ) { event ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()

                val result = snackbarHostState.showSnackbar(
                    message = event.message.asStringAsync(),
                    actionLabel = event.action?.name,
                    duration = SnackbarDuration.Long,
                )

                if (result == SnackbarResult.ActionPerformed) {
                    event.action?.action?.invoke()
                }
            }
        }

        Scaffold(
            topBar = {
                if (destination != AppDestination.Match) {
                    TopAppBar(
                        title = when (destination) {
                            AppDestination.Ranks -> "LEADERBOARD"
                            AppDestination.Add -> "ADD PLAYER"
                            AppDestination.History -> "MATCH HISTORY"
                            AppDestination.Match -> ""
                        }
                    )
                }
            },
            bottomBar = {
                AppBottomNavBar(
                    selected = destination,
                    onSelect = { destination = it },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            val contentPadding = innerPadding + PaddingValues(16.dp)
            when (destination) {
                AppDestination.Match -> MatchRoot(
                    contentPadding = contentPadding,
                    listState = matchListState,
                    viewModel = matchViewModel,
                    onNavigateToAddPlayer = { destination = AppDestination.Add },
                )

                AppDestination.Ranks -> LeaderboardRoot(
                    contentPadding = contentPadding,
                    onNavigateToMatch = { destination = AppDestination.Match },
                    onNavigateToAddPlayer = { destination = AppDestination.Add },
                )

                AppDestination.Add -> AddPlayerRoot(
                    contentPadding = contentPadding,
                )

                AppDestination.History -> HistoryRoot(
                    contentPadding = contentPadding,
                    onNavigateToMatch = { destination = AppDestination.Match },
                    onNavigateToAddPlayer = { destination = AppDestination.Add },
                )
            }
        }
    }
}
