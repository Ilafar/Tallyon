package com.tallyon.app.player.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.error.DataError
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.player.domain.repository.PlayerRepository

class DeletePlayerUseCase(
    private val playerRepository: PlayerRepository,
) : BaseUseCase<Int, Unit, DataError>() {
    override suspend fun invoke(params: Int): AppResult<Unit, DataError> =
        playerRepository.deletePlayer(params)
}
