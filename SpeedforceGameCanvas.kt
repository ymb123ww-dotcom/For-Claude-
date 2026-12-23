package com.example.ui.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.model.HelmetStyle
import com.example.data.model.Speedster
import com.example.game.EntityKind
import com.example.game.SpeedforceGameEngine
import com.example.game.TrackEntity
import com.example.ui.theme.BlackFlashRed
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SpeedCyan
import com.example.ui.theme.SpeedEmerald
import com.example.ui.theme.SpeedGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpeedforceGameCanvas(
    engine: SpeedforceGameEngine,
    frameTick: Long,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(8f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MidnightVoid)) {
        // Atmospheric generated city highway backdrop
        Image(
            painter = painterResource(id = R.drawable.img_city_track),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.62f
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Compose redraws on every simulation frame
            val tickPhase = (frameTick % 10000L).toFloat()
            val w = size.width
            val h = size.height

            val shakeAmp = engine.screenShake * 16f
            val shakeX = if (shakeAmp > 0.2f) sin(tickPhase * 1.9f) * shakeAmp else 0f
            val shakeY = if (shakeAmp > 0.2f) cos(tickPhase * 2.5f) * shakeAmp else 0f

            translate(left = shakeX, top = shakeY) {
                // Dark vignette gradient over backdrop for vivid neon foreground readability
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xBB090C16),
                            Color(0x660B1020),
                            Color(0x88080C17),
                            Color(0xDD07080F)
                        )
                    )
                )

                // Atmospheric storm flash
                if (engine.lightningFlashAlpha > 0.01f) {
                    drawRect(color = Color(0xFFFFD447).copy(alpha = engine.lightningFlashAlpha * 0.22f))
                }

                val horizonY = h * 0.16f
                val roadTopHalfW = w * 0.16f
                val roadBottomHalfW = w * 0.48f
                val centerX = w * 0.5f

                // Draw perspective asphalt highway surface
                drawRoadSurface(
                    centerX = centerX,
                    horizonY = horizonY,
                    height = h,
                    topHalfW = roadTopHalfW,
                    bottomHalfW = roadBottomHalfW,
                    scroll = engine.roadScroll,
                    isBoosting = engine.isBoosting,
                    trailColor = engine.speedster.lightningColor
                )

                // Dynamic rain / hyper-speed streaks on sides
                drawSpeedStreaks(
                    w = w,
                    h = h,
                    scroll = engine.roadScroll,
                    isBoosting = engine.isBoosting,
                    accent = if (engine.isBoosting) SpeedCyan else engine.speedster.lightningColor
                )

                // Helper mapping lane (-0.5..2.5) and yNorm (0..1) into perspective screen coordinates
                fun projectX(laneFloat: Float, yNorm: Float): Float {
                    val t = yNorm.coerceIn(-0.1f, 1.25f)
                    val eased = t * t * 0.52f + t * 0.48f
                    val halfW = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * eased
                    val laneOffset = (laneFloat - 1f) * 0.66f // -0.66, 0, +0.66
                    return centerX + laneOffset * halfW
                }

                fun projectY(yNorm: Float): Float {
                    val t = yNorm.coerceIn(-0.1f, 1.25f)
                    val eased = t * t * 0.42f + t * 0.58f
                    return horizonY + (h - horizonY) * eased
                }

                fun projectScale(yNorm: Float): Float {
                    val t = yNorm.coerceIn(0f, 1.2f)
                    return 0.34f + t * 0.86f
                }

                // Draw entities sorted back-to-front by yNorm
                val sortedEntities = engine.entities.sortedBy { it.yNorm }
                for (entity in sortedEntities) {
                    if (entity.collected) continue
                    val ex = projectX(entity.lane.toFloat(), entity.yNorm)
                    val ey = projectY(entity.yNorm)
                    val s = projectScale(entity.yNorm)
                    drawTrackEntity(
                        entity = entity,
                        cx = ex,
                        cy = ey,
                        scale = s,
                        elapsed = engine.elapsedSeconds
                    )
                }

                // Compute player screen coordinates
                val playerX = projectX(engine.playerLanePos, SpeedforceGameEngine.PLAYER_Y)
                val playerY = projectY(SpeedforceGameEngine.PLAYER_Y)

                // Draw lightning trail behind the speedster
                drawLightningTrail(
                    startX = playerX,
                    startY = playerY + 12f,
                    endY = h * 0.96f,
                    color = if (engine.isBoosting) SpeedCyan else engine.speedster.lightningColor,
                    secondaryColor = if (engine.isBoosting) SpeedGold else engine.speedster.accentGlow,
                    time = engine.elapsedSeconds,
                    intensity = if (engine.isBoosting) 1.5f else 1.0f
                )

                // Draw sparks & particles
                for (p in engine.particles) {
                    val px = w * p.xNorm
                    val py = projectY(p.yNorm)
                    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.radiusDp * density * (0.4f + alpha * 0.6f),
                        center = Offset(px, py)
                    )
                }

                // Draw active Speedster character
                drawSpeedsterRunner(
                    speedster = engine.speedster,
                    cx = playerX,
                    cy = playerY,
                    time = engine.elapsedSeconds,
                    lean = (engine.targetLane - engine.playerLanePos).coerceIn(-1f, 1f),
                    isBoosting = engine.isBoosting,
                    isStumbling = engine.stumbleTimer > 0f,
                    hasShield = engine.shieldActive,
                    hasMagnet = engine.isMagnetActive
                )

                // Draw Black Flash relentlessly chasing at bottom of screen
                val chaseNormY = (0.76f + (engine.blackFlashGapMeters / 54f) * 0.25f)
                    .coerceIn(0.75f, 1.04f)
                val bfTargetX = projectX(engine.playerLanePos, chaseNormY)
                val bfY = projectY(chaseNormY)
                drawBlackFlashPursuer(
                    cx = bfTargetX,
                    cy = bfY,
                    time = engine.elapsedSeconds,
                    dangerLevel = engine.dangerLevel
                )

                // Red danger pulse at screen edges when Black Flash is dangerously close!
                if (engine.dangerLevel > 0.22f) {
                    val pulse = (0.55f + 0.45f * sin(engine.elapsedSeconds * 10f))
                    val alpha = (engine.dangerLevel - 0.15f).coerceIn(0f, 0.7f) * 0.45f * pulse
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                BlackFlashRed.copy(alpha = alpha * 0.4f),
                                Color.Transparent,
                                Color.Transparent,
                                BlackFlashRed.copy(alpha = alpha * 1.15f)
                            )
                        )
                    )
                }

                // Collision hit flash
                if (engine.hitFlashAlpha > 0.01f) {
                    drawRect(color = BlackFlashRed.copy(alpha = engine.hitFlashAlpha * 0.35f))
                }

                // Floating score/event text popups
                for (ft in engine.floatingTexts) {
                    val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                    labelPaint.textSize = (18f + (1f - alpha) * 4f) * density
                    labelPaint.color = ft.color.copy(alpha = alpha).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        ft.text,
                        w * ft.xNorm,
                        projectY(ft.yNorm),
                        labelPaint
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRoadSurface(
    centerX: Float,
    horizonY: Float,
    height: Float,
    topHalfW: Float,
    bottomHalfW: Float,
    scroll: Float,
    isBoosting: Boolean,
    trailColor: Color
) {
    val roadPath = Path().apply {
        moveTo(centerX - topHalfW, horizonY)
        lineTo(centerX + topHalfW, horizonY)
        lineTo(centerX + bottomHalfW, height)
        lineTo(centerX - bottomHalfW, height)
        close()
    }

    drawPath(
        path = roadPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xD0111932),
                Color(0xE80C1226),
                Color(0xF5070A16)
            ),
            startY = horizonY,
            endY = height
        )
    )

    val edgeColor = if (isBoosting) SpeedCyan else trailColor
    // Glowing outer highway rails
    drawLine(
        color = edgeColor.copy(alpha = 0.85f),
        start = Offset(centerX - topHalfW, horizonY),
        end = Offset(centerX - bottomHalfW, height),
        strokeWidth = 4.5f
    )
    drawLine(
        color = edgeColor.copy(alpha = 0.85f),
        start = Offset(centerX + topHalfW, horizonY),
        end = Offset(centerX + bottomHalfW, height),
        strokeWidth = 4.5f
    )
    // Soft outer glow halo
    drawLine(
        color = edgeColor.copy(alpha = 0.25f),
        start = Offset(centerX - topHalfW, horizonY),
        end = Offset(centerX - bottomHalfW, height),
        strokeWidth = 18f
    )
    drawLine(
        color = edgeColor.copy(alpha = 0.25f),
        start = Offset(centerX + topHalfW, horizonY),
        end = Offset(centerX + bottomHalfW, height),
        strokeWidth = 18f
    )

    // Scrolling perspective lane markers & cross-grid ribs
    val segments = 10
    for (i in 0 until segments) {
        val raw = (i.toFloat() / segments + scroll) % 1f
        val eased = raw * raw * 0.56f + raw * 0.44f
        val y = horizonY + (height - horizonY) * eased
        val halfW = topHalfW + (bottomHalfW - topHalfW) * eased
        val strokeW = (1.5f + eased * 4.2f)

        // Subtle horizontal road speed rib
        drawLine(
            color = Color(0x2838BDF8).copy(alpha = 0.08f + eased * 0.14f),
            start = Offset(centerX - halfW, y),
            end = Offset(centerX + halfW, y),
            strokeWidth = 1.5f + eased * 2f
        )

        // Dashed lane divider segments (1/3 and 2/3 across highway)
        val rawEnd = (raw + 0.055f).coerceAtMost(1f)
        val easedEnd = rawEnd * rawEnd * 0.56f + rawEnd * 0.44f
        val yEnd = horizonY + (height - horizonY) * easedEnd
        val halfWEnd = topHalfW + (bottomHalfW - topHalfW) * easedEnd

        for (divider in listOf(-0.33f, 0.33f)) {
            drawLine(
                color = if (isBoosting) SpeedCyan.copy(alpha = 0.55f + eased * 0.35f)
                else Color(0xAAFFFFFF).copy(alpha = 0.25f + eased * 0.55f),
                start = Offset(centerX + divider * halfW, y),
                end = Offset(centerX + divider * halfWEnd, yEnd),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }

    // Horizon energy portal glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                edgeColor.copy(alpha = 0.55f),
                Color.Transparent
            ),
            center = Offset(centerX, horizonY),
            radius = topHalfW * 1.9f
        ),
        radius = topHalfW * 1.9f,
        center = Offset(centerX, horizonY)
    )
}

