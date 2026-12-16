package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ai.StoryVisualTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders rich 60fps subject-themed Canvas animations for each AI Storyboard scene.
 */
@Composable
fun StorySceneCanvas(
    theme: StoryVisualTheme,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "story_canvas_$theme")
    val phaseRaw by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "story_phase"
    )
    val pulseRaw by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "story_pulse"
    )
    val phase = if (isPlaying) phaseRaw else 0.25f
    val pulse = if (isPlaying) pulseRaw else 0.5f

    Canvas(modifier = modifier.fillMaxSize()) {
        when (theme) {
            StoryVisualTheme.FRACTIONS_PIZZA -> drawFractionsPizza(phase, pulse)
            StoryVisualTheme.SOLAR_SYSTEM -> drawSolarSystem(phase, pulse)
            StoryVisualTheme.WATER_CYCLE -> drawWaterCycle(phase, pulse)
            StoryVisualTheme.GEOMETRY_SHAPES -> drawGeometryShapes(phase, pulse)
            StoryVisualTheme.NUMBER_BLOCKS -> drawNumberBlocks(phase, pulse)
            StoryVisualTheme.HISTORY_CASTLE -> drawHistoryCastle(phase, pulse)
            StoryVisualTheme.NATURE_PLANT -> drawNaturePlant(phase, pulse)
            StoryVisualTheme.GRAMMAR_BOOK -> drawGrammarBook(phase, pulse)
            StoryVisualTheme.ENERGY_SPARK -> drawEnergySpark(phase, pulse)
        }
    }
}

private fun DrawScope.drawFractionsPizza(phase: Float, pulse: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
    )
    val center = Offset(size.width * 0.5f, size.height * 0.52f)
    val radius = size.minDimension * 0.34f

    drawCircle(color = Color(0xFFD97706), radius = radius + 8.dp.toPx(), center = center)
    drawCircle(color = Color(0xFFFDE68A), radius = radius, center = center)

    val litSlices = ((phase * 8f).toInt() % 6) + 1
    for (i in 0 until 6) {
        val startAngle = -90f + i * 60f
        val isHighlighted = i < litSlices
        val pullOut = if (isHighlighted && i == litSlices - 1) 8.dp.toPx() * pulse else 0f
        val midRad = Math.toRadians((startAngle + 30f).toDouble())
        val offset = Offset(
            (cos(midRad) * pullOut).toFloat(),
            (sin(midRad) * pullOut).toFloat()
        )
        drawArc(
            color = if (isHighlighted) Color(0xFFEF4444).copy(alpha = 0.78f) else Color(0xFFFCD34D),
            startAngle = startAngle + 2f,
            sweepAngle = 56f,
            useCenter = true,
            topLeft = Offset(center.x - radius + offset.x, center.y - radius + offset.y),
            size = Size(radius * 2f, radius * 2f)
        )
        drawCircle(
            color = Color(0xFFB91C1C),
            radius = 5.dp.toPx(),
            center = Offset(
                center.x + (cos(midRad) * radius * 0.58f).toFloat() + offset.x,
                center.y + (sin(midRad) * radius * 0.58f).toFloat() + offset.y
            )
        )
    }
}

private fun DrawScope.drawSolarSystem(phase: Float, pulse: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B)))
    )
    val c = Offset(size.width / 2f, size.height / 2f)
    for (i in 0 until 18) {
        val sx = size.width * (((i * 37) % 100) / 100f)
        val sy = size.height * (((i * 53) % 100) / 100f)
        drawCircle(
            color = Color.White.copy(alpha = 0.35f + 0.55f * ((i + pulse) % 1f)),
            radius = (1.5f + (i % 3)).dp.toPx(),
            center = Offset(sx, sy)
        )
    }
    drawCircle(color = Color(0xFFFBBF24).copy(alpha = 0.25f), radius = (26f + 6f * pulse).dp.toPx(), center = c)
    drawCircle(color = Color(0xFFF59E0B), radius = 21.dp.toPx(), center = c)

    val orbits = listOf(
        Triple(0.20f, Color(0xFF38BDF8), 1f),
        Triple(0.32f, Color(0xFFF97316), 1.6f),
        Triple(0.43f, Color(0xFFA78BFA), 2.3f)
    )
    orbits.forEachIndexed { idx, (rFrac, color, speed) ->
        val r = size.minDimension * rFrac
        drawCircle(color = Color.White.copy(alpha = 0.16f), radius = r, center = c, style = Stroke(1.2.dp.toPx()))
        val angle = (phase * 2.0 * PI * speed) + idx * 1.3
        val px = c.x + (cos(angle) * r).toFloat()
        val py = c.y + (sin(angle) * r).toFloat()
        drawCircle(color = color, radius = (7f + idx * 2f).dp.toPx(), center = Offset(px, py))
    }
}

