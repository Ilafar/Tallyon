package com.tallyon.app.player.domain.model

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem

data class Player(
    val id: Int = 0,
    val name: String,
    val emblem: PlayerEmblem,
    val accent: AccentColor,
    val totalScore: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
)
