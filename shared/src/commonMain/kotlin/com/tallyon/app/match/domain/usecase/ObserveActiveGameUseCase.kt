package com.tallyon.app.match.domain.usecase

import com.tallyon.app.match.domain.model.Game
import com.tallyon.app.match.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow

class ObserveActiveGameUseCase(
    private val gameRepository: GameRepository,
) {
    operator fun invoke(): Flow<Game?> = gameRepository.observeActiveGame()
}
