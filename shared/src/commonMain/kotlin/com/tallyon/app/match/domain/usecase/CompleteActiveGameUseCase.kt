package com.tallyon.app.match.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.match.domain.gateway.MatchOutcome
import com.tallyon.app.match.domain.gateway.MatchRosterGateway
import com.tallyon.app.match.domain.model.MatchParticipant
import com.tallyon.app.match.domain.model.MatchRecord
import com.tallyon.app.match.domain.model.calculateDurationMinutes
import com.tallyon.app.match.domain.model.calculateRanks
import com.tallyon.app.match.domain.repository.GameRepository
import com.tallyon.app.match.domain.repository.HistoryRepository
import com.tallyon.app.match.domain.repository.MatchPlayerRepository
import kotlin.time.Clock

class CompleteActiveGameUseCase(
    private val gameRepository: GameRepository,
    private val matchPlayerRepository: MatchPlayerRepository,
    private val historyRepository: HistoryRepository,
    private val rosterGateway: MatchRosterGateway,
) : BaseUseCase<List<MatchParticipant>, MatchRecord, DataError>() {

    override suspend fun invoke(params: List<MatchParticipant>): AppResult<MatchRecord, DataError> {
        val activeGame = when (val result = gameRepository.getActiveGame()) {
            is AppResult.Success -> result.data ?: return AppResult.Error(DataError.Local.NOT_FOUND)
            is AppResult.Error -> return result
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val rankedParticipants = params.calculateRanks()
        val durationMinutes = activeGame.calculateDurationMinutes(now)

        val matchRecord = MatchRecord(
            id = "0",
            title = activeGame.name,
            durationMinutes = durationMinutes,
            createdAt = now,
            participants = rankedParticipants,
        )

        val historyResult = historyRepository.insertMatchHistory(matchRecord)
        if (historyResult is AppResult.Error) return historyResult

        val outcomes = rankedParticipants.map { participant ->
            MatchOutcome(
                playerId = participant.id,
                scoreEarned = participant.score,
                isWinner = participant.rank == 1,
            )
        }
        val outcomeResult = rosterGateway.recordMatchOutcome(outcomes)
        if (outcomeResult is AppResult.Error) return outcomeResult

        val clearGameResult = gameRepository.clearActiveGame()
        if (clearGameResult is AppResult.Error) return clearGameResult

        val clearPlayersResult = matchPlayerRepository.clearActivePlayers()
        if (clearPlayersResult is AppResult.Error) return clearPlayersResult

        return AppResult.Success(matchRecord)
    }
}
