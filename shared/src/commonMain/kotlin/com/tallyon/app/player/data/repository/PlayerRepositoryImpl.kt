package com.tallyon.app.player.data.repository

import com.tallyon.app.core.data.local.safeDbCall
import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.core.domain.error.asEmptyDataResult
import com.tallyon.app.player.data.local.dao.PlayerDao
import com.tallyon.app.player.data.mapper.toDomain
import com.tallyon.app.player.data.mapper.toEntity
import com.tallyon.app.player.domain.model.Player
import com.tallyon.app.player.domain.model.PlayerMatchResult
import com.tallyon.app.player.domain.repository.PlayerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class PlayerRepositoryImpl(
    private val playerDao: PlayerDao,
) : PlayerRepository {

    override fun observePlayers(): Flow<List<Player>> {
        return playerDao.observeAll()
            .map { entities -> entities.toDomain() }
            .flowOn(Dispatchers.Default)
    }

    override suspend fun getPlayers(): AppResult<List<Player>, DataError> {
        return safeDbCall {
            playerDao.getAll().toDomain()
        }
    }

    override suspend fun addPlayer(player: Player): EmptyResult<DataError> {
        return safeDbCall {
            playerDao.upsert(player.toEntity())
        }.asEmptyDataResult()
    }

    override suspend fun deletePlayer(playerId: Int): EmptyResult<DataError> {
        return safeDbCall {
            playerDao.deleteById(playerId)
        }.asEmptyDataResult()
    }

    override suspend fun clearPlayers(): EmptyResult<DataError> {
        return safeDbCall {
            playerDao.clearAll()
        }.asEmptyDataResult()
    }

    override suspend fun recordMatchResults(
        results: List<PlayerMatchResult>,
    ): EmptyResult<DataError> {
        return safeDbCall {
            results.forEach { result ->
                playerDao.recordMatchResult(
                    playerId = result.playerId,
                    pointsEarned = result.pointsEarned,
                    isWinner = result.isWinner,
                )
            }
        }.asEmptyDataResult()
    }
}
