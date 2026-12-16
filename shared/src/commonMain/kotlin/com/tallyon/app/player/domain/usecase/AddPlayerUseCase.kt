package com.tallyon.app.player.domain.usecase

import com.tallyon.app.core.domain.error.AppResult
import com.tallyon.app.core.domain.usecase.BaseUseCase
import com.tallyon.app.player.domain.error.AddPlayerError
import com.tallyon.app.player.domain.model.Player
import com.tallyon.app.player.domain.repository.PlayerRepository

class AddPlayerUseCase(
    private val playerRepository: PlayerRepository,
) : BaseUseCase<Player, Unit, AddPlayerError>() {

    override suspend operator fun invoke(params: Player): AppResult<Unit, AddPlayerError> {
        val normalizedName = params.name.trim()
            .replaceFirstChar(Char::titlecase)

        if (normalizedName.isBlank()) {
            return AppResult.Error(AddPlayerError.BlankName)
        }

        if (normalizedName.length > 20) {
            return AppResult.Error(AddPlayerError.NameTooLong)
        }

        val normalizedPlayer = params.copy(name = normalizedName)
        return when (val result = playerRepository.addPlayer(normalizedPlayer)) {
            is AppResult.Error -> AppResult.Error(AddPlayerError.Data(result.error))
            is AppResult.Success -> AppResult.Success(Unit)
        }
    }
}
