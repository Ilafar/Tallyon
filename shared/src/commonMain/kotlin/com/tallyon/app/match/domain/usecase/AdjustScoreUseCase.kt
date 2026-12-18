package com.tallyon.app.match.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.match.domain.repository.MatchPlayerRepository

class AdjustScoreUseCase(
    private val matchPlayerRepository: MatchPlayerRepository,
) : BaseUseCase<AdjustScoreUseCase.Params, Unit, DataError>() {
    override suspend fun invoke(params: Params): AppResult<Unit, DataError> {
        return matchPlayerRepository.adjustPlayerScore(
            playerId = params.playerId,
            delta = params.delta,
        )
    }

    data class Params(
        val playerId: Int,
        val delta: Int,
    )
}