private fun DrawScope.drawWaterCycle(phase: Float, pulse: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD)))
    )
    // Sun
    val sunCenter = Offset(size.width * 0.82f, size.height * 0.22f)
    drawCircle(color = Color(0xFFFDE047), radius = (20f + 4f * pulse).dp.toPx(), center = sunCenter)

    // Sea waves at bottom
    drawRect(
        color = Color(0xFF0284C7),
        topLeft = Offset(0f, size.height * 0.78f),
        size = Size(size.width, size.height * 0.22f)
    )

    // Rising vapor drops (left)
    for (i in 0 until 4) {
        val yProgress = (phase + i * 0.25f) % 1f
        val x = size.width * (0.68f + (i % 2) * 0.08f)
        val y = size.height * (0.74f - yProgress * 0.40f)
        drawCircle(
            color = Color.White.copy(alpha = (1f - yProgress) * 0.85f),
            radius = 5.dp.toPx(),
            center = Offset(x, y)
        )
    }

    // Fluffy cloud (left-center)
    val cloudX = size.width * 0.30f
    val cloudY = size.height * 0.28f
    drawCircle(Color.White, 22.dp.toPx(), Offset(cloudX - 18.dp.toPx(), cloudY + 4.dp.toPx()))
    drawCircle(Color.White, 27.dp.toPx(), Offset(cloudX, cloudY - 4.dp.toPx()))
    drawCircle(Color.White, 21.dp.toPx(), Offset(cloudX + 20.dp.toPx(), cloudY + 4.dp.toPx()))

    // Falling rain drops
    for (i in 0 until 6) {
        val dropYProg = (phase + i * 0.17f) % 1f
        val rx = cloudX - 24.dp.toPx() + i * 11.dp.toPx()
        val ry = cloudY + 24.dp.toPx() + dropYProg * (size.height * 0.45f)
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(rx, ry),
            end = Offset(rx - 2.dp.toPx(), ry + 11.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawGeometryShapes(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF))))
    val cy = size.height * 0.52f
    rotate(degrees = phase * 360f, pivot = Offset(size.width * 0.28f, cy)) {
        val s = 54.dp.toPx()
        drawRoundRect(
            color = Color(0xFF4F46E5),
            topLeft = Offset(size.width * 0.28f - s / 2f, cy - s / 2f),
            size = Size(s, s),
            cornerRadius = CornerRadius(10.dp.toPx())
        )
    }
    val triCenter = Offset(size.width * 0.55f, cy)
    val triR = (30f + 6f * pulse).dp.toPx()
    val triPath = Path().apply {
        moveTo(triCenter.x, triCenter.y - triR)
        lineTo(triCenter.x - triR * 0.9f, triCenter.y + triR * 0.8f)
        lineTo(triCenter.x + triR * 0.9f, triCenter.y + triR * 0.8f)
        close()
    }
    drawPath(triPath, color = Color(0xFFEC4899))
    drawCircle(
        color = Color(0xFF10B981),
        radius = (24f + 5f * (1f - pulse)).dp.toPx(),
        center = Offset(size.width * 0.80f, cy)
    )
}

private fun DrawScope.drawNumberBlocks(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5))))
    val cols = 5
    val rows = 3
    val block = 26.dp.toPx()
    val gap = 8.dp.toPx()
    val totalW = cols * block + (cols - 1) * gap
    val totalH = rows * block + (rows - 1) * gap
    val startX = (size.width - totalW) / 2f
    val startY = (size.height - totalH) / 2f
    val activeIdx = (phase * (cols * rows)).toInt() % (cols * rows)
    val palette = listOf(Color(0xFF10B981), Color(0xFF059669), Color(0xFF34D399))

    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val idx = r * cols + c
            val lift = if (idx == activeIdx) -6.dp.toPx() * pulse else 0f
            drawRoundRect(
                color = if (idx <= activeIdx) palette[r % palette.size] else Color(0xFFA7F3D0),
                topLeft = Offset(startX + c * (block + gap), startY + r * (block + gap) + lift),
                size = Size(block, block),
                cornerRadius = CornerRadius(7.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawHistoryCastle(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))))
    drawCircle(color = Color(0xFFF97316), radius = (22f + 4f * pulse).dp.toPx(), center = Offset(size.width * 0.8f, size.height * 0.25f))
    drawOval(
        color = Color(0xFF22C55E),
        topLeft = Offset(-40f, size.height * 0.72f),
        size = Size(size.width + 80f, size.height * 0.5f)
    )
    val cx = size.width * 0.5f
    val baseY = size.height * 0.76f
    drawRect(color = Color(0xFFB45309), topLeft = Offset(cx - 58.dp.toPx(), baseY - 56.dp.toPx()), size = Size(116.dp.toPx(), 56.dp.toPx()))
    drawRect(color = Color(0xFF92400E), topLeft = Offset(cx - 70.dp.toPx(), baseY - 76.dp.toPx()), size = Size(28.dp.toPx(), 76.dp.toPx()))
    drawRect(color = Color(0xFF92400E), topLeft = Offset(cx + 42.dp.toPx(), baseY - 76.dp.toPx()), size = Size(28.dp.toPx(), 76.dp.toPx()))
    drawRoundRect(
        color = Color(0xFF451A03),
        topLeft = Offset(cx - 14.dp.toPx(), baseY - 32.dp.toPx()),
        size = Size(28.dp.toPx(), 32.dp.toPx()),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
    )
    // Waving flag
    val poleX = cx
    val poleTop = baseY - 96.dp.toPx()
    drawLine(Color(0xFF451A03), Offset(poleX, baseY - 56.dp.toPx()), Offset(poleX, poleTop), strokeWidth = 3.dp.toPx())
    val wave = sin(phase * 2 * PI).toFloat() * 4.dp.toPx()
    val flagPath = Path().apply {
        moveTo(poleX, poleTop)
        lineTo(poleX + 26.dp.toPx(), poleTop + 7.dp.toPx() + wave)
        lineTo(poleX, poleTop + 15.dp.toPx())
        close()
    }
    drawPath(flagPath, color = Color(0xFFDC2626))
}

