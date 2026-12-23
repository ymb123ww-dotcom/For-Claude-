package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerProgressState
import com.example.data.model.Speedster
import com.example.data.model.SpeedsterCatalog
import com.example.ui.components.CoinBalanceChip
import com.example.ui.components.SpeedsterAvatar
import com.example.ui.components.formatNumberWithSpaces
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RosterScreen(
    progress: PlayerProgressState,
    onSelectSpeedster: (String) -> Unit,
    onBuySpeedster: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "СПИДСТЕРЫ",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Открыто: ${progress.unlockedSpeedsterIds.size} из ${SpeedsterCatalog.all.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                CoinBalanceChip(coins = progress.coins)
            }
        }

        items(SpeedsterCatalog.all, key = { it.id }) { speedster ->
            val unlocked = speedster.id in progress.unlockedSpeedsterIds
            val selected = speedster.id == progress.selectedSpeedsterId
            val canAfford = !unlocked && progress.coins >= speedster.price

            SpeedsterCard(
                speedster = speedster,
                unlocked = unlocked,
                selected = selected,
                canAfford = canAfford,
                onSelect = { onSelectSpeedster(speedster.id) },
                onBuy = { onBuySpeedster(speedster.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SpeedsterCard(
    speedster: Speedster,
    unlocked: Boolean,
    selected: Boolean,
    canAfford: Boolean,
    onSelect: () -> Unit,
    onBuy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.dp,
            color = when {
                selected -> speedster.lightningColor
                unlocked -> speedster.lightningColor.copy(alpha = 0.4f)
                canAfford -> SpeedGold.copy(alpha = 0.5f)
                else -> Color.White.copy(alpha = 0.1f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeedsterAvatar(
                    speedster = speedster,
                    size = 76.dp,
                    isLocked = !unlocked
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = speedster.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        if (selected) {
                            Surface(
                                color = speedster.lightningColor,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "ВЫБРАН",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MidnightVoid,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = speedster.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = speedster.lightningColor
                    )
                    Text(
                        text = speedster.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Stat Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatBar(
                    label = "Скорость",
                    valueText = "${speedster.baseSpeedKmh}",
                    progress = (speedster.baseSpeedKmh / 900f).coerceIn(0f, 1f),
                    color = SpeedCyan,
                    modifier = Modifier.weight(1f)
                )
                MiniStatBar(
                    label = "Монеты",
                    valueText = "×${"%.1f".format(speedster.coinMultiplier)}",
                    progress = (speedster.coinMultiplier / 2.6f).coerceIn(0f, 1f),
                    color = SpeedGold,
                    modifier = Modifier.weight(1f)
                )
                MiniStatBar(
                    label = "Буст",
                    valueText = "×${"%.2f".format(speedster.boostChargeRate)}",
                    progress = (speedster.boostChargeRate / 1.5f).coerceIn(0f, 1f),
                    color = SpeedEmerald,
                    modifier = Modifier.weight(1f)
                )
            }

            // Perk Chip + Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = speedster.lightningColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 10.dp)
                ) {
                    Text(
                        text = speedster.passivePerk,
                        style = MaterialTheme.typography.labelMedium,
                        color = speedster.lightningColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                when {
                    selected -> {
                        Surface(
                            color = SpeedEmerald.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SpeedEmerald.copy(alpha = 0.65f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = SpeedEmerald, modifier = Modifier.size(18.dp))
                                Text("АКТИВЕН", style = MaterialTheme.typography.labelLarge, color = SpeedEmerald)
                            }
                        }
                    }

                    unlocked -> {
                        OutlinedButton(
                            onClick = onSelect,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("select_speedster_${speedster.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, speedster.lightningColor)
                        ) {
                            Text("ВЫБРАТЬ", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }

                    else -> {
                        Button(
                            onClick = onBuy,
                            enabled = canAfford,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("buy_speedster_${speedster.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpeedGold,
                                contentColor = MidnightVoid,
                                disabledContainerColor = Color.White.copy(alpha = 0.08f),
                                disabledContentColor = TextSecondary
                            )
                        ) {
                            if (!canAfford) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "${formatNumberWithSpaces(speedster.price)} $",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = color)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.12f)
        )
    }
}
