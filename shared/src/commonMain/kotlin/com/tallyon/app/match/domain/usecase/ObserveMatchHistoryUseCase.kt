package com.tallyon.app.match.domain.usecase

import com.tallyon.app.match.domain.model.MatchRecord
import com.tallyon.app.match.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow

class ObserveMatchHistoryUseCase(
    private val historyRepository: HistoryRepository,
) {
    operator fun invoke(): Flow<List<MatchRecord>> = historyRepository.observeMatchHistory()
}
