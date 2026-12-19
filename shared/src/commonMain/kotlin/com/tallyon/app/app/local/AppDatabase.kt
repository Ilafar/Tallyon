package com.tallyon.app.app.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.tallyon.app.match.data.local.dao.ActiveMatchPlayerDao
import com.tallyon.app.match.data.local.dao.GameDao
import com.tallyon.app.match.data.local.dao.HistoryDao
import com.tallyon.app.match.data.local.entity.ActiveGameEntity
import com.tallyon.app.match.data.local.entity.ActiveMatchPlayerEntity
import com.tallyon.app.match.data.local.entity.MatchHistoryEntity
import com.tallyon.app.player.data.local.dao.PlayerDao
import com.tallyon.app.player.data.local.entity.PlayerEntity

@Database(
    entities = [
        PlayerEntity::class,
        ActiveGameEntity::class,
        ActiveMatchPlayerEntity::class,
        MatchHistoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun activeMatchPlayerDao(): ActiveMatchPlayerDao
    abstract fun historyDao(): HistoryDao

    companion object {
        const val DB_NAME = "app_database.db"
    }
}

@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
