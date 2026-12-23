package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RunRecordEntity
import com.example.data.model.PlayerProgressState
import com.example.data.model.SpeedsterCatalog
import com.example.ui.components.BlackFlashMiniBadge
import com.example.ui.components.CoinBalanceChip
import com.example.ui.components.SpeedsterAvatar
import com.example.ui.components.formatNumberWithSpaces
import com.example.ui.theme.BlackFlashRed
import com.example.ui.theme.FlashCrimson
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    progress: PlayerProgressState,
    recentRuns: List<RunRecordEntity>,
    onStartRun: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenRoster: () -> Unit,
    onOpenUpgrades: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSpeedster = progress.selectedSpeedster
    val pulseAnim = rememberInfiniteTransition(label = "cta_pulse")
    val ctaScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.028f,
        animationSpec = infiniteRepeatable(
            animation = tween(950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cta_scale"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightVoid),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dramatic Hero Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_speedforce),
                    contentDescription = "Спидфорс",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99090C16),
                                    Color(0x44090C16),
                                    MidnightVoid
                                )
                            )
                        )
                )

                // Top Utility Row (Coins, Sound, Records)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinBalanceChip(coins = progress.coins)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = SlateCard.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                        ) {
                            IconButton(
                                onClick = onOpenRecords,
                                modifier = Modifier.testTag("records_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = "История забегов",
                                    tint = TextPrimary
                                )
                            }
                        }
                        Surface(
                            color = SlateCard.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                        ) {
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier.testTag("sound_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = "Звук",
                                    tint = if (progress.soundEnabled) SpeedGold else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Game Title Overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "СПИДФОРС",
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Оторвись от Чёрного Флэша любой ценой",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SpeedGold
                    )
                }
            }
        }

        // Active Speedster Card
        item {
            Card(
                onClick = onOpenRoster,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("active_speedster_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                border = BorderStroke(1.5.dp, activeSpeedster.lightningColor.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SpeedsterAvatar(speedster = activeSpeedster, size = 78.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "АКТИВНЫЙ ГЕРОЙ",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeSpeedster.lightningColor
                        )
                        Text(
                            text = activeSpeedster.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = activeSpeedster.passivePerk,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "${progress.effectiveTopSpeedKmh} км/ч",
                                style = MaterialTheme.typography.labelLarge,
                                color = SpeedCyan
                            )
                            Text(
                                text = "×${"%.2f".format(progress.effectiveCoinMultiplier)} монет",
                                style = MaterialTheme.typography.labelMedium,
                                color = SpeedGold
                            )
                        }
                    }
                }
            }
        }

        // Massive Primary Play Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = onStartRun,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .scale(ctaScale)
                        .testTag("start_run_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FlashCrimson,
                        contentColor = TextPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "БЕЖАТЬ!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        // Quick Stats Trio
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickStatCard(
                    label = "РЕКОРД",
                    value = "${formatNumberWithSpaces(progress.bestDistanceMeters)} м",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = SpeedGold,
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    label = "ПИК СКОР.",
                    value = "${progress.bestSpeedKmh}",
                    icon = Icons.Rounded.Speed,
                    accent = SpeedCyan,
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    label = "ГЕРОИ",
                    value = "${progress.unlockedSpeedsterIds.size}/${SpeedsterCatalog.all.size}",
                    icon = Icons.Rounded.Bolt,
                    accent = FlashCrimson,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Black Flash Threat Intel Card
        item {
            Card(
                onClick = onOpenUpgrades,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCardElevated),
                border = BorderStroke(1.dp, BlackFlashRed.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BlackFlashMiniBadge()
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Чёрный Флэш набирает ход",
                            style = MaterialTheme.typography.titleMedium,
                            color = BlackFlashRed
                        )
                        Text(
                            text = "Свайпай влево/вправо, собирай монеты и заряжай Спидбуст. Прокачивай скорость!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Recent Run Mini Preview
        if (recentRuns.isNotEmpty()) {
            item {
                val latest = recentRuns.first()
                val hero = SpeedsterCatalog.byId(latest.speedsterId)
                Card(
                    onClick = onOpenRecords,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ПОСЛЕДНИЙ ЗАБЕГ • ${hero.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${latest.distanceMeters} м  •  ${latest.maxSpeedKmh} км/ч",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "+${latest.coinsEarned} $",
                            style = MaterialTheme.typography.titleLarge,
                            color = SpeedGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SlateCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
