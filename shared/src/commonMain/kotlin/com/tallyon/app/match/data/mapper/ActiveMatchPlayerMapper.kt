package com.tallyon.app.match.data.mapper

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem
import com.tallyon.app.match.data.local.entity.ActiveMatchPlayerEntity
import com.tallyon.app.match.domain.model.MatchParticipant

fun ActiveMatchPlayerEntity.toDomain(): MatchParticipant {
    return MatchParticipant(
        id = playerId,
        name = name,
        emblem = runCatching { PlayerEmblem.valueOf(emblem) }.getOrDefault(PlayerEmblem.Gamepad),
        accent = runCatching { AccentColor.valueOf(accent) }.getOrDefault(AccentColor.Emerald),
        score = score,
        rank = rank,
    )
}

fun MatchParticipant.toActiveMatchEntity(): ActiveMatchPlayerEntity {
    return ActiveMatchPlayerEntity(
        playerId = id,
        name = name,
        emblem = emblem.name,
        accent = accent.name,
        score = score,
        rank = rank,
    )
}

fun List<ActiveMatchPlayerEntity>.toDomain(): List<MatchParticipant> = map { it.toDomain() }

fun List<MatchParticipant>.toActiveMatchEntities(): List<ActiveMatchPlayerEntity> =
    map { it.toActiveMatchEntity() }
