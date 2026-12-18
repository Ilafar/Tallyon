package com.tallyon.app.match.domain.model

data class MatchRecord(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val createdAt: Long,
    val participants: List<MatchParticipant>,
) {
    val champion: MatchParticipant?
        get() = participants.minByOrNull { it.rank } ?: participants.firstOrNull()
}
