package com.tallyon.app.match.domain.repository

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.match.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun observeActiveGame(): Flow<Game?>
    suspend fun getActiveGame(): AppResult<Game?, DataError>
    suspend fun startNewActiveGame(game: Game): EmptyResult<DataError>
    suspend fun lockRound(): EmptyResult<DataError>
    suspend fun clearActiveGame(): EmptyResult<DataError>
}
