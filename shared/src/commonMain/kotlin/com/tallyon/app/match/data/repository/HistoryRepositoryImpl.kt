package com.tallyon.app.match.data.repository

import com.tallyon.app.core.data.local.safeDbCall
import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.core.domain.error.asEmptyDataResult
import com.tallyon.app.match.data.local.dao.HistoryDao
import com.tallyon.app.match.data.mapper.toDomain
import com.tallyon.app.match.data.mapper.toHistoryEntity
import com.tallyon.app.match.domain.model.MatchRecord
import com.tallyon.app.match.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl(
    private val historyDao: HistoryDao,
) : HistoryRepository {

    override fun observeMatchHistory(): Flow<List<MatchRecord>> {
        return historyDao.observeMatchHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllMatchHistory(): AppResult<List<MatchRecord>, DataError> {
        return safeDbCall {
            historyDao.getAllMatchHistory().map { it.toDomain() }
        }
    }

    override suspend fun insertMatchHistory(matchRecord: MatchRecord): EmptyResult<DataError> {
        return safeDbCall {
            historyDao.upsertMatchHistory(matchRecord.toHistoryEntity())
        }.asEmptyDataResult()
    }

    override suspend fun clearMatchHistory(): EmptyResult<DataError> {
        return safeDbCall {
            historyDao.clearMatchHistory()
        }.asEmptyDataResult()
    }
}
