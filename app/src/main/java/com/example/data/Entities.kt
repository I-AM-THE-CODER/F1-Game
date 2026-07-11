package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val credits: Int = 12000, // Starting credits
    val selectedCarId: String = "apex_red",
    val engineUpgradeLevel: Int = 1, // 1 to 10
    val aeroUpgradeLevel: Int = 1,   // 1 to 10
    val brakesUpgradeLevel: Int = 1,  // 1 to 10
    val ersUpgradeLevel: Int = 1,     // 1 to 10
    val engineCards: Int = 0,         // F1 Clash-style blueprints/cards collected
    val aeroCards: Int = 0,
    val brakesCards: Int = 0,
    val ersCards: Int = 0,
    val driverName: String = "Player One",
    val driverXp: Int = 0,
    val racesCompleted: Int = 0,
    val wins: Int = 0,
    val podiums: Int = 0,
    val poles: Int = 0
)

@Entity(tableName = "best_lap_records")
data class BestLapRecord(
    @PrimaryKey val trackId: String,
    val bestLapTimeMillis: Long,
    val tyreCompound: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "driver_standings")
data class DriverStanding(
    @PrimaryKey val driverName: String,
    val teamId: String,
    val points: Int = 0
)

@Dao
interface RacingDao {
    
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun getPlayerProfileFlow(): Flow<PlayerProfile?>

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    suspend fun getPlayerProfileSync(): PlayerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerProfile(profile: PlayerProfile)

    @Query("SELECT * FROM best_lap_records")
    fun getAllLapRecordsFlow(): Flow<List<BestLapRecord>>

    @Query("SELECT * FROM best_lap_records WHERE trackId = :trackId LIMIT 1")
    suspend fun getRecordForTrack(trackId: String): BestLapRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLapRecord(record: BestLapRecord)
    
    @Query("DELETE FROM best_lap_records")
    suspend fun clearRecords()

    @Query("SELECT * FROM driver_standings ORDER BY points DESC")
    fun getAllDriverStandingsFlow(): Flow<List<DriverStanding>>

    @Query("SELECT * FROM driver_standings ORDER BY points DESC")
    suspend fun getAllDriverStandingsSync(): List<DriverStanding>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDriverStanding(standing: DriverStanding)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAllDriverStandings(standings: List<DriverStanding>)

    @Query("DELETE FROM driver_standings")
    suspend fun clearDriverStandings()
}

@Database(entities = [PlayerProfile::class, BestLapRecord::class, DriverStanding::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun racingDao(): RacingDao
}
