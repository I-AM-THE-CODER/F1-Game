package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RacingRepository(private val dao: RacingDao) {

    val playerProfile: Flow<PlayerProfile> = dao.getPlayerProfileFlow().map { it ?: PlayerProfile() }
    val bestLapRecords: Flow<List<BestLapRecord>> = dao.getAllLapRecordsFlow()
    val driverStandings: Flow<List<DriverStanding>> = dao.getAllDriverStandingsFlow()

    suspend fun getDriverStandingsSync(): List<DriverStanding> {
        return dao.getAllDriverStandingsSync()
    }

    suspend fun saveAllDriverStandings(standings: List<DriverStanding>) {
        dao.saveAllDriverStandings(standings)
    }

    suspend fun clearDriverStandings() {
        dao.clearDriverStandings()
    }

    suspend fun getProfile(): PlayerProfile {
        return dao.getPlayerProfileSync() ?: PlayerProfile()
    }

    suspend fun saveProfile(profile: PlayerProfile) {
        dao.savePlayerProfile(profile)
    }

    suspend fun updateCredits(creditsDiff: Int) {
        val current = getProfile()
        saveProfile(current.copy(credits = (current.credits + creditsDiff).coerceAtLeast(0)))
    }

    suspend fun selectCar(carId: String) {
        val current = getProfile()
        saveProfile(current.copy(selectedCarId = carId))
    }

    fun getRequiredCardsForUpgrade(currentLevel: Int): Int {
        return when (currentLevel) {
            1 -> 4
            2 -> 10
            3 -> 25
            4 -> 50
            5 -> 100
            6 -> 200
            7 -> 400
            8 -> 800
            9 -> 1500
            else -> Int.MAX_VALUE
        }
    }

    fun getUpgradeCost(currentLevel: Int): Int {
        return when (currentLevel) {
            1 -> 500
            2 -> 1500
            3 -> 4000
            4 -> 10000
            5 -> 25000
            6 -> 50000
            7 -> 100000
            8 -> 200000
            9 -> 500000
            else -> Int.MAX_VALUE
        }
    }

    suspend fun buyCrate(cost: Int = 2500): Map<String, Int>? {
        val current = getProfile()
        if (current.credits < cost) return null
        
        // Generate random cards (F1 Clash style crate unboxing)
        // Award cards for all 4 components
        val engineReward = (5..15).random()
        val aeroReward = (5..15).random()
        val brakesReward = (5..15).random()
        val ersReward = (5..15).random()
        
        val updatedProfile = current.copy(
            credits = current.credits - cost,
            engineCards = current.engineCards + engineReward,
            aeroCards = current.aeroCards + aeroReward,
            brakesCards = current.brakesCards + brakesReward,
            ersCards = current.ersCards + ersReward
        )
        saveProfile(updatedProfile)
        
        return mapOf(
            "engine" to engineReward,
            "aero" to aeroReward,
            "brakes" to brakesReward,
            "ers" to ersReward
        )
    }

    suspend fun awardRandomCards(minAmount: Int = 4, maxAmount: Int = 10): Map<String, Int> {
        val current = getProfile()
        
        // Award cards randomly to 2-3 components to simulate a race win chest
        val engineReward = if ((0..1).random() == 1) (minAmount..maxAmount).random() else 0
        val aeroReward = if ((0..1).random() == 1) (minAmount..maxAmount).random() else 0
        val brakesReward = if ((0..1).random() == 1) (minAmount..maxAmount).random() else 0
        val ersReward = if (engineReward == 0 && aeroReward == 0 && brakesReward == 0) (minAmount..maxAmount).random() else if ((0..1).random() == 1) (minAmount..maxAmount).random() else 0
        
        val updatedProfile = current.copy(
            engineCards = current.engineCards + engineReward,
            aeroCards = current.aeroCards + aeroReward,
            brakesCards = current.brakesCards + brakesReward,
            ersCards = current.ersCards + ersReward
        )
        saveProfile(updatedProfile)
        
        return mapOf(
            "engine" to engineReward,
            "aero" to aeroReward,
            "brakes" to brakesReward,
            "ers" to ersReward
        ).filter { it.value > 0 }
    }

    suspend fun upgradeComponent(componentType: String): Boolean {
        val current = getProfile()
        
        val updatedProfile = when (componentType) {
            "engine" -> {
                val cost = getUpgradeCost(current.engineUpgradeLevel)
                val reqCards = getRequiredCardsForUpgrade(current.engineUpgradeLevel)
                if (current.engineUpgradeLevel < 10 && current.engineCards >= reqCards && current.credits >= cost) {
                    current.copy(
                        credits = current.credits - cost,
                        engineUpgradeLevel = current.engineUpgradeLevel + 1,
                        engineCards = current.engineCards - reqCards
                    )
                } else return false
            }
            
            "aero" -> {
                val cost = getUpgradeCost(current.aeroUpgradeLevel)
                val reqCards = getRequiredCardsForUpgrade(current.aeroUpgradeLevel)
                if (current.aeroUpgradeLevel < 10 && current.aeroCards >= reqCards && current.credits >= cost) {
                    current.copy(
                        credits = current.credits - cost,
                        aeroUpgradeLevel = current.aeroUpgradeLevel + 1,
                        aeroCards = current.aeroCards - reqCards
                    )
                } else return false
            }
            
            "brakes" -> {
                val cost = getUpgradeCost(current.brakesUpgradeLevel)
                val reqCards = getRequiredCardsForUpgrade(current.brakesUpgradeLevel)
                if (current.brakesUpgradeLevel < 10 && current.brakesCards >= reqCards && current.credits >= cost) {
                    current.copy(
                        credits = current.credits - cost,
                        brakesUpgradeLevel = current.brakesUpgradeLevel + 1,
                        brakesCards = current.brakesCards - reqCards
                    )
                } else return false
            }
            
            "ers" -> {
                val cost = getUpgradeCost(current.ersUpgradeLevel)
                val reqCards = getRequiredCardsForUpgrade(current.ersUpgradeLevel)
                if (current.ersUpgradeLevel < 10 && current.ersCards >= reqCards && current.credits >= cost) {
                    current.copy(
                        credits = current.credits - cost,
                        ersUpgradeLevel = current.ersUpgradeLevel + 1,
                        ersCards = current.ersCards - reqCards
                    )
                } else return false
            }
            
            else -> return false
        }
        
        saveProfile(updatedProfile)
        return true
    }

    suspend fun checkAndUpdateBestLap(trackId: String, lapTimeMillis: Long, tyreCompound: String): Boolean {
        val existing = dao.getRecordForTrack(trackId)
        if (existing == null || lapTimeMillis < existing.bestLapTimeMillis) {
            dao.saveLapRecord(
                BestLapRecord(
                    trackId = trackId,
                    bestLapTimeMillis = lapTimeMillis,
                    tyreCompound = tyreCompound
                )
            )
            return true
        }
        return false
    }

    suspend fun resetProfile() {
        dao.savePlayerProfile(PlayerProfile(
            id = 1,
            credits = 12000,
            selectedCarId = "apex_red",
            engineUpgradeLevel = 1,
            aeroUpgradeLevel = 1,
            brakesUpgradeLevel = 1,
            ersUpgradeLevel = 1,
            engineCards = 0,
            aeroCards = 0,
            brakesCards = 0,
            ersCards = 0,
            driverName = "Player One",
            driverXp = 0,
            racesCompleted = 0,
            wins = 0,
            podiums = 0,
            poles = 0
        ))
        dao.clearRecords()
        dao.clearDriverStandings()
    }
}
