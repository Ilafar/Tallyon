package com.tallyon.app.player.data.mapper

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem
import com.tallyon.app.player.data.local.entity.PlayerEntity
import com.tallyon.app.player.domain.model.Player

fun PlayerEntity.toDomain(): Player {
    return Player(
        id = id,
        name = name,
        emblem = runCatching { PlayerEmblem.valueOf(emblem) }.getOrDefault(PlayerEmblem.Gamepad),
        accent = runCatching { AccentColor.valueOf(accent) }.getOrDefault(AccentColor.Emerald),
        totalScore = totalScore,
        wins = wins,
        losses = losses,
    )
}

fun Player.toEntity(): PlayerEntity {
    return PlayerEntity(
        id = id,
        name = name,
        emblem = emblem.name,
        accent = accent.name,
        totalScore = totalScore,
        wins = wins,
        losses = losses,
    )
}

fun List<PlayerEntity>.toDomain(): List<Player> = map { it.toDomain() }
