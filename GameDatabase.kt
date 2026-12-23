package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 0,
    val bestDistanceMeters: Int = 0,
    val bestSpeedKmh: Int = 0,
    val totalDistanceMeters: Long = 0L,
    val totalCoinsEarned: Long = 0L,
    val totalRuns: Int = 0,
    val selectedSpeedsterId: String = "barry_allen",
    val unlockedSpeedsterIdsCsv: String = "barry_allen",
    val speedLevel: Int = 1,
    val coinLevel: Int = 1,
    val boostLevel: Int = 1,
    val armorLevel: Int = 1,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true
)

@Entity(tableName = "run_records")
data class RunRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val distanceMeters: Int,
    val coinsEarned: Int,
    val maxSpeedKmh: Int,
    val speedsterId: String,
    val wasNewRecord: Boolean,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgressOnce(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PlayerProgressEntity)

    @Query("SELECT * FROM run_records ORDER BY timestampMillis DESC LIMIT 20")
    fun observeRecentRuns(): Flow<List<RunRecordEntity>>

    @Insert
    suspend fun insertRunRecord(record: RunRecordEntity)
}

@Database(
    entities = [PlayerProgressEntity::class, RunRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "speedforce_game.db"
                ).build().also { instance = it }
            }
        }
    }
}
