package com.tallyon.app.player.domain.model

import com.tallyon.app.core.domain.model.AccentColor
import com.tallyon.app.core.domain.model.PlayerEmblem

data class RankingEntry(
    val rank: Int,
    val name: String,
    val tag: String,
    val emblem: PlayerEmblem,
    val accent: AccentColor,
    val wins: Int,
    val matches: Int,
    val score: Int,
)

fun List<Player>.toRankedEntries(): List<RankingEntry> {
    return sortedWith(
        compareByDescending<Player> { it.wins }
            .thenByDescending { it.totalScore },
    ).mapIndexed { index, player ->
        RankingEntry(
            rank = index + 1,
            name = player.name,
            tag = player.name,
            emblem = player.emblem,
            accent = player.accent,
            wins = player.wins,
            matches = player.wins + player.losses,
            score = player.totalScore,
        )
    }
}
