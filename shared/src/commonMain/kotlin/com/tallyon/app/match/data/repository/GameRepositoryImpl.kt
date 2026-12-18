package com.tallyon.app.match.data.repository

import com.tallyon.app.core.data.local.safeDbCall
import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.core.domain.error.asEmptyDataResult
import com.tallyon.app.match.data.local.dao.GameDao
import com.tallyon.app.match.data.mapper.toActiveEntity
import com.tallyon.app.match.data.mapper.toDomain
import com.tallyon.app.match.domain.model.Game
import com.tallyon.app.match.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(
    private val gameDao: GameDao,
) : GameRepository {

    override fun observeActiveGame(): Flow<Game?> {
        return gameDao.observeActiveGame().map { it?.toDomain() }
    }

    override suspend fun getActiveGame(): AppResult<Game?, DataError> {
        return safeDbCall {
            gameDao.getActiveGame()?.toDomain()
        }
    }

    override suspend fun startNewActiveGame(game: Game): EmptyResult<DataError> {
        return safeDbCall {
            gameDao.upsertActiveGame(game.toActiveEntity())
        }.asEmptyDataResult()
    }

    override suspend fun lockRound(): EmptyResult<DataError> {
        return safeDbCall {
            gameDao.lockRound()
        }.asEmptyDataResult()
    }

    override suspend fun clearActiveGame(): EmptyResult<DataError> {
        return safeDbCall {
            gameDao.clearActiveGame()
        }.asEmptyDataResult()
    }
}
