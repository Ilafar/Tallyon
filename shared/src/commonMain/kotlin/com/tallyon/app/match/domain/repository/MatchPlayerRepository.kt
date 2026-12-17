package com.tallyon.app.match.domain.repository

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.match.domain.model.MatchParticipant
import kotlinx.coroutines.flow.Flow

interface MatchPlayerRepository {
    fun observeActivePlayers(): Flow<List<MatchParticipant>>
    suspend fun getActivePlayers(): AppResult<List<MatchParticipant>, DataError>
    suspend fun seedActivePlayers(players: List<MatchParticipant>): EmptyResult<DataError>
    suspend fun adjustPlayerScore(playerId: Int, delta: Int): EmptyResult<DataError>
    suspend fun resetScores(): EmptyResult<DataError>
    suspend fun clearActivePlayers(): EmptyResult<DataError>
}
