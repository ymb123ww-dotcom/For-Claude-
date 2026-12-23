package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.HelmetStyle
import com.example.data.model.Speedster
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SpeedGold

@Composable
fun CoinBalanceChip(
    coins: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = SlateCardElevated,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, SpeedGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Баланс монет",
                tint = SpeedGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatNumberWithSpaces(coins),
                style = MaterialTheme.typography.labelLarge,
                color = SpeedGold
            )
        }
    }
}

@Composable
fun SpeedsterAvatar(
    speedster: Speedster,
    size: Dp,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.24f),
        color = MidnightVoid,
        border = BorderStroke(
            width = 2.dp,
            color = if (isLocked) Color.White.copy(alpha = 0.16f) else speedster.lightningColor.copy(alpha = 0.85f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (speedster.hasCustomPortrait) {
                Image(
                    painter = painterResource(id = R.drawable.img_speedster_barry),
                    contentDescription = speedster.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (isLocked) 0.45f else 1f
                )
            } else {
                // Distinct stylized comic emblem for each unlockable speedster!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                speedster.suitPrimary.copy(alpha = if (isLocked) 0.4f else 0.92f),
                                speedster.accentGlow.copy(alpha = if (isLocked) 0.2f else 0.35f),
                                MidnightVoid
                            ),
                            center = Offset(w * 0.5f, h * 0.45f),
                            radius = w * 0.72f
                        )
                    )

                    // Diagonal dynamic speed slashes
                    drawLine(
                        color = speedster.lightningColor.copy(alpha = if (isLocked) 0.2f else 0.35f),
                        start = Offset(-w * 0.1f, h * 0.9f),
                        end = Offset(w * 1.1f, h * 0.12f),
                        strokeWidth = w * 0.08f
                    )

                    // Emblem shield circle
                    drawCircle(
                        color = if (speedster.helmetStyle == HelmetStyle.SHADOW_COWL) Color(0xFF0A0E17)
                        else Color.White.copy(alpha = if (isLocked) 0.35f else 0.95f),
                        radius = w * 0.27f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                    drawCircle(
                        color = speedster.suitSecondary.copy(alpha = if (isLocked) 0.4f else 1f),
                        radius = w * 0.27f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = w * 0.045f)
                    )

                    // Sharp iconic lightning crest inside circle
                    val bolt = Path().apply {
                        when (speedster.helmetStyle) {
                            HelmetStyle.BLADED_ARMOR -> {
                                // Dual-blade futuristic chevron lightning
                                moveTo(w * 0.58f, h * 0.24f)
                                lineTo(w * 0.36f, h * 0.52f)
                                lineTo(w * 0.52f, h * 0.52f)
                                lineTo(w * 0.42f, h * 0.78f)
                                lineTo(w * 0.65f, h * 0.47f)
                                lineTo(w * 0.50f, h * 0.47f)
                                close()
                            }
                            else -> {
                                moveTo(w * 0.56f, h * 0.25f)
                                lineTo(w * 0.38f, h * 0.53f)
                                lineTo(w * 0.51f, h * 0.53f)
                                lineTo(w * 0.44f, h * 0.76f)
                                lineTo(w * 0.64f, h * 0.46f)
                                lineTo(w * 0.51f, h * 0.46f)
                                close()
                            }
                        }
                    }
                    drawPath(
                        path = bolt,
                        color = if (isLocked) Color.LightGray else speedster.lightningColor
                    )
                    drawPath(
                        path = bolt,
                        color = speedster.suitPrimary.copy(alpha = 0.85f),
                        style = Stroke(width = w * 0.025f, join = StrokeJoin.Round, cap = StrokeCap.Round)
                    )

                    // Extra wing accents for Jay Garrick
                    if (speedster.helmetStyle == HelmetStyle.WINGED_STEEL) {
                        drawLine(
                            color = speedster.suitSecondary,
                            start = Offset(w * 0.14f, h * 0.5f),
                            end = Offset(w * 0.26f, h * 0.43f),
                            strokeWidth = w * 0.055f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = speedster.suitSecondary,
                            start = Offset(w * 0.86f, h * 0.5f),
                            end = Offset(w * 0.74f, h * 0.43f),
                            strokeWidth = w * 0.055f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x88080A12))
                )
            }
        }
    }
}

fun formatNumberWithSpaces(number: Int): String {
    val s = number.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in s.length - 1 downTo 0) {
        if (count > 0 && count % 3 == 0) sb.append(' ')
        sb.append(s[i])
        count++
    }
    return sb.reverse().toString()
}

@Composable
fun BlackFlashMiniBadge(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.img_black_flash),
        contentDescription = "Чёрный Флэш",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
    )
}
