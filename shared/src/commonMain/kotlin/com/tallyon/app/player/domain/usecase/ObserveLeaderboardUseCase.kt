package com.tallyon.app.player.domain.usecase

import com.tallyon.app.player.domain.model.RankingEntry
import com.tallyon.app.player.domain.model.toRankedEntries
import com.tallyon.app.player.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveLeaderboardUseCase(
    private val playerRepository: PlayerRepository,
) {
    operator fun invoke(): Flow<List<RankingEntry>> {
        return playerRepository.observePlayers().map { players ->
            players.toRankedEntries()
        }
    }
}
