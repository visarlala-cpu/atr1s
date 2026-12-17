package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class TestMaterial(
    val id: String,
    val label: String,
    val emoji: String,
    val isActiveProperty: Boolean,
    val explanation: String
)

@Composable
fun CircuitExperimentPane(soundManager: SoundManager) {
    val materials = remember {
        listOf(
            TestMaterial("copper", "Çelës Bakri", "🔑", true, "Bakri është përcjellës i shkëlqyer i rrymës elektrike!"),
            TestMaterial("nail", "Gozhdë Hekuri", "🔩", true, "Hekuri është metal dhe lejon kalimin e elektroneve."),
            TestMaterial("foil", "Letër Alumini", "🪙", true, "Alumini përcjell elektricitetin dhe ndez llambën."),
            TestMaterial("wood", "Vizore Druri", "📏", false, "Druri i thatë është izolator — rryma ndalet te vizorja."),
            TestMaterial("rubber", "Gomë Fshirëse", "🧽", false, "Goma është izolator dhe mbron nga rryma elektrike.")
        )
    }
    var switchClosed by remember { mutableStateOf(true) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val material = materials[selectedIdx]
    val bulbLit = switchClosed && material.isActiveProperty

    val infinite = rememberInfiniteTransition(label = "circuit_flow")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "electron_phase"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (bulbLit) 1f else 0f,
        animationSpec = tween(350),
        label = "bulb_glow"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "⚡ Qarku Elektrik",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (bulbLit) "Llamba NDIÇON! Qarku është i mbyllur." else "Llamba FIKET. Kontrollo çelësin ose materialin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (bulbLit) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (switchClosed) "ON" else "OFF",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (switchClosed) Color(0xFF15803D) else Color(0xFF64748B)
                    )
                    Switch(
                        checked = switchClosed,
                        onCheckedChange = {
                            switchClosed = it
                            if (it && material.isActiveProperty) soundManager.playCorrect() else soundManager.playTap()
                        },
                        modifier = Modifier.testTag("lab_circuit_switch")
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                drawRect(
                    brush = Brush.verticalGradient(
                        if (bulbLit) listOf(Color(0xFF0F172A), Color(0xFF1E293B)) else listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                    )
                )
                val left = size.width * 0.16f
                val right = size.width * 0.84f
                val top = size.height * 0.24f
                val bottom = size.height * 0.78f
                val wireColor = if (bulbLit) Color(0xFF38BDF8) else Color(0xFF64748B)

                // Wire loop
                drawLine(wireColor, Offset(left, top), Offset(size.width * 0.43f, top), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(wireColor, Offset(size.width * 0.57f, top), Offset(right, top), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(wireColor, Offset(right, top), Offset(right, bottom), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(wireColor, Offset(left, bottom), Offset(size.width * 0.38f, bottom), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(wireColor, Offset(size.width * 0.62f, bottom), Offset(right, bottom), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(wireColor, Offset(left, top), Offset(left, bottom), strokeWidth = 8f, cap = StrokeCap.Round)

                // Switch lever on top gap
                val switchStart = Offset(size.width * 0.43f, top)
                val switchEnd = if (switchClosed) {
                    Offset(size.width * 0.57f, top)
                } else {
                    Offset(size.width * 0.55f, top - 28f)
                }
                drawLine(Color(0xFFFBBF24), switchStart, switchEnd, strokeWidth = 9f, cap = StrokeCap.Round)
                drawCircle(Color.White, radius = 7f, center = switchStart)
                drawCircle(Color.White, radius = 7f, center = Offset(size.width * 0.57f, top))

                // Material block on bottom gap
                val matColor = if (material.isActiveProperty) Color(0xFF34D399) else Color(0xFFF87171)
                drawRoundRect(
                    color = matColor,
                    topLeft = Offset(size.width * 0.38f, bottom - 16f),
                    size = Size(size.width * 0.24f, 32f),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // Battery on left wire
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(left - 22f, size.height * 0.40f),
                    size = Size(44f, 52f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(left - 22f, size.height * 0.53f),
                    size = Size(44f, 26f),
                    cornerRadius = CornerRadius(8f, 8f)
                )

                // Animated electrons
                if (bulbLit) {
                    for (i in 0..7) {
                        val t = (phase + i / 8f) % 1f
                        val pos = when {
                            t < 0.3f -> Offset(left + (right - left) * (t / 0.3f), top)
                            t < 0.5f -> Offset(right, top + (bottom - top) * ((t - 0.3f) / 0.2f))
                            t < 0.8f -> Offset(right - (right - left) * ((t - 0.5f) / 0.3f), bottom)
                            else -> Offset(left, bottom - (bottom - top) * ((t - 0.8f) / 0.2f))
                        }
                        drawCircle(Color(0xFFFEF08A), radius = 6f, center = pos)
                    }
                }

                // Light bulb on right wire
                val bulbCenter = Offset(right, size.height * 0.50f)
                if (glowAlpha > 0.02f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFDE047).copy(alpha = 0.75f * glowAlpha),
                                Color.Transparent
                            ),
                            center = bulbCenter,
                            radius = 76f
                        ),
                        center = bulbCenter,
                        radius = 76f
                    )
                }
                drawCircle(
                    color = if (bulbLit) Color(0xFFFEF08A) else Color(0xFF475569),
                    radius = 24f,
                    center = bulbCenter
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = 24f,
                    center = bulbCenter,
                    style = Stroke(width = 3f)
                )
            }

            Text(
                text = "Zgjidh materialin për ta provuar në qark:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                materials.forEachIndexed { idx, mat ->
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = {
                            selectedIdx = idx
                            if (switchClosed && mat.isActiveProperty) soundManager.playCorrect() else soundManager.playTap()
                        },
                        label = { Text("${mat.emoji} ${mat.label}") },
                        modifier = Modifier.testTag("lab_circuit_mat_${mat.id}")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (material.isActiveProperty) Color(0xFFDCFCE7) else Color(0xFFFFE4E6),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${material.emoji} ${material.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
fun MagnetExperimentPane(soundManager: SoundManager) {
    val objects = remember {
        listOf(
            TestMaterial("screw", "Vidë Hekuri", "🔩", true, "Tërhiqet! Hekuri është metal magnetik."),
            TestMaterial("clip", "Kapëse Çeliku", "📎", true, "Tërhiqet! Çeliku përmban hekur dhe kapet nga magneti."),
            TestMaterial("pencil", "Laps Druri", "✏️", false, "Nuk tërhiqet! Druri dhe grafiti nuk janë magnetikë."),
            TestMaterial("bottle", "Shishe Plastike", "🧴", false, "Nuk tërhiqet! Plastika nuk reagon ndaj fushës magnetike."),
            TestMaterial("paper", "Fletë Letre", "📄", false, "Nuk tërhiqet! Letra nuk përmban metale magnetike.")
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val item = objects[selectedIdx]
    val pullProgress by animateFloatAsState(
        targetValue = if (item.isActiveProperty) 1f else 0.18f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "magnet_pull"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "🧲 Testi i Magnetizmit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Prek një objekt për ta afruar te magneti me pole N dhe S.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFEE2E2), Color(0xFFE0F2FE)))
                )
                val magnetRightX = size.width * 0.34f
                val cy = size.height * 0.5f

                // Magnetic field arcs when pulled
                if (item.isActiveProperty) {
                    for (r in 1..3) {
                        drawArc(
                            color = Color(0xFFEF4444).copy(alpha = 0.35f / r),
                            startAngle = -65f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(magnetRightX - 30f * r, cy - 34f * r),
                            size = Size(60f * r, 68f * r),
                            style = Stroke(width = 4f)
                        )
                    }
                }

                // U-Magnet
                val magnetPath = Path().apply {
                    moveTo(magnetRightX, cy - 42f)
                    lineTo(size.width * 0.16f, cy - 42f)
                    cubicTo(size.width * 0.06f, cy - 42f, size.width * 0.06f, cy + 42f, size.width * 0.16f, cy + 42f)
                    lineTo(magnetRightX, cy + 42f)
                }
                drawPath(
                    path = magnetPath,
                    color = Color(0xFFDC2626),
                    style = Stroke(width = 24f, cap = StrokeCap.Butt)
                )
                // Silver tips
                drawRect(Color(0xFFCBD5E1), topLeft = Offset(magnetRightX - 24f, cy - 54f), size = Size(26f, 24f))
                drawRect(Color(0xFFCBD5E1), topLeft = Offset(magnetRightX - 24f, cy + 30f), size = Size(26f, 24f))

                // Animated object moving toward magnet
                val startX = size.width * 0.80f
                val endX = magnetRightX + 34f
                val objX = startX - (startX - endX) * pullProgress
                drawCircle(
                    color = if (item.isActiveProperty) Color(0xFF2563EB) else Color(0xFF94A3B8),
                    radius = 28f,
                    center = Offset(objX, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 28f,
                    center = Offset(objX, cy),
                    style = Stroke(width = 4f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                objects.forEachIndexed { idx, obj ->
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = {
                            selectedIdx = idx
                            if (obj.isActiveProperty) soundManager.playCorrect() else soundManager.playTap()
                        },
                        label = { Text("${obj.emoji} ${obj.label}") },
                        modifier = Modifier.testTag("lab_magnet_item_${obj.id}")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (item.isActiveProperty) Color(0xFFDBEAFE) else Color(0xFFF1F5F9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${item.emoji} ${item.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

private data class WaterStateVisual(
    val label: String,
    val emoji: String,
    val color: Color,
    val description: String
)

@Composable
fun WaterStatesExperimentPane(soundManager: SoundManager) {
    var tempC by remember { mutableFloatStateOf(24f) }
    val roundedTemp = tempC.roundToInt()

    val visual = when {
        roundedTemp < 0 -> WaterStateVisual(
            "Gjendja e Ngurtë (Akull)",
            "🧊",
            Color(0xFF0284C7),
            "Nën 0°C molekulat lidhen fort në kristal të rregullt akulli."
        )
        roundedTemp < 100 -> WaterStateVisual(
            "Gjendja e Lëngët (Ujë)",
            "💧",
            Color(0xFF2563EB),
            "Nga 0°C deri në 99°C molekulat rrëshqasin lirshëm si ujë."
        )
        else -> WaterStateVisual(
            "Gjendja e Gaztë (Avull)",
            "♨️",
            Color(0xFF7C3AED),
            "Mbi 100°C uji vlon dhe molekulat shpërndahen shpejt si avull!"
        )
    }
    val stateLabel = visual.label
    val stateEmoji = visual.emoji
    val stateColor = visual.color
    val stateDesc = visual.description

    val infinite = rememberInfiniteTransition(label = "water_particles")
    val animTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "water_tick"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$stateEmoji $stateLabel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = stateColor
                    )
                    Text(
                        text = stateDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = stateColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${roundedTemp}°C",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = stateColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                val bgColors = when {
                    roundedTemp < 0 -> listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD))
                    roundedTemp < 100 -> listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD))
                    else -> listOf(Color(0xFFEDE9FE), Color(0xFFF3E8FF))
                }
                drawRect(Brush.verticalGradient(bgColors))

                val count = 15
                for (i in 0 until count) {
                    val col = i % 5
                    val row = i / 5
                    val baseX = size.width * (0.20f + col * 0.15f)
                    val baseY = size.height * (0.30f + row * 0.22f)

                    val offset = when {
                        roundedTemp < 0 -> Offset(
                            x = sin(animTick * 4f + i) * 2.5f,
                            y = cos(animTick * 4f + i) * 2.5f
                        )
                        roundedTemp < 100 -> Offset(
                            x = sin(animTick * 1.5f + i * 0.9f) * 18f,
                            y = cos(animTick * 1.5f + i * 0.7f) * 12f + size.height * 0.12f
                        )
                        else -> Offset(
                            x = sin(animTick * 2.5f + i * 1.3f) * 32f,
                            y = -((animTick / (2f * PI).toFloat() + i * 0.17f) % 1f) * size.height * 0.65f + size.height * 0.25f
                        )
                    }
                    drawCircle(
                        color = stateColor.copy(alpha = 0.85f),
                        radius = if (roundedTemp >= 100) 11f else 14f,
                        center = Offset(
                            x = (baseX + offset.x).coerceIn(20f, size.width - 20f),
                            y = (baseY + offset.y).coerceIn(20f, size.height - 20f)
                        )
                    )
                }
            }

            Slider(
                value = tempC,
                onValueChange = { tempC = it },
                valueRange = -15f..120f,
                modifier = Modifier.testTag("lab_water_temp_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-10f to "🧊 -10°C", 25f to "💧 25°C", 108f to "♨️ 108°C").forEach { (preset, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(tempC - preset) < 8f,
                        onClick = {
                            soundManager.playTap()
                            tempC = preset
                        },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun PhotosynthesisExperimentPane(soundManager: SoundManager) {
    var hasSun by remember { mutableStateOf(true) }
    var hasWater by remember { mutableStateOf(false) }
    var hasCo2 by remember { mutableStateOf(false) }

    val activeCount = listOf(hasSun, hasWater, hasCo2).count { it }
    val growthTarget = when (activeCount) {
        0 -> 0.22f
        1 -> 0.45f
        2 -> 0.70f
        else -> 1f
    }
    val growth by animateFloatAsState(
        targetValue = growthTarget,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "plant_growth"
    )
    val infinite = rememberInfiniteTransition(label = "o2_bubbles")
    val bubblePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "o2_phase"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "🌿 Laboratori i Fotosintezës",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (activeCount == 3) {
                    "Fantastike! Bima prodhon ushqim (sheqer) dhe çliron Oksigjen (O₂)!"
                } else {
                    "Aktivizo të 3 elementet e fotosintezës që lulja të çelë plotësisht ($activeCount/3)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (activeCount == 3) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                drawRect(
                    brush = Brush.verticalGradient(
                        if (hasSun) listOf(Color(0xFFBAE6FD), Color(0xFFE0F2FE)) else listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1))
                    )
                )
                // Soil
                drawRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(0f, size.height * 0.78f),
                    size = Size(size.width, size.height * 0.22f)
                )

                // Sun
                if (hasSun) {
                    drawCircle(Color(0xFFFDE047).copy(alpha = 0.4f), radius = 44f, center = Offset(size.width * 0.85f, size.height * 0.22f))
                    drawCircle(Color(0xFFFACC15), radius = 26f, center = Offset(size.width * 0.85f, size.height * 0.22f))
                }

                // Water droplets
                if (hasWater) {
                    for (d in 0..3) {
                        val dropY = size.height * (0.28f + ((bubblePhase + d * 0.25f) % 1f) * 0.45f)
                        drawCircle(Color(0xFF0EA5E9), radius = 6f, center = Offset(size.width * (0.18f + d * 0.05f), dropY))
                    }
                }

                // Plant stem & leaves
                val groundY = size.height * 0.78f
                val stemTopY = groundY - size.height * (0.18f + 0.42f * growth)
                val cx = size.width * 0.5f
                drawLine(
                    color = Color(0xFF16A34A),
                    start = Offset(cx, groundY),
                    end = Offset(cx, stemTopY),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
                // Leaves
                val leafRadius = 14f + 16f * growth
                drawOval(
                    color = Color(0xFF22C55E),
                    topLeft = Offset(cx - leafRadius * 2.1f, (groundY + stemTopY) * 0.5f),
                    size = Size(leafRadius * 2f, leafRadius)
                )
                drawOval(
                    color = Color(0xFF15803D),
                    topLeft = Offset(cx + 4f, (groundY + stemTopY) * 0.45f),
                    size = Size(leafRadius * 2f, leafRadius)
                )

                // Flower bloom when all 3 active
                if (activeCount >= 2) {
                    val petalColor = if (activeCount == 3) Color(0xFFEC4899) else Color(0xFFFBBF24)
                    val petalCount = 6
                    for (p in 0 until petalCount) {
                        val ang = (2f * PI / petalCount * p).toFloat()
                        val px = cx + cos(ang) * (14f * growth)
                        val py = stemTopY + sin(ang) * (14f * growth)
                        drawCircle(petalColor, radius = 11f * growth, center = Offset(px, py))
                    }
                    drawCircle(Color(0xFFFDE047), radius = 10f * growth, center = Offset(cx, stemTopY))
                }

                // Oxygen bubbles rising when all 3 active
                if (activeCount == 3) {
                    for (b in 0..4) {
                        val prog = (bubblePhase + b * 0.2f) % 1f
                        val bx = cx + sin(prog * 8f + b) * 35f + (b - 2) * 16f
                        val by = stemTopY - prog * size.height * 0.35f
                        drawCircle(Color.White.copy(alpha = 0.85f), radius = 7f, center = Offset(bx, by))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        hasSun = !hasSun
                        soundManager.playTap()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasSun) Color(0xFFD97706) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (hasSun) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lab_photo_sun")
                ) {
                    Text("☀️ Dielli", fontSize = 13.sp, maxLines = 1)
                }
                Button(
                    onClick = {
                        hasWater = !hasWater
                        if (hasSun && hasWater && hasCo2) soundManager.playCelebration() else soundManager.playTap()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasWater) Color(0xFF0284C7) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (hasWater) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lab_photo_water")
                ) {
                    Text("💧 Uji", fontSize = 13.sp, maxLines = 1)
                }
                Button(
                    onClick = {
                        hasCo2 = !hasCo2
                        if (hasSun && hasWater && hasCo2) soundManager.playCelebration() else soundManager.playTap()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasCo2) Color(0xFF16A34A) else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (hasCo2) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("lab_photo_co2")
                ) {
                    Text("💨 CO₂", fontSize = 13.sp, maxLines = 1)
                }
            }
        }
    }
}
