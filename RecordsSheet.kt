package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.RunRecordEntity
import com.example.data.model.PlayerProgressState
import com.example.data.model.SpeedsterCatalog
import com.example.ui.components.formatNumberWithSpaces
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsBottomSheet(
    progress: PlayerProgressState,
    recentRuns: List<RunRecordEntity>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFormat = SimpleDateFormat("dd.MM • HH:mm", Locale.getDefault())

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "РЕКОРДЫ И ИСТОРИЯ",
                style = MaterialTheme.typography.headlineMedium,
                color = SpeedGold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CareerTile("ЗАБЕГОВ", "${progress.totalRuns}", TextPrimary, Modifier.weight(1f))
                CareerTile("ВСЕГО МЕТРОВ", formatNumberWithSpaces(progress.totalDistanceMeters.toInt()), SpeedCyan, Modifier.weight(1f))
                CareerTile("ЗАРАБОТАНО", "${formatNumberWithSpaces(progress.totalCoinsEarned.toInt())} $", SpeedGold, Modifier.weight(1f))
            }

            if (recentRuns.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MidnightVoid.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Здесь появятся ваши забеги. Нажмите «БЕЖАТЬ!» на главном экране.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentRuns, key = { it.id }) { run ->
                        val hero = SpeedsterCatalog.byId(run.speedsterId)
                        Surface(
                            color = MidnightVoid.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (run.wasNewRecord) SpeedGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = hero.name + if (run.wasNewRecord) " ★" else "",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (run.wasNewRecord) SpeedGold else TextPrimary
                                    )
                                    Text(
                                        text = "${dateFormat.format(Date(run.timestampMillis))}  •  ${run.maxSpeedKmh} км/ч",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${run.distanceMeters} м",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "+${run.coinsEarned} $",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SpeedGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CareerTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MidnightVoid.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