private fun DrawScope.drawSpeedStreaks(
    w: Float,
    h: Float,
    scroll: Float,
    isBoosting: Boolean,
    accent: Color
) {
    val count = if (isBoosting) 18 else 9
    for (i in 0 until count) {
        val seed = (i * 73 % 100) / 100f
        val isLeft = i % 2 == 0
        val x = if (isLeft) w * (0.02f + seed * 0.16f) else w * (0.82f + seed * 0.16f)
        val progress = (scroll * (1.2f + seed * 0.6f) + seed) % 1f
        val yStart = h * progress
        val len = h * (if (isBoosting) 0.16f else 0.08f)
        drawLine(
            color = accent.copy(alpha = (if (isBoosting) 0.48f else 0.22f) * (1f - progress * 0.4f)),
            start = Offset(x, yStart),
            end = Offset(x, yStart + len),
            strokeWidth = if (isBoosting) 3.5f else 2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTrackEntity(
    entity: TrackEntity,
    cx: Float,
    cy: Float,
    scale: Float,
    elapsed: Float
) {
    val baseSize = 36f * density * scale
    when (entity.kind) {
        EntityKind.COIN -> {
            val spin = (0.55f + 0.45f * kotlin.math.abs(sin(elapsed * 5.2f + entity.id)))
            val r = baseSize * 0.48f
            // Outer glow
            drawCircle(
                color = SpeedGold.copy(alpha = 0.28f),
                radius = r * 1.6f,
                center = Offset(cx, cy)
            )
            // Coin oval
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF3A1), SpeedGold, Color(0xFFD97706)),
                    startY = cy - r,
                    endY = cy + r
                ),
                topLeft = Offset(cx - r * spin, cy - r),
                size = Size(r * 2f * spin, r * 2f)
            )
            // Lightning bolt inside coin
            if (spin > 0.45f) {
                val bolt = Path().apply {
                    moveTo(cx + r * 0.12f * spin, cy - r * 0.55f)
                    lineTo(cx - r * 0.28f * spin, cy + r * 0.05f)
                    lineTo(cx + r * 0.06f * spin, cy + r * 0.05f)
                    lineTo(cx - r * 0.12f * spin, cy + r * 0.55f)
                    lineTo(cx + r * 0.30f * spin, cy - r * 0.08f)
                    lineTo(cx - r * 0.02f * spin, cy - r * 0.08f)
                    close()
                }
                drawPath(bolt, Color(0xFF78350F))
            }
        }

        EntityKind.ENERGY_SHARD -> {
            val pulse = 1f + 0.12f * sin(elapsed * 8f + entity.id)
            val r = baseSize * 0.52f * pulse
            drawCircle(color = SpeedCyan.copy(alpha = 0.32f), radius = r * 1.5f, center = Offset(cx, cy))
            val diamond = Path().apply {
                moveTo(cx, cy - r * 1.15f)
                lineTo(cx + r * 0.72f, cy)
                lineTo(cx, cy + r * 1.15f)
                lineTo(cx - r * 0.72f, cy)
                close()
            }
            drawPath(
                diamond,
                brush = Brush.verticalGradient(listOf(Color.White, SpeedCyan, Color(0xFF0284C7)))
            )
        }

        EntityKind.SHIELD_PICKUP -> {
            val r = baseSize * 0.56f
            drawCircle(color = SpeedEmerald.copy(alpha = 0.3f), radius = r * 1.5f, center = Offset(cx, cy))
            drawCircle(
                color = SpeedEmerald,
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 4f * scale)
            )
            val hex = Path().apply {
                moveTo(cx, cy - r * 0.65f)
                lineTo(cx + r * 0.56f, cy - r * 0.25f)
                lineTo(cx + r * 0.42f, cy + r * 0.55f)
                lineTo(cx, cy + r * 0.72f)
                lineTo(cx - r * 0.42f, cy + r * 0.55f)
                lineTo(cx - r * 0.56f, cy - r * 0.25f)
                close()
            }
            drawPath(hex, SpeedEmerald.copy(alpha = 0.75f))
        }

        EntityKind.MAGNET_PICKUP -> {
            val r = baseSize * 0.54f
            val amber = Color(0xFFFF9F1C)
            drawCircle(color = amber.copy(alpha = 0.32f), radius = r * 1.5f, center = Offset(cx, cy))
            drawArc(
                color = amber,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.68f, cy - r * 0.68f),
                size = Size(r * 1.36f, r * 1.36f),
                style = Stroke(width = 7f * scale, cap = StrokeCap.Round)
            )
            drawLine(
                color = Color.White,
                start = Offset(cx - r * 0.68f, cy),
                end = Offset(cx - r * 0.68f, cy + r * 0.42f),
                strokeWidth = 7f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(cx + r * 0.68f, cy),
                end = Offset(cx + r * 0.68f, cy + r * 0.42f),
                strokeWidth = 7f * scale,
                cap = StrokeCap.Round
            )
        }

        EntityKind.BARRIER -> {
            val w = baseSize * 1.72f
            val h = baseSize * 0.92f
            val top = cy - h * 0.72f
            // Ground shadow
            drawOval(
                color = Color(0xAA000000),
                topLeft = Offset(cx - w * 0.52f, cy + h * 0.1f),
                size = Size(w * 1.04f, h * 0.32f)
            )
            // Warning glow behind barrier
            drawRoundRect(
                color = Color(0xFFFF5500).copy(alpha = 0.25f),
                topLeft = Offset(cx - w * 0.56f, top - 6f),
                size = Size(w * 1.12f, h + 12f),
                cornerRadius = CornerRadius(12f * scale)
            )
            // Barrier body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFDC2626), Color(0xFF7F1D1D))
                ),
                topLeft = Offset(cx - w * 0.5f, top),
                size = Size(w, h * 0.78f),
                cornerRadius = CornerRadius(8f * scale)
            )
            // Bright hazard stripes
            val stripeCount = 4
            val stripeW = w / (stripeCount * 2f)
            for (s in 0 until stripeCount) {
                val sx = cx - w * 0.46f + s * stripeW * 2f
                val stripe = Path().apply {
                    moveTo(sx, top + h * 0.74f)
                    lineTo(sx + stripeW * 0.7f, top + 3f)
                    lineTo(sx + stripeW * 1.45f, top + 3f)
                    lineTo(sx + stripeW * 0.75f, top + h * 0.74f)
                    close()
                }
                drawPath(stripe, SpeedGold)
            }
            // Beacon lights
            val blink = (0.5f + 0.5f * sin(elapsed * 12f + entity.id))
            drawCircle(
                color = Color(0xFFFFEE58).copy(alpha = 0.6f + blink * 0.4f),
                radius = 5.5f * scale * density * 0.45f,
                center = Offset(cx - w * 0.36f, top - 2f)
            )
            drawCircle(
                color = Color(0xFFFFEE58).copy(alpha = 0.6f + blink * 0.4f),
                radius = 5.5f * scale * density * 0.45f,
                center = Offset(cx + w * 0.36f, top - 2f)
            )
        }

        EntityKind.DARK_RIFT -> {
            val rx = baseSize * 0.92f
            val ry = baseSize * 0.64f
            val pulse = 1f + 0.1f * sin(elapsed * 14f + entity.id)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF000000), BlackFlashRed.copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = rx * pulse
                ),
                topLeft = Offset(cx - rx * pulse, cy - ry * pulse),
                size = Size(rx * 2f * pulse, ry * 2f * pulse)
            )
            drawOval(
                color = Color(0xFF050509),
                topLeft = Offset(cx - rx * 0.68f, cy - ry * 0.46f),
                size = Size(rx * 1.36f, ry * 0.92f)
            )
            // Red jagged rift cracks
            val crack = Path().apply {
                moveTo(cx - rx * 0.72f, cy + ry * 0.15f)
                lineTo(cx - rx * 0.25f, cy - ry * 0.25f)
                lineTo(cx + rx * 0.15f, cy + ry * 0.18f)
                lineTo(cx + rx * 0.72f, cy - ry * 0.22f)
            }
            drawPath(crack, BlackFlashRed, style = Stroke(width = 3.5f * scale, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawLightningTrail(
    startX: Float,
    startY: Float,
    endY: Float,
    color: Color,
    secondaryColor: Color,
    time: Float,
    intensity: Float
) {
    val bolts = if (intensity > 1.2f) 4 else 3
    for (b in 0 until bolts) {
        val path = Path()
        val spread = (b - 1) * 16f * intensity
        path.moveTo(startX + spread * 0.45f, startY)
        val steps = 7
        for (s in 1..steps) {
            val frac = s.toFloat() / steps
            val jitter = sin(time * 28f + s * 3.7f + b * 2.1f) * 22f * frac * intensity
            val y = startY + (endY - startY) * frac
            val x = startX + spread * frac + jitter
            path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = secondaryColor.copy(alpha = 0.28f),
            style = Stroke(width = 14f * intensity, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = color.copy(alpha = 0.9f),
            style = Stroke(width = 3.6f * intensity, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawSpeedsterRunner(
    speedster: Speedster,
    cx: Float,
    cy: Float,
    time: Float,
    lean: Float,
    isBoosting: Boolean,
    isStumbling: Boolean,
    hasShield: Boolean,
    hasMagnet: Boolean
) {
    val s = density * 1.15f
    val stride = sin(time * (if (isBoosting) 30f else 21f))
    val bob = kotlin.math.abs(stride) * 5f * s

    translate(left = cx, top = cy - bob) {
        // Ground contact shadow
        drawOval(
            color = Color(0x99000000),
            topLeft = Offset(-24f * s, 16f * s + bob * 0.7f),
            size = Size(48f * s, 14f * s)
        )

        // Speedforce aura halo
        val auraColor = when {
            isBoosting -> SpeedCyan
            isStumbling -> BlackFlashRed
            else -> speedster.lightningColor
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = if (isBoosting) 0.55f else 0.34f), Color.Transparent),
                center = Offset(0f, -18f * s),
                radius = 48f * s
            ),
            radius = 48f * s,
            center = Offset(0f, -18f * s)
        )

        val leanShift = lean * 11f * s

        // Running legs (animated alternating stride!)
        val leftLegY = 14f * s + stride * 12f * s
        val rightLegY = 14f * s - stride * 12f * s
        drawLine(
            color = speedster.suitPrimary,
            start = Offset(-6f * s + leanShift * 0.3f, -4f * s),
            end = Offset(-13f * s, leftLegY),
            strokeWidth = 9.5f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = speedster.suitSecondary,
            start = Offset(-13f * s, leftLegY - 5f * s),
            end = Offset(-13f * s, leftLegY + 2f * s),
            strokeWidth = 9.5f * s,
            cap = StrokeCap.Round
        )

        drawLine(
            color = speedster.suitPrimary,
            start = Offset(6f * s + leanShift * 0.3f, -4f * s),
            end = Offset(13f * s, rightLegY),
            strokeWidth = 9.5f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = speedster.suitSecondary,
            start = Offset(13f * s, rightLegY - 5f * s),
            end = Offset(13f * s, rightLegY + 2f * s),
            strokeWidth = 9.5f * s,
            cap = StrokeCap.Round
        )

        // Pumping arms
        drawLine(
            color = speedster.suitPrimary,
            start = Offset(-12f * s + leanShift * 0.6f, -24f * s),
            end = Offset(-22f * s + leanShift * 0.4f, -12f * s - stride * 9f * s),
            strokeWidth = 7.5f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = speedster.suitPrimary,
            start = Offset(12f * s + leanShift * 0.6f, -24f * s),
            end = Offset(22f * s + leanShift * 0.4f, -12f * s + stride * 9f * s),
            strokeWidth = 7.5f * s,
            cap = StrokeCap.Round
        )

        // Torso
        val torsoPath = Path().apply {
            moveTo(-14f * s + leanShift * 0.7f, -29f * s)
            lineTo(14f * s + leanShift * 0.7f, -29f * s)
            lineTo(10f * s + leanShift * 0.25f, -3f * s)
            lineTo(-10f * s + leanShift * 0.25f, -3f * s)
            close()
        }
        drawPath(torsoPath, speedster.suitPrimary)
        drawPath(torsoPath, speedster.suitSecondary.copy(alpha = 0.75f), style = Stroke(width = 2.2f * s))

        // Glowing Speedster back-belt & lightning crest
        drawLine(
            color = speedster.suitSecondary,
            start = Offset(-11f * s + leanShift * 0.35f, -8f * s),
            end = Offset(11f * s + leanShift * 0.35f, -8f * s),
            strokeWidth = 3.5f * s
        )
        val backBolt = Path().apply {
            moveTo(leanShift * 0.6f + 2f * s, -24f * s)
            lineTo(leanShift * 0.6f - 5f * s, -15f * s)
            lineTo(leanShift * 0.6f + 1f * s, -15f * s)
            lineTo(leanShift * 0.6f - 2f * s, -10f * s)
        }
        drawPath(
            backBolt,
            color = speedster.lightningColor,
            style = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Head / Helmet with unique Speedster silhouette!
        val headX = leanShift * 0.9f
        val headY = -39f * s
        drawCircle(
            color = if (speedster.helmetStyle == HelmetStyle.WINGED_STEEL) Color(0xFF94A3B8) else speedster.suitPrimary,
            radius = 12f * s,
            center = Offset(headX, headY)
        )

        when (speedster.helmetStyle) {
            HelmetStyle.EAR_WINGS, HelmetStyle.OPEN_HAIR -> {
                // Iconic golden ear wings!
                val leftWing = Path().apply {
                    moveTo(headX - 11f * s, headY)
                    lineTo(headX - 20f * s, headY - 7f * s)
                    lineTo(headX - 13f * s, headY - 4f * s)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(headX + 11f * s, headY)
                    lineTo(headX + 20f * s, headY - 7f * s)
                    lineTo(headX + 13f * s, headY - 4f * s)
                    close()
                }
                drawPath(leftWing, speedster.suitSecondary)
                drawPath(rightWing, speedster.suitSecondary)
            }
            HelmetStyle.WINGED_STEEL -> {
                // Classic Jay Garrick wide steel brim + gold wings
                drawOval(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(headX - 16f * s, headY - 4f * s),
                    size = Size(32f * s, 9f * s)
                )
                drawCircle(color = speedster.suitSecondary, radius = 4f * s, center = Offset(headX - 15f * s, headY - 5f * s))
                drawCircle(color = speedster.suitSecondary, radius = 4f * s, center = Offset(headX + 15f * s, headY - 5f * s))
            }
            HelmetStyle.BLADED_ARMOR -> {
                // Savitar glowing chrome blades
                drawLine(SpeedCyan, Offset(headX - 12f * s, headY - 2f * s), Offset(headX - 21f * s, headY - 12f * s), 3.5f * s)
                drawLine(SpeedCyan, Offset(headX + 12f * s, headY - 2f * s), Offset(headX + 21f * s, headY - 12f * s), 3.5f * s)
                drawLine(SpeedCyan, Offset(headX, headY - 12f * s), Offset(headX, headY - 20f * s), 3.5f * s)
            }
            HelmetStyle.SHADOW_COWL -> {
                drawCircle(
                    color = speedster.lightningColor,
                    radius = 12f * s,
                    center = Offset(headX, headY),
                    style = Stroke(width = 2.4f * s)
                )
            }
            HelmetStyle.DOMINO_MASK -> {
                drawLine(speedster.suitSecondary, Offset(headX - 11f * s, headY - 3f * s), Offset(headX - 17f * s, headY - 9f * s), 3f * s)
                drawLine(speedster.suitSecondary, Offset(headX + 11f * s, headY - 3f * s), Offset(headX + 17f * s, headY - 9f * s), 3f * s)
            }
        }

        // Magnet spinning gold ring
        if (hasMagnet) {
            drawArc(
                color = Color(0xFFFF9F1C).copy(alpha = 0.72f),
                startAngle = (time * 160f) % 360f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(-36f * s, -48f * s),
                size = Size(72f * s, 72f * s),
                style = Stroke(width = 2.8f * s, cap = StrokeCap.Round)
            )
        }

        // Phase Shield protective energy bubble
        if (hasShield) {
            drawCircle(
                color = SpeedEmerald.copy(alpha = 0.16f),
                radius = 34f * s,
                center = Offset(leanShift * 0.4f, -18f * s)
            )
            drawCircle(
                color = SpeedEmerald.copy(alpha = 0.85f),
                radius = 34f * s,
                center = Offset(leanShift * 0.4f, -18f * s),
                style = Stroke(width = 3f * s)
            )
        }
    }
}

private fun DrawScope.drawBlackFlashPursuer(
    cx: Float,
    cy: Float,
    time: Float,
    dangerLevel: Float
) {
    val s = density * (1.28f + dangerLevel * 0.25f)
    val bob = sin(time * 24f) * 6f * s

    translate(left = cx, top = cy - bob) {
        // Sinister swirling smoke aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF050508),
                    BlackFlashRed.copy(alpha = 0.52f + dangerLevel * 0.3f),
                    Color.Transparent
                ),
                center = Offset(0f, -10f * s),
                radius = 66f * s
            ),
            radius = 66f * s,
            center = Offset(0f, -10f * s)
        )

        // Menacing spectral cloak silhouette
        val cloak = Path().apply {
            moveTo(-26f * s, 18f * s)
            lineTo(-18f * s, -28f * s)
            lineTo(0f, -44f * s)
            lineTo(18f * s, -28f * s)
            lineTo(26f * s, 18f * s)
            lineTo(12f * s, 4f * s)
            lineTo(0f, 22f * s)
            lineTo(-12f * s, 4f * s)
            close()
        }
        drawPath(cloak, Color(0xFF07070A))
        drawPath(cloak, BlackFlashRed.copy(alpha = 0.85f), style = Stroke(width = 2.5f * s))

        // Glowing hollow crimson reaper eyes!
        val eyePulse = 0.75f + 0.25f * sin(time * 18f)
        drawOval(
            color = BlackFlashRed.copy(alpha = eyePulse),
            topLeft = Offset(-9.5f * s, -30f * s),
            size = Size(6.5f * s, 4f * s)
        )
        drawOval(
            color = BlackFlashRed.copy(alpha = eyePulse),
            topLeft = Offset(3f * s, -30f * s),
            size = Size(6.5f * s, 4f * s)
        )
        drawCircle(Color.White.copy(alpha = eyePulse), 1.8f * s, Offset(-6f * s, -28f * s))
        drawCircle(Color.White.copy(alpha = eyePulse), 1.8f * s, Offset(6f * s, -28f * s))

        // Jagged crimson lightning whips reaching forward toward player!
        for (side in listOf(-1f, 1f)) {
            val arc = Path().apply {
                moveTo(side * 16f * s, -20f * s)
                lineTo(side * (28f + sin(time * 32f + side) * 8f) * s, -40f * s)
                lineTo(side * (14f + cos(time * 27f) * 6f) * s, -58f * s)
            }
            drawPath(
                arc,
                color = BlackFlashRed.copy(alpha = 0.9f),
                style = Stroke(width = 3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
