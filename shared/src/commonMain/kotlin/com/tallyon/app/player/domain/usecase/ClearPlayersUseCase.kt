package com.tallyon.app.player.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.core.domain.usecase.NoParams
import com.tallyon.app.player.domain.repository.PlayerRepository

class ClearPlayersUseCase(
    private val playerRepository: PlayerRepository,
) : BaseUseCase<NoParams, Unit, DataError>() {
    override suspend fun invoke(params: NoParams): AppResult<Unit, DataError> =
        playerRepository.clearPlayers()
}
