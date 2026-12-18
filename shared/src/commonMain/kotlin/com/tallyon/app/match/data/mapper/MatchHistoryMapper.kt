package com.tallyon.app.match.data.mapper

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem
import com.tallyon.app.match.data.local.entity.MatchHistoryEntity
import com.tallyon.app.match.domain.model.MatchParticipant
import com.tallyon.app.match.domain.model.MatchRecord

fun MatchHistoryEntity.toDomain(): MatchRecord {
    return MatchRecord(
        id = id.toString(),
        title = title,
        durationMinutes = durationMinutes,
        createdAt = createdAt,
        participants = participantsSnapshot.toMatchParticipantList(),
    )
}

fun MatchRecord.toHistoryEntity(): MatchHistoryEntity {
    return MatchHistoryEntity(
        id = id.toIntOrNull() ?: 0,
        title = title,
        durationMinutes = durationMinutes,
        createdAt = createdAt,
        participantsSnapshot = participants.toSnapshotString(),
    )
}

fun List<MatchParticipant>.toSnapshotString(): String {
    return joinToString(";;") { participant ->
        listOf(
            participant.id,
            participant.name,
            participant.emblem.name,
            participant.accent.name,
            participant.score,
            participant.rank,
        ).joinToString("||")
    }
}

fun String.toMatchParticipantList(): List<MatchParticipant> {
    if (isBlank()) return emptyList()
    return split(";;").mapNotNull { entry ->
        val parts = entry.split("||")
        if (parts.size >= 6) {
            MatchParticipant(
                id = parts[0].toIntOrNull() ?: 0,
                name = parts[1],
                emblem = runCatching { PlayerEmblem.valueOf(parts[2]) }.getOrDefault(PlayerEmblem.Gamepad),
                accent = runCatching { AccentColor.valueOf(parts[3]) }.getOrDefault(AccentColor.Emerald),
                score = parts[4].toIntOrNull() ?: 0,
                rank = parts[5].toIntOrNull() ?: 0,
            )
        } else null
    }
}
