package com.tallyon.app.match.domain.usecase

import com.tallyon.app.match.domain.gateway.MatchRosterGateway
import com.tallyon.app.match.domain.model.MatchParticipant
import com.tallyon.app.match.domain.repository.GameRepository
import com.tallyon.app.match.domain.repository.MatchPlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveMatchPlayersUseCase(
    private val gameRepository: GameRepository,
    private val matchPlayerRepository: MatchPlayerRepository,
    private val rosterGateway: MatchRosterGateway,
) {
    operator fun invoke(): Flow<List<MatchParticipant>> {
        return combine(
            gameRepository.observeActiveGame(),
            matchPlayerRepository.observeActivePlayers(),
            rosterGateway.observeAvailableRoster(),
        ) { activeGame, activePlayers, roster ->
            if (activeGame != null) activePlayers else roster
        }
    }
}
