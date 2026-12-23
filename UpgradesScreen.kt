package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerProgressState
import com.example.data.model.UpgradeType
import com.example.ui.components.CoinBalanceChip
import com.example.ui.components.formatNumberWithSpaces
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun UpgradesScreen(
    progress: PlayerProgressState,
    onBuyUpgrade: (UpgradeType) -> Unit,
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
                        text = "ЛАБОРАТОРИЯ",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Усиления действуют для всех спидстеров",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                CoinBalanceChip(coins = progress.coins)
            }
        }

        // Current Speed Power Highlight Card
        item {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SpeedCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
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
                            text = "ТЕКУЩАЯ СКОРОСТЬ (${progress.selectedSpeedster.name})",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpeedCyan
                        )
                        Text(
                            text = "${progress.effectiveTopSpeedKmh} км/ч",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ДОХОД МОНЕТ",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpeedGold
                        )
                        Text(
                            text = "×${"%.2f".format(progress.effectiveCoinMultiplier)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SpeedGold
                        )
                    }
                }
            }
        }

        items(UpgradeType.entries) { type ->
            val currentLevel = progress.levelOf(type)
            val isMax = currentLevel >= type.maxLevel
            val cost = type.costForNextLevel(currentLevel)
            val canAfford = !isMax && progress.coins >= cost
            UpgradeCard(
                type = type,
                currentLevel = currentLevel,
                cost = cost,
                isMax = isMax,
                canAfford = canAfford,
                onBuy = { onBuyUpgrade(type) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun UpgradeCard(
    type: UpgradeType,
    currentLevel: Int,
    cost: Int,
    isMax: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val icon: ImageVector = when (type) {
        UpgradeType.SPEED -> Icons.Rounded.Speed
        UpgradeType.COIN_VALUE -> Icons.Rounded.MonetizationOn
        UpgradeType.BOOST_POWER -> Icons.Rounded.Bolt
        UpgradeType.PHASE_ARMOR -> Icons.Rounded.Shield
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (canAfford) type.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = type.accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = type.title,
                            tint = type.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = type.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Ур. $currentLevel/${type.maxLevel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = type.accent
                        )
                    }
                    Text(
                        text = type.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Segmented Level Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (i in 1..type.maxLevel) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (i <= currentLevel) type.accent
                                else Color.White.copy(alpha = 0.12f)
                            )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "БОНУС: ${type.statSummary(currentLevel)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    if (!isMax) {
                        Text(
                            text = "След. уровень: ${type.nextStatDelta(currentLevel)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = type.accent
                        )
                    }
                }

                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("upgrade_buy_${type.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = type.accent,
                        contentColor = MidnightVoid,
                        disabledContainerColor = Color.White.copy(alpha = 0.08f),
                        disabledContentColor = TextSecondary
                    )
                ) {
                    Text(
                        text = if (isMax) "МАКС." else "${formatNumberWithSpaces(cost)} $",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
