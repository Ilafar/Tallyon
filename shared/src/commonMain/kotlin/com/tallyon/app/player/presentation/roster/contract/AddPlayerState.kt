package com.tallyon.app.player.presentation.roster.contract

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem
import com.tallyon.app.core.presentation.base.UiState
import com.tallyon.app.core.presentation.util.UiText
import com.tallyon.app.player.domain.model.Player

data class AddPlayerState(
    val name: String = "",
    val nameError: UiText? = null,
    val emblem: PlayerEmblem = PlayerEmblem.Gamepad,
    val accent: AccentColor = AccentColor.Emerald,
    val roster: List<Player> = emptyList(),
) : UiState {
    val isRosterEmpty: Boolean get() = roster.isEmpty()
    val isRosterFull: Boolean get() = roster.size == 10
}
