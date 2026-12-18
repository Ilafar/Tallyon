package com.tallyon.app.match.data.mapper

import com.tallyon.app.match.data.local.entity.ActiveGameEntity
import com.tallyon.app.match.domain.model.Game

fun ActiveGameEntity.toDomain(): Game {
    return Game(
        id = id,
        name = name,
        currentRound = currentRound,
        maxRounds = maxRounds,
        createdAt = createdAt,
    )
}

fun Game.toActiveEntity(): ActiveGameEntity {
    return ActiveGameEntity(
        id = 1,
        name = name,
        currentRound = currentRound,
        maxRounds = maxRounds,
        createdAt = createdAt,
    )
}
