package com.tallyon.app.match.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.tallyon.app.match.data.local.entity.ActiveMatchPlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActiveMatchPlayerDao {
    @Query("SELECT * FROM active_match_players")
    fun observeAll(): Flow<List<ActiveMatchPlayerEntity>>

    @Query("SELECT * FROM active_match_players")
    suspend fun getAll(): List<ActiveMatchPlayerEntity>

    @Upsert
    suspend fun upsertAll(players: List<ActiveMatchPlayerEntity>)

    @Query("UPDATE active_match_players SET score = score + :delta WHERE playerId = :playerId")
    suspend fun adjustScore(playerId: Int, delta: Int)

    @Query("UPDATE active_match_players SET score = 0")
    suspend fun resetScores()

    @Query("DELETE FROM active_match_players")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(players: List<ActiveMatchPlayerEntity>) {
        clearAll()
        upsertAll(players)
    }
}