private fun DrawScope.drawNaturePlant(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFECFCCB), Color(0xFFBEF264))))
    val cx = size.width * 0.5f
    val groundY = size.height * 0.80f
    drawRect(color = Color(0xFF78350F), topLeft = Offset(0f, groundY), size = Size(size.width, size.height - groundY))
    val stemTop = groundY - (75.dp.toPx() * (0.45f + 0.55f * pulse))
    drawLine(Color(0xFF15803D), Offset(cx, groundY), Offset(cx, stemTop), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
    drawOval(Color(0xFF22C55E), Offset(cx - 32.dp.toPx(), stemTop + 20.dp.toPx()), Size(30.dp.toPx(), 16.dp.toPx()))
    drawOval(Color(0xFF22C55E), Offset(cx + 2.dp.toPx(), stemTop + 12.dp.toPx()), Size(30.dp.toPx(), 16.dp.toPx()))
    drawCircle(Color(0xFFF43F5E), radius = 16.dp.toPx(), center = Offset(cx, stemTop))
    drawCircle(Color(0xFFFACC15), radius = 7.dp.toPx(), center = Offset(cx, stemTop))
    for (i in 0 until 5) {
        val sx = size.width * (0.2f + i * 0.15f)
        val sy = size.height * (0.25f + ((phase + i * 0.2f) % 1f) * 0.35f)
        drawCircle(Color.White.copy(alpha = 0.7f), radius = 4.dp.toPx(), center = Offset(sx, sy))
    }
}

private fun DrawScope.drawGrammarBook(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFFFDF2F8), Color(0xFFFCE7F3))))
    val cx = size.width / 2f
    val cy = size.height * 0.58f
    drawRoundRect(
        color = Color(0xFFDB2777),
        topLeft = Offset(cx - 72.dp.toPx(), cy - 42.dp.toPx()),
        size = Size(144.dp.toPx(), 84.dp.toPx()),
        cornerRadius = CornerRadius(14.dp.toPx())
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - 64.dp.toPx(), cy - 36.dp.toPx()),
        size = Size(60.dp.toPx(), 72.dp.toPx()),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx + 4.dp.toPx(), cy - 36.dp.toPx()),
        size = Size(60.dp.toPx(), 72.dp.toPx()),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    for (i in 0 until 4) {
        val angle = phase * 2 * PI + i * 1.5
        val sx = cx + (cos(angle) * 62.dp.toPx()).toFloat()
        val sy = cy - 46.dp.toPx() + (sin(angle) * 14.dp.toPx()).toFloat()
        drawCircle(Color(0xFFF59E0B), radius = (4f + 2f * pulse).dp.toPx(), center = Offset(sx, sy))
    }
}

private fun DrawScope.drawEnergySpark(phase: Float, pulse: Float) {
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawCircle(
        color = Color(0xFFFACC15).copy(alpha = 0.25f + 0.25f * pulse),
        radius = (42f + 12f * pulse).dp.toPx(),
        center = Offset(cx, cy)
    )
    drawCircle(color = Color(0xFFFDE047), radius = 26.dp.toPx(), center = Offset(cx, cy))
    for (i in 0 until 8) {
        val a = phase * 2 * PI + i * (PI / 4.0)
        val r1 = 34.dp.toPx()
        val r2 = (48f + 10f * pulse).dp.toPx()
        drawLine(
            color = Color(0xFF38BDF8),
            start = Offset(cx + (cos(a) * r1).toFloat(), cy + (sin(a) * r1).toFloat()),
            end = Offset(cx + (cos(a) * r2).toFloat(), cy + (sin(a) * r2).toFloat()),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
