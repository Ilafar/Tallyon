package com.tallyon.app.match.domain.gateway

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.match.domain.model.MatchParticipant
import kotlinx.coroutines.flow.Flow

data class MatchOutcome(
    val playerId: Int,
    val scoreEarned: Int,
    val isWinner: Boolean,
)

interface MatchRosterGateway {
    fun observeAvailableRoster(): Flow<List<MatchParticipant>>
    suspend fun getAvailableRoster(): AppResult<List<MatchParticipant>, DataError>
    suspend fun recordMatchOutcome(outcomes: List<MatchOutcome>): EmptyResult<DataError>
}
