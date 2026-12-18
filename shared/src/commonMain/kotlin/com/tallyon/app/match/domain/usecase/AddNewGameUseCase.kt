package com.tallyon.app.match.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.match.domain.gateway.MatchRosterGateway
import com.tallyon.app.match.domain.model.Game
import com.tallyon.app.match.domain.repository.GameRepository
import com.tallyon.app.match.domain.repository.MatchPlayerRepository
import kotlin.time.Clock

class AddNewGameUseCase(
    private val gameRepository: GameRepository,
    private val matchPlayerRepository: MatchPlayerRepository,
    private val rosterGateway: MatchRosterGateway,
) : BaseUseCase<Game, Unit, DataError>() {

    override suspend fun invoke(params: Game): AppResult<Unit, DataError> {
        val roster = when (val result = rosterGateway.getAvailableRoster()) {
            is AppResult.Success -> result.data
            is AppResult.Error -> return result
        }

        val seedResult = matchPlayerRepository.seedActivePlayers(roster)
        if (seedResult is AppResult.Error) return seedResult

        val gameWithStartTime = if (params.createdAt <= 0L) {
            params.copy(createdAt = Clock.System.now().toEpochMilliseconds())
        } else {
            params
        }
        return gameRepository.startNewActiveGame(gameWithStartTime)
    }
}
