package com.example.data.repository

import com.example.data.local.GameDao
import com.example.data.local.PlayerProgressEntity
import com.example.data.local.RunRecordEntity
import com.example.data.model.PlayerProgressState
import com.example.data.model.SpeedsterCatalog
import com.example.data.model.UpgradeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    val progressFlow: Flow<PlayerProgressState> = dao.observeProgress()
        .map { entity -> entity?.toState() ?: PlayerProgressState() }

    val recentRunsFlow: Flow<List<RunRecordEntity>> = dao.observeRecentRuns()

    suspend fun ensureInitialized() {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(PlayerProgressEntity())
        }
    }

    suspend fun recordRun(
        distanceMeters: Int,
        coinsEarned: Int,
        maxSpeedKmh: Int,
        speedsterId: String
    ): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val isNewRecord = distanceMeters > current.bestDistanceMeters
        val updated = current.copy(
            coins = current.coins + coinsEarned,
            bestDistanceMeters = maxOf(current.bestDistanceMeters, distanceMeters),
            bestSpeedKmh = maxOf(current.bestSpeedKmh, maxSpeedKmh),
            totalDistanceMeters = current.totalDistanceMeters + distanceMeters.toLong(),
            totalCoinsEarned = current.totalCoinsEarned + coinsEarned.toLong(),
            totalRuns = current.totalRuns + 1
        )
        dao.upsertProgress(updated)
        dao.insertRunRecord(
            RunRecordEntity(
                distanceMeters = distanceMeters,
                coinsEarned = coinsEarned,
                maxSpeedKmh = maxSpeedKmh,
                speedsterId = speedsterId,
                wasNewRecord = isNewRecord
            )
        )
        return isNewRecord
    }

    suspend fun buyUpgrade(type: UpgradeType): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val state = current.toState()
        val currentLevel = state.levelOf(type)
        if (currentLevel >= type.maxLevel) return false
        val cost = type.costForNextLevel(currentLevel)
        if (current.coins < cost) return false

        val updated = when (type) {
            UpgradeType.SPEED -> current.copy(coins = current.coins - cost, speedLevel = currentLevel + 1)
            UpgradeType.COIN_VALUE -> current.copy(coins = current.coins - cost, coinLevel = currentLevel + 1)
            UpgradeType.BOOST_POWER -> current.copy(coins = current.coins - cost, boostLevel = currentLevel + 1)
            UpgradeType.PHASE_ARMOR -> current.copy(coins = current.coins - cost, armorLevel = currentLevel + 1)
        }
        dao.upsertProgress(updated)
        return true
    }

    suspend fun buySpeedster(speedsterId: String): Boolean {
        val speedster = SpeedsterCatalog.byId(speedsterId)
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val unlocked = current.unlockedSet().toMutableSet()
        if (speedster.id in unlocked) return false
        if (current.coins < speedster.price) return false

        unlocked.add(speedster.id)
        dao.upsertProgress(
            current.copy(
                coins = current.coins - speedster.price,
                unlockedSpeedsterIdsCsv = unlocked.joinToString(","),
                selectedSpeedsterId = speedster.id
            )
        )
        return true
    }

    suspend fun selectSpeedster(speedsterId: String): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val unlocked = current.unlockedSet()
        if (speedsterId !in unlocked) return false
        dao.upsertProgress(current.copy(selectedSpeedsterId = speedsterId))
        return true
    }

    suspend fun toggleHaptics() {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(hapticsEnabled = !current.hapticsEnabled))
    }

    suspend fun toggleSound() {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(soundEnabled = !current.soundEnabled))
    }

    private fun PlayerProgressEntity.unlockedSet(): Set<String> =
        unlockedSpeedsterIdsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
            .ifEmpty { setOf(SpeedsterCatalog.BARRY_ID) }

    private fun PlayerProgressEntity.toState(): PlayerProgressState = PlayerProgressState(
        coins = coins,
        bestDistanceMeters = bestDistanceMeters,
        bestSpeedKmh = bestSpeedKmh,
        totalDistanceMeters = totalDistanceMeters,
        totalCoinsEarned = totalCoinsEarned,
        totalRuns = totalRuns,
        selectedSpeedsterId = selectedSpeedsterId,
        unlockedSpeedsterIds = unlockedSet(),
        speedLevel = speedLevel,
        coinLevel = coinLevel,
        boostLevel = boostLevel,
        armorLevel = armorLevel,
        hapticsEnabled = hapticsEnabled,
        soundEnabled = soundEnabled
    )
}
