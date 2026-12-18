package com.tallyon.app.match.domain.repository

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.error.EmptyResult
import com.tallyon.app.match.domain.model.MatchRecord
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeMatchHistory(): Flow<List<MatchRecord>>
    suspend fun getAllMatchHistory(): AppResult<List<MatchRecord>, DataError>
    suspend fun insertMatchHistory(matchRecord: MatchRecord): EmptyResult<DataError>
    suspend fun clearMatchHistory(): EmptyResult<DataError>
}
