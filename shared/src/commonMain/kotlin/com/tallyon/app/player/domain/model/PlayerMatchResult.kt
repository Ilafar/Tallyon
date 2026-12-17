package com.tallyon.app.player.domain.model

data class PlayerMatchResult(
    val playerId: Int,
    val pointsEarned: Int,
    val isWinner: Boolean,
)
