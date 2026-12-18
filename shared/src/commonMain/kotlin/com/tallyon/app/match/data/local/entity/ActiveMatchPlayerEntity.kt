package com.tallyon.app.match.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_match_players")
data class ActiveMatchPlayerEntity(
    @PrimaryKey val playerId: Int,
    val name: String,
    val emblem: String,
    val accent: String,
    val score: Int = 0,
    val rank: Int = 0,
)
