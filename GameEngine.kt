package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.model.PlayerProgressState
import com.example.data.model.Speedster
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class GamePhase {
    RUNNING,
    PAUSED,
    CAUGHT
}

enum class EntityKind {
    BARRIER,
    DARK_RIFT,
    COIN,
    ENERGY_SHARD,
    SHIELD_PICKUP,
    MAGNET_PICKUP
}

data class TrackEntity(
    val id: Long,
    val lane: Int,
    var yNorm: Float,
    val kind: EntityKind,
    var collected: Boolean = false,
    var nearMissed: Boolean = false
)

data class SparkParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    var maxLife: Float,
    val color: Color,
    val radiusDp: Float
)

data class FloatingText(
    val id: Long,
    val text: String,
    var xNorm: Float,
    var yNorm: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color
)

data class RunSummary(
    val distanceMeters: Int,
    val coinsEarned: Int,
    val maxSpeedKmh: Int,
    val bestCombo: Int,
    val obstaclesDodged: Int
)

enum class GameEvent {
    COIN,
    LANE_SHIFT,
    BOOST_START,
    POWER_UP,
    STUMBLE,
    SHIELD_BREAK,
    BARRIER_SHATTER,
    CAUGHT
}

class SpeedforceGameEngine(
    val progress: PlayerProgressState,
    val speedster: Speedster = progress.selectedSpeedster
) {
    companion object {
        const val PLAYER_Y = 0.72f
        const val MAX_BLACK_FLASH_GAP = 75f
        const val INITIAL_BLACK_FLASH_GAP = 46f
    }

    private val random = Random(System.nanoTime())
    private var nextEntityId = 1L
    private var nextTextId = 1L

    var phase: GamePhase = GamePhase.RUNNING
        private set

    var targetLane: Int = 1
        private set

    var playerLanePos: Float = 1f
        private set

    var elapsedSeconds: Float = 0f
        private set

    var roadScroll: Float = 0f
        private set

    var distanceMeters: Float = 0f
        private set

    var coinsEarned: Int = 0
        private set

    var currentSpeedKmh: Float = speedster.baseSpeedKmh * 0.72f
        private set

    var maxSpeedKmh: Int = speedster.baseSpeedKmh
        private set

    var blackFlashGapMeters: Float = INITIAL_BLACK_FLASH_GAP
        private set

    var boostCharge: Float = 0.35f
        private set

    var boostTimer: Float = 0f
        private set

    var shieldActive: Boolean = speedster.startingShield
        private set

    var magnetTimer: Float = 0f
        private set

    var stumbleTimer: Float = 0f
        private set

    var screenShake: Float = 0f
        private set

    var hitFlashAlpha: Float = 0f
        private set

    var lightningFlashAlpha: Float = 0f
        private set

    var comboCount: Int = 1
        private set

    var comboTimer: Float = 0f
        private set

    var bestCombo: Int = 1
        private set

    var obstaclesDodged: Int = 0
        private set

    private var waveSpawnTimer: Float = 0.9f
    private var lightningStormTimer: Float = 3.5f
    private var passiveCoinAccumulator: Float = 0f
    private var boostJustReadyNotified = false

    val entities: MutableList<TrackEntity> = mutableListOf()
    val particles: MutableList<SparkParticle> = mutableListOf()
    val floatingTexts: MutableList<FloatingText> = mutableListOf()
    private val pendingEvents: MutableList<GameEvent> = mutableListOf()

    val isBoosting: Boolean get() = boostTimer > 0f
    val isMagnetActive: Boolean get() = magnetTimer > 0f
    val canActivateBoost: Boolean get() = boostCharge >= 1f && !isBoosting && phase == GamePhase.RUNNING
    val dangerLevel: Float get() = (1f - (blackFlashGapMeters / 36f)).coerceIn(0f, 1f)

    fun consumeEvents(): List<GameEvent> {
        if (pendingEvents.isEmpty()) return emptyList()
        val copy = pendingEvents.toList()
        pendingEvents.clear()
        return copy
    }

    fun shiftLane(delta: Int) {
        if (phase != GamePhase.RUNNING) return
        val next = (targetLane + delta).coerceIn(0, 2)
        if (next != targetLane) {
            targetLane = next
            pendingEvents.add(GameEvent.LANE_SHIFT)
            spawnSparks(
                xNorm = laneToNormX(playerLanePos),
                yNorm = PLAYER_Y + 0.02f,
                count = 7,
                color = speedster.lightningColor
            )
        }
    }

    fun setLane(lane: Int) {
        if (phase != GamePhase.RUNNING) return
        val clamped = lane.coerceIn(0, 2)
        if (clamped != targetLane) {
            targetLane = clamped
            pendingEvents.add(GameEvent.LANE_SHIFT)
            spawnSparks(
                xNorm = laneToNormX(playerLanePos),
                yNorm = PLAYER_Y + 0.02f,
                count = 7,
                color = speedster.lightningColor
            )
        }
    }

    fun activateBoost() {
        if (!canActivateBoost) return
        boostCharge = 0f
        boostJustReadyNotified = false
        boostTimer = progress.effectiveBoostDurationSec
        stumbleTimer = 0f
        blackFlashGapMeters = min(MAX_BLACK_FLASH_GAP, blackFlashGapMeters + 16f)
        screenShake = max(screenShake, 0.4f)
        lightningFlashAlpha = 0.65f
        pendingEvents.add(GameEvent.BOOST_START)
        addFloatingText("СПИДБУСТ!", laneToNormX(playerLanePos), PLAYER_Y - 0.1f, Color(0xFF24E5FF))
        spawnSparks(laneToNormX(playerLanePos), PLAYER_Y, 22, speedster.lightningColor)
    }

    fun togglePause() {
        phase = when (phase) {
            GamePhase.RUNNING -> GamePhase.PAUSED
            GamePhase.PAUSED -> GamePhase.RUNNING
            GamePhase.CAUGHT -> GamePhase.CAUGHT
        }
    }

    fun pause() {
        if (phase == GamePhase.RUNNING) {
            phase = GamePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.RUNNING
        }
    }

    fun buildSummary(): RunSummary = RunSummary(
        distanceMeters = distanceMeters.toInt(),
        coinsEarned = coinsEarned,
        maxSpeedKmh = maxSpeedKmh,
        bestCombo = bestCombo,
        obstaclesDodged = obstaclesDodged
    )

    fun update(rawDt: Float) {
        if (phase != GamePhase.RUNNING) return
        val dt = rawDt.coerceIn(0f, 0.05f)
        elapsedSeconds += dt

        // Smooth lane movement (ultra snappy for speedsters!)
        val laneDiff = targetLane - playerLanePos
        playerLanePos += laneDiff * min(1f, dt * 16.5f)
        if (abs(laneDiff) < 0.008f) playerLanePos = targetLane.toFloat()

        // Timers
        if (boostTimer > 0f) boostTimer = max(0f, boostTimer - dt)
        if (magnetTimer > 0f) magnetTimer = max(0f, magnetTimer - dt)
        if (stumbleTimer > 0f) stumbleTimer = max(0f, stumbleTimer - dt)
        if (screenShake > 0f) screenShake = max(0f, screenShake - dt * 2.8f)
        if (hitFlashAlpha > 0f) hitFlashAlpha = max(0f, hitFlashAlpha - dt * 2.6f)
        if (lightningFlashAlpha > 0f) lightningFlashAlpha = max(0f, lightningFlashAlpha - dt * 2.2f)

        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) comboCount = 1
        }

        // Occasional storm flash for dramatic atmosphere
        lightningStormTimer -= dt
        if (lightningStormTimer <= 0f) {
            lightningFlashAlpha = max(lightningFlashAlpha, 0.24f)
            lightningStormTimer = random.nextFloat() * 4.5f + 3.2f
        }

        // Speed calculation: Scales cleanly with upgrades, selected speedster, combo, and boost
        val baseTop = progress.effectiveTopSpeedKmh.toFloat()
        val rampFactor = (0.76f + (elapsedSeconds / 65f).coerceAtMost(0.42f))
        var targetSpeed = baseTop * rampFactor + (comboCount - 1) * 14f
        if (isBoosting) targetSpeed *= 1.48f
        if (stumbleTimer > 0f) targetSpeed *= 0.56f

        currentSpeedKmh += (targetSpeed - currentSpeedKmh) * min(1f, dt * 4.2f)
        if (currentSpeedKmh.toInt() > maxSpeedKmh) maxSpeedKmh = currentSpeedKmh.toInt()

        // Distance & passive coin trickle for running at blistering speeds
        val metersPerSecond = currentSpeedKmh * 0.115f
        distanceMeters += metersPerSecond * dt
        passiveCoinAccumulator += (metersPerSecond * dt) * 0.045f * progress.effectiveCoinMultiplier
        if (passiveCoinAccumulator >= 1f) {
            val gained = passiveCoinAccumulator.toInt()
            passiveCoinAccumulator -= gained
            coinsEarned += gained
        }

        // Ambient boost trickle
        if (!isBoosting) {
            boostCharge = (boostCharge + dt * 0.042f * progress.effectiveBoostChargeMultiplier).coerceAtMost(1f)
            if (boostCharge >= 1f && !boostJustReadyNotified) {
                boostJustReadyNotified = true
                addFloatingText("БУСТ ГОТОВ!", laneToNormX(playerLanePos), PLAYER_Y - 0.12f, Color(0xFF24E5FF))
            }
        }

        // Black Flash escalation: relentlessly chases faster over time
        val blackFlashBaseSpeed = (285f + elapsedSeconds * 11.8f + distanceMeters * 0.048f) *
            (1f - speedster.blackFlashSlowdown)
        val gapDeltaPerSec = ((currentSpeedKmh - blackFlashBaseSpeed) * 0.055f) +
            if (isBoosting) 11.5f else -1.15f
        blackFlashGapMeters = (blackFlashGapMeters + gapDeltaPerSec * dt)
            .coerceIn(0f, MAX_BLACK_FLASH_GAP)

        // Track scroll speed (normalized track heights per second)
        val trackFlowSpeed = (0.46f + (currentSpeedKmh / 1450f)).coerceIn(0.45f, 1.38f) *
            if (isBoosting) 1.24f else 1f
        roadScroll = (roadScroll + trackFlowSpeed * dt) % 1f

        // Spawn ambient speedster trail sparks
        if (random.nextFloat() < (if (isBoosting) 0.95f else 0.52f)) {
            particles.add(
                SparkParticle(
                    xNorm = laneToNormX(playerLanePos) + (random.nextFloat() - 0.5f) * 0.055f,
                    yNorm = PLAYER_Y + 0.025f,
                    vx = (random.nextFloat() - 0.5f) * 0.12f,
                    vy = 0.28f + random.nextFloat() * 0.35f,
                    life = 0.28f + random.nextFloat() * 0.18f,
                    maxLife = 0.45f,
                    color = if (isBoosting) Color(0xFF24E5FF) else speedster.lightningColor,
                    radiusDp = if (isBoosting) 4.2f else 2.6f
                )
            )
        }

        // Spawn waves
        waveSpawnTimer -= dt
        if (waveSpawnTimer <= 0f) {
            spawnWave()
            val difficultyTightening = (elapsedSeconds / 110f).coerceAtMost(0.32f)
            waveSpawnTimer = (0.96f - difficultyTightening - if (isBoosting) 0.16f else 0f)
                .coerceAtLeast(0.42f)
        }

        // Update entities & check collisions
        val playerX = laneToNormX(playerLanePos)
        val magnetRange = if (isMagnetActive) 0.42f else (0.11f + speedster.magnetRadiusBonus * 0.12f)

        val iterator = entities.iterator()
        while (iterator.hasNext()) {
            val e = iterator.next()
            e.yNorm += trackFlowSpeed * dt

            // Magnetic coin pull
            if (!e.collected && e.kind == EntityKind.COIN && isMagnetActive && e.yNorm in 0.28f..0.82f) {
                val distY = abs(e.yNorm - PLAYER_Y)
                if (distY < magnetRange) {
                    val pullX = (playerLanePos - e.lane) * 0.06f
                    if (abs(playerLanePos - e.lane) < 2.2f) {
                        e.yNorm += (PLAYER_Y - e.yNorm) * min(1f, dt * 8f)
                        if (distY < 0.09f && abs(laneToNormX(e.lane.toFloat()) + pullX - playerX) < 0.35f) {
                            collectEntity(e, playerX)
                        }
                    }
                }
            }

            // Standard collision window
            if (!e.collected && e.yNorm in (PLAYER_Y - 0.055f)..(PLAYER_Y + 0.052f)) {
                val laneDistance = abs(e.lane - playerLanePos)
                val pickupTolerance = when (e.kind) {
                    EntityKind.COIN -> 0.56f + speedster.magnetRadiusBonus * 0.22f
                    EntityKind.ENERGY_SHARD, EntityKind.SHIELD_PICKUP, EntityKind.MAGNET_PICKUP -> 0.58f
                    EntityKind.BARRIER, EntityKind.DARK_RIFT -> 0.44f
                }

                if (laneDistance < pickupTolerance) {
                    collectEntity(e, playerX)
                }
            }

            // Near-miss dodge reward!
            if (!e.collected && !e.nearMissed &&
                (e.kind == EntityKind.BARRIER || e.kind == EntityKind.DARK_RIFT) &&
                e.yNorm > PLAYER_Y + 0.06f
            ) {
                e.nearMissed = true
                obstaclesDodged++
                if (abs(e.lane - playerLanePos) in 0.45f..1.35f) {
                    comboCount = min(5, comboCount + 1)
                    comboTimer = 4.2f
                    bestCombo = max(bestCombo, comboCount)
                    boostCharge = (boostCharge + 0.055f * progress.effectiveBoostChargeMultiplier).coerceAtMost(1f)
                    if (comboCount >= 2) {
                        addFloatingText("КОМБО ×$comboCount", playerX, PLAYER_Y - 0.075f, Color(0xFFFFD447))
                    }
                }
            }

            if (e.collected || e.yNorm > 1.15f) {
                iterator.remove()
            }
        }

        // Update particles
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.xNorm += p.vx * dt
            p.yNorm += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) pIter.remove()
        }

        // Update floating texts
        val tIter = floatingTexts.iterator()
        while (tIter.hasNext()) {
            val t = tIter.next()
            t.yNorm -= 0.14f * dt
            t.life -= dt
            if (t.life <= 0f) tIter.remove()
        }

        // Caught by Black Flash!
        if (blackFlashGapMeters <= 0f) {
            phase = GamePhase.CAUGHT
            screenShake = 1.0f
            hitFlashAlpha = 0.9f
            pendingEvents.add(GameEvent.CAUGHT)
            spawnSparks(playerX, PLAYER_Y, 32, Color(0xFFFF1744))
        }
    }

    private fun collectEntity(entity: TrackEntity, playerX: Float) {
        entity.collected = true
        when (entity.kind) {
            EntityKind.COIN -> {
                val baseVal = 6 + (distanceMeters / 160f).toInt().coerceAtMost(18)
                val earned = max(1, (baseVal * progress.effectiveCoinMultiplier * (1f + (comboCount - 1) * 0.28f)).toInt())
                coinsEarned += earned
                boostCharge = (boostCharge + 0.025f * progress.effectiveBoostChargeMultiplier).coerceAtMost(1f)
                comboTimer = max(comboTimer, 2.8f)
                pendingEvents.add(GameEvent.COIN)
                spawnSparks(laneToNormX(entity.lane.toFloat()), entity.yNorm, 6, Color(0xFFFFC828))
                addFloatingText("+$earned $", laneToNormX(entity.lane.toFloat()), entity.yNorm - 0.03f, Color(0xFFFFD447))
            }

            EntityKind.ENERGY_SHARD -> {
                boostCharge = (boostCharge + 0.24f * progress.effectiveBoostChargeMultiplier).coerceAtMost(1f)
                blackFlashGapMeters = min(MAX_BLACK_FLASH_GAP, blackFlashGapMeters + 3.5f)
                pendingEvents.add(GameEvent.POWER_UP)
                spawnSparks(laneToNormX(entity.lane.toFloat()), entity.yNorm, 12, Color(0xFF24E5FF))
                addFloatingText("+ЭНЕРГИЯ", laneToNormX(entity.lane.toFloat()), entity.yNorm - 0.04f, Color(0xFF24E5FF))
            }

            EntityKind.SHIELD_PICKUP -> {
                shieldActive = true
                pendingEvents.add(GameEvent.POWER_UP)
                spawnSparks(laneToNormX(entity.lane.toFloat()), entity.yNorm, 14, Color(0xFF22E58B))
                addFloatingText("ЩИТ ФАЗЫ!", playerX, PLAYER_Y - 0.09f, Color(0xFF22E58B))
            }

            EntityKind.MAGNET_PICKUP -> {
                magnetTimer = 6.5f
                pendingEvents.add(GameEvent.POWER_UP)
                spawnSparks(laneToNormX(entity.lane.toFloat()), entity.yNorm, 14, Color(0xFFFF9F1C))
                addFloatingText("МАГНИТ!", playerX, PLAYER_Y - 0.09f, Color(0xFFFF9F1C))
            }

            EntityKind.BARRIER, EntityKind.DARK_RIFT -> {
                if (isBoosting) {
                    val bonus = max(12, (20 * progress.effectiveCoinMultiplier).toInt())
                    coinsEarned += bonus
                    screenShake = max(screenShake, 0.25f)
                    pendingEvents.add(GameEvent.BARRIER_SHATTER)
                    spawnSparks(laneToNormX(entity.lane.toFloat()), entity.yNorm, 16, Color(0xFF24E5FF))
                    addFloatingText("ПРОБИТО +$bonus$", laneToNormX(entity.lane.toFloat()), entity.yNorm - 0.04f, Color(0xFF24E5FF))
                } else if (shieldActive) {
                    shieldActive = false
                    screenShake = max(screenShake, 0.35f)
                    pendingEvents.add(GameEvent.SHIELD_BREAK)
                    spawnSparks(playerX, PLAYER_Y, 18, Color(0xFF22E58B))
                    addFloatingText("ЩИТ СПАС!", playerX, PLAYER_Y - 0.09f, Color(0xFF22E58B))
                } else {
                    val basePenalty = if (entity.kind == EntityKind.DARK_RIFT) 17.5f else 11.5f
                    val actualPenalty = basePenalty * (1f - progress.effectiveStumbleReduction)
                    blackFlashGapMeters = max(0f, blackFlashGapMeters - actualPenalty)
                    stumbleTimer = 0.65f
                    comboCount = 1
                    comboTimer = 0f
                    screenShake = 0.72f
                    hitFlashAlpha = 0.65f
                    pendingEvents.add(GameEvent.STUMBLE)
                    spawnSparks(playerX, PLAYER_Y, 20, Color(0xFFFF1744))
                    addFloatingText(
                        if (entity.kind == EntityKind.DARK_RIFT) "РАЗЛОМ!" else "УДАР!",
                        playerX,
                        PLAYER_Y - 0.08f,
                        Color(0xFFFF4D6D)
                    )
                }
            }
        }
    }

    private fun spawnWave() {
        val lanes = listOf(0, 1, 2).shuffled(random)
        val doubleObstacleChance = (0.28f + elapsedSeconds / 95f).coerceAtMost(0.68f)
        val obstacleCount = if (random.nextFloat() < doubleObstacleChance) 2 else 1

        val safeLane = lanes.first()
        val obstacleLanes = lanes.drop(1).take(obstacleCount)

        for (lane in obstacleLanes) {
            val isRift = elapsedSeconds > 10f && random.nextFloat() < 0.34f
            entities.add(
                TrackEntity(
                    id = nextEntityId++,
                    lane = lane,
                    yNorm = -0.06f,
                    kind = if (isRift) EntityKind.DARK_RIFT else EntityKind.BARRIER
                )
            )
        }

        // Tempting coin line in safe lane!
        val coinRoll = random.nextFloat()
        if (coinRoll < 0.78f) {
            val coinCount = random.nextInt(2, 4)
            for (i in 0 until coinCount) {
                entities.add(
                    TrackEntity(
                        id = nextEntityId++,
                        lane = safeLane,
                        yNorm = -0.04f - i * 0.068f,
                        kind = EntityKind.COIN
                    )
                )
            }
        }

        // Bonus pickups in open lane
        val pickupRoll = random.nextFloat()
        when {
            pickupRoll < 0.14f -> entities.add(
                TrackEntity(nextEntityId++, safeLane, -0.22f, EntityKind.ENERGY_SHARD)
            )
            pickupRoll < 0.20f && !shieldActive -> entities.add(
                TrackEntity(nextEntityId++, safeLane, -0.22f, EntityKind.SHIELD_PICKUP)
            )
            pickupRoll < 0.26f && !isMagnetActive -> entities.add(
                TrackEntity(nextEntityId++, safeLane, -0.22f, EntityKind.MAGNET_PICKUP)
            )
        }
    }

    private fun spawnSparks(xNorm: Float, yNorm: Float, count: Int, color: Color) {
        repeat(count) {
            val angle = random.nextFloat() * Math.PI.toFloat() * 2f
            val speed = 0.08f + random.nextFloat() * 0.28f
            particles.add(
                SparkParticle(
                    xNorm = xNorm,
                    yNorm = yNorm,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    life = 0.25f + random.nextFloat() * 0.22f,
                    maxLife = 0.45f,
                    color = color,
                    radiusDp = 2.4f + random.nextFloat() * 3.0f
                )
            )
        }
    }

    private fun addFloatingText(text: String, xNorm: Float, yNorm: Float, color: Color) {
        floatingTexts.add(
            FloatingText(
                id = nextTextId++,
                text = text,
                xNorm = xNorm.coerceIn(0.18f, 0.82f),
                yNorm = yNorm,
                life = 0.72f,
                maxLife = 0.72f,
                color = color
            )
        )
    }

    private fun laneToNormX(lane: Float): Float = 0.22f + lane * 0.28f
}
