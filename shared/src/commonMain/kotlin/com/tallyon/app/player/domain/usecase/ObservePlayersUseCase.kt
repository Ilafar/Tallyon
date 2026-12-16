package com.tallyon.app.player.domain.usecase

import com.tallyon.app.player.domain.model.Player
import com.tallyon.app.player.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow

class ObservePlayersUseCase(
    private val playerRepository: PlayerRepository,
) {
    operator fun invoke(): Flow<List<Player>> = playerRepository.observePlayers()
}
