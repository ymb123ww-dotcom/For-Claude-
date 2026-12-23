package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Attractions
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlayerProgressState
import com.example.game.GameEvent
import com.example.game.GamePhase
import com.example.game.RunSummary
import com.example.game.SpeedforceGameEngine
import com.example.ui.game.SpeedforceGameCanvas
import com.example.ui.theme.BlackFlashRed
import com.example.ui.theme.FlashCrimson
import com.example.ui.theme.HudGlass
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.SoundEffects
import kotlin.math.abs

@Composable
fun GameScreen(
    progress: PlayerProgressState,
    soundEffects: SoundEffects,
    onRunFinished: (RunSummary, (Boolean) -> Unit) -> Unit,
    onExitToHome: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenRoster: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var runKey by remember { mutableLongStateOf(0L) }
    val engine = remember(runKey) { SpeedforceGameEngine(progress = progress) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var savedThisRun by remember(runKey) { mutableStateOf(false) }
    var wasNewRecord by remember(runKey) { mutableStateOf(false) }

    // Intercept system back button cleanly
    BackHandler {
        when (engine.phase) {
            GamePhase.RUNNING -> {
                engine.pause()
                frameTick++
            }
            GamePhase.PAUSED -> onExitToHome()
            GamePhase.CAUGHT -> onExitToHome()
        }
    }

    // 60 FPS frame simulation loop
    LaunchedEffect(runKey) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    engine.update(dt)
                    val events = engine.consumeEvents()
                    for (event in events) {
                        when (event) {
                            GameEvent.COIN -> soundEffects.playCoin(progress.soundEnabled)
                            GameEvent.LANE_SHIFT -> {
                                soundEffects.playLaneShift(progress.soundEnabled)
                                if (progress.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            GameEvent.BOOST_START -> {
                                soundEffects.playBoost(progress.soundEnabled)
                                if (progress.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                            GameEvent.POWER_UP, GameEvent.BARRIER_SHATTER -> {
                                soundEffects.playPowerUp(progress.soundEnabled)
                                if (progress.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            GameEvent.STUMBLE, GameEvent.SHIELD_BREAK -> {
                                soundEffects.playStumble(progress.soundEnabled)
                                if (progress.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                            GameEvent.CAUGHT -> {
                                soundEffects.playCaught(progress.soundEnabled)
                                if (progress.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                if (!savedThisRun) {
                                    savedThisRun = true
                                    onRunFinished(engine.buildSummary()) { newRec ->
                                        wasNewRecord = newRec
                                    }
                                }
                            }
                        }
                    }
                    frameTick++
                }
                lastNanos = nanos
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVoid)
            .pointerInput(runKey) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        if (abs(dragAccum) > 52f) {
                            engine.shiftLane(if (dragAccum > 0f) 1 else -1)
                            dragAccum = 0f
                        }
                    }
                )
            }
    ) {
        // Full-bleed live runner canvas
        SpeedforceGameCanvas(
            engine = engine,
            frameTick = frameTick,
            modifier = Modifier.fillMaxSize()
        )

        // TOP HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Coins earned this run
                Surface(
                    color = HudGlass,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SpeedGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "Монеты",
                            tint = SpeedGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${engine.coinsEarned}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SpeedGold
                        )
                    }
                }

                // Distance & Speed Center Chip
                Surface(
                    color = HudGlass,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, engine.speedster.lightningColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${engine.distanceMeters.toInt()} м",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${engine.currentSpeedKmh.toInt()} км/ч",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (engine.isBoosting) SpeedCyan else engine.speedster.lightningColor
                        )
                    }
                }

                // Pause Button (48dp touch target!)
                Surface(
                    color = HudGlass,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    IconButton(
                        onClick = {
                            engine.togglePause()
                            frameTick++
                        },
                        modifier = Modifier.testTag("pause_game_button")
                    ) {
                        Icon(
                            imageVector = if (engine.phase == GamePhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = "Пауза",
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Black Flash Threat Distance Gauge
            Surface(
                color = HudGlass,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (engine.dangerLevel > 0.45f) BlackFlashRed else Color.White.copy(alpha = 0.14f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (engine.dangerLevel > 0.4f) BlackFlashRed else TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Чёрный Флэш: ${engine.blackFlashGapMeters.toInt()} м",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (engine.dangerLevel > 0.45f) BlackFlashRed else TextPrimary
                            )
                        }
                        if (engine.comboCount >= 2) {
                            Text(
                                text = "КОМБО ×${engine.comboCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SpeedGold
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (engine.blackFlashGapMeters / SpeedforceGameEngine.MAX_BLACK_FLASH_GAP).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = when {
                            engine.dangerLevel > 0.6f -> BlackFlashRed
                            engine.dangerLevel > 0.3f -> SpeedGold
                            else -> SpeedEmerald
                        },
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                }
            }

            // Active status pills (Shield / Magnet / Boost)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (engine.shieldActive) {
                    ActivePill("Щит", SpeedEmerald, Icons.Rounded.Shield)
                }
                if (engine.isMagnetActive) {
                    ActivePill("Магнит ${engine.magnetTimer.toInt()}с", Color(0xFFFF9F1C), Icons.Rounded.Attractions)
                }
                if (engine.isBoosting) {
                    ActivePill("Фаза ${"%.1f".format(engine.boostTimer)}с", SpeedCyan, Icons.Rounded.Bolt)
                }
            }
        }

        // BOTTOM CONTROLS DOCK (Thumb-friendly for both touch & emulator mouse!)
        if (engine.phase == GamePhase.RUNNING) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Lane Button
                Surface(
                    onClick = { engine.shiftLane(-1) },
                    color = HudGlass,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(width = 76.dp, height = 58.dp)
                        .testTag("lane_left_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Влево",
                            tint = TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Central Speedboost Charge Trigger
                val boostReady = engine.canActivateBoost
                Surface(
                    onClick = { engine.activateBoost() },
                    color = when {
                        engine.isBoosting -> SpeedCyan.copy(alpha = 0.25f)
                        boostReady -> SpeedCyan
                        else -> HudGlass
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        width = if (boostReady) 2.dp else 1.2.dp,
                        color = if (boostReady || engine.isBoosting) SpeedCyan else Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .height(58.dp)
                        .testTag("boost_button")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Спидбуст",
                                tint = if (boostReady) MidnightVoid else SpeedCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when {
                                    engine.isBoosting -> "ФАЗА АКТИВНА"
                                    boostReady -> "СПИДБУСТ!"
                                    else -> "ЗАРЯД ${(engine.boostCharge * 100).toInt()}%"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (boostReady) MidnightVoid else TextPrimary
                            )
                        }
                        if (!boostReady && !engine.isBoosting) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { engine.boostCharge },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = SpeedCyan,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                        }
                    }
                }

                // Right Lane Button
                Surface(
                    onClick = { engine.shiftLane(1) },
                    color = HudGlass,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(width = 76.dp, height = 58.dp)
                        .testTag("lane_right_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Вправо",
                            tint = TextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }

        // PAUSE OVERLAY
        AnimatedVisibility(
            visible = engine.phase == GamePhase.PAUSED,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB060810)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.5.dp, SpeedGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "ПАУЗА",
                            style = MaterialTheme.typography.headlineLarge,
                            color = SpeedGold
                        )
                        Text(
                            text = "${engine.distanceMeters.toInt()} м  •  +${engine.coinsEarned} $",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = {
                                engine.resume()
                                frameTick++
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("resume_game_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = FlashCrimson)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ПРОДОЛЖИТЬ", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onExitToHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exit_game_button"),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text("В ГЛАВНОЕ МЕНЮ", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // GAME OVER / CAUGHT BY BLACK FLASH OVERLAY
        AnimatedVisibility(
            visible = engine.phase == GamePhase.CAUGHT,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut()
        ) {
            val summary = engine.buildSummary()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC060509)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(2.dp, BlackFlashRed.copy(alpha = 0.75f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(138.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_black_flash),
                                contentDescription = "Чёрный Флэш",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x33000000), SlateCard)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (wasNewRecord) {
                                    Surface(
                                        color = SpeedGold,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Text(
                                            text = "НОВЫЙ РЕКОРД!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MidnightVoid,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "ЧЁРНЫЙ ФЛЭШ ДОГНАЛ",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BlackFlashRed,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ResultStatBox(
                                    label = "ДИСТАНЦИЯ",
                                    value = "${summary.distanceMeters} м",
                                    accent = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                ResultStatBox(
                                    label = "ЗАРАБОТАНО",
                                    value = "+${summary.coinsEarned} $",
                                    accent = SpeedGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ResultStatBox(
                                    label = "МАКС. СКОРОСТЬ",
                                    value = "${summary.maxSpeedKmh} км/ч",
                                    accent = SpeedCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                ResultStatBox(
                                    label = "ЛУЧШ. КОМБО",
                                    value = "×${summary.bestCombo}",
                                    accent = SpeedEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = { runKey++ },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("play_again_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = FlashCrimson),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("БЕЖАТЬ ЕЩЁ РАЗ", style = MaterialTheme.typography.labelLarge)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenUpgrades,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("results_upgrades_button"),
                                    border = BorderStroke(1.dp, SpeedGold.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = SpeedGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ПРОКАЧКА", style = MaterialTheme.typography.labelMedium, color = SpeedGold)
                                }
                                OutlinedButton(
                                    onClick = onOpenRoster,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("results_roster_button"),
                                    border = BorderStroke(1.dp, SpeedCyan.copy(alpha = 0.6f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = SpeedCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ГЕРОИ", style = MaterialTheme.typography.labelMedium, color = SpeedCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivePill(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        color = HudGlass,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

@Composable
private fun ResultStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MidnightVoid.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}
