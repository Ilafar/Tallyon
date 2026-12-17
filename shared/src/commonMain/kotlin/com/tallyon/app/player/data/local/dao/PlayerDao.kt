package com.tallyon.app.player.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.tallyon.app.player.data.local.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players")
    fun observeAll(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players")
    suspend fun getAll(): List<PlayerEntity>

    @Upsert
    suspend fun upsert(player: PlayerEntity)

    @Query("DELETE FROM players WHERE id = :playerId")
    suspend fun deleteById(playerId: Int)

    @Query("DELETE FROM players")
    suspend fun clearAll()

    @Query(
        """
        UPDATE players
        SET totalScore = totalScore + :pointsEarned,
            wins = wins + CASE WHEN :isWinner THEN 1 ELSE 0 END,
            losses = losses + CASE WHEN :isWinner THEN 0 ELSE 1 END
        WHERE id = :playerId
        """
    )
    suspend fun recordMatchResult(playerId: Int, pointsEarned: Int, isWinner: Boolean)
}
