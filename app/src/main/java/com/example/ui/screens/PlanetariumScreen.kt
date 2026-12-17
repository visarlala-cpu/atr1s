package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.PlanetInfo
import com.example.data.PlanetariumCatalog
import com.example.data.StudentExtrasState
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun PlanetariumScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onPlanetQuizSolved: (PlanetInfo) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val planets = PlanetariumCatalog.planets
    var selectedIdx by rememberSaveable { mutableIntStateOf(2) } // Earth default
    var isPlaying by rememberSaveable { mutableStateOf(true) }
    var speedMultiplier by rememberSaveable { mutableFloatStateOf(1f) }
    var simTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, speedMultiplier) {
        while (isPlaying) {
            delay(16L)
            simTime += 0.014f * speedMultiplier
        }
    }

    val selectedPlanet = planets[selectedIdx.coerceIn(0, planets.lastIndex)]
    val exploredIds = extras.exploredPlanetIds
    val exploredCount = planets.count { it.id in exploredIds }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("planetarium_screen")
    ) {
        item {
            SolarSystemCanvasCard(
                planets = planets,
                selectedIndex = selectedIdx,
                simTime = simTime,
                isPlaying = isPlaying,
                speedMultiplier = speedMultiplier,
                exploredCount = exploredCount,
                onSelectPlanet = { idx ->
                    tts.stop()
                    soundManager.playTap()
                    selectedIdx = idx
                },
                onTogglePlay = {
                    soundManager.playTap()
                    isPlaying = !isPlaying
                },
                onCycleSpeed = {
                    soundManager.playTap()
                    speedMultiplier = when (speedMultiplier) {
                        1f -> 2.2f
                        2.2f -> 0.45f
                        else -> 1f
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                planets.forEachIndexed { idx, planet ->
                    val selected = idx == selectedIdx
                    val solved = planet.id in exploredIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            selected -> Color(planet.colorHex)
                            solved -> Color(0xFFDCFCE7)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) Color.White else Color(planet.colorHex).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                tts.stop()
                                soundManager.playTap()
                                selectedIdx = idx
                            }
                            .testTag("planet_chip_${planet.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(planet.emoji, fontSize = 18.sp)
                            Text(
                                text = if (solved) "${planet.name} ✓" else planet.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }

        item {
            PlanetFactAndQuizCard(
                planet = selectedPlanet,
                alreadySolved = selectedPlanet.id in exploredIds,
                tts = tts,
                soundManager = soundManager,
                onSolved = { onPlanetQuizSolved(selectedPlanet) }
            )
        }
    }
}

@Composable
private fun SolarSystemCanvasCard(
    planets: List<PlanetInfo>,
    selectedIndex: Int,
    simTime: Float,
    isPlaying: Boolean,
    speedMultiplier: Float,
    exploredCount: Int,
    onSelectPlanet: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit
) {
    val stars = remember {
        List(58) { i ->
            Triple(
                ((i * 73 + 19) % 100) / 100f,
                ((i * 41 + 37) % 100) / 100f,
                1.2f + (i % 3) * 0.9f
            )
        }
    }
    val infinite = rememberInfiniteTransition(label = "space_twinkle")
    val twinkle by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle_alpha"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF090D1F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🌌 Planetariumi Interaktiv",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Prek një planet në orbitë • Eksploruar $exploredCount/${planets.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
                Surface(shape = CircleShape, color = Color(0xFF1E293B)) {
                    Text(
                        text = "${planets[selectedIndex].emoji} ${planets[selectedIndex].name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (exploredCount.toFloat() / planets.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                color = Color(0xFF38BDF8),
                trackColor = Color.White.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(simTime, planets) {
                            detectTapGestures { tap ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val maxR = minOf(size.width, size.height) * 0.47f
                                var bestIdx = -1
                                var bestDist = Float.MAX_VALUE
                                planets.forEachIndexed { idx, planet ->
                                    val orbitR = maxR * planet.orbitRadiusRatio
                                    val angle = simTime * planet.speedFactor + idx * 0.85f
                                    val px = center.x + cos(angle) * orbitR
                                    val py = center.y + sin(angle) * orbitR * 0.82f
                                    val d = hypot(tap.x - px, tap.y - py)
                                    if (d < 56f && d < bestDist) {
                                        bestDist = d
                                        bestIdx = idx
                                    }
                                }
                                if (bestIdx >= 0) onSelectPlanet(bestIdx)
                            }
                        }
                ) {
                    // Deep cosmos backdrop
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF1E1B4B), Color(0xFF090D1F), Color(0xFF020617)),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.7f
                        )
                    )

                    // Twinkling starfield
                    stars.forEachIndexed { idx, (sx, sy, sr) ->
                        val alpha = if (idx % 2 == 0) twinkle else (1.35f - twinkle).coerceIn(0.3f, 1f)
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = sr,
                            center = Offset(sx * size.width, sy * size.height)
                        )
                    }

                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = minOf(size.width, size.height) * 0.47f

                    // Glowing Sun
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color.Transparent),
                            center = center,
                            radius = maxR * 0.24f
                        ),
                        radius = maxR * 0.24f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFFFBBF24),
                        radius = maxR * 0.11f,
                        center = center
                    )

                    // Orbits & Planets
                    planets.forEachIndexed { idx, planet ->
                        val orbitRx = maxR * planet.orbitRadiusRatio
                        val orbitRy = orbitRx * 0.82f
                        val isSelected = idx == selectedIndex

                        drawOval(
                            color = if (isSelected) Color(planet.colorHex).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                            topLeft = Offset(center.x - orbitRx, center.y - orbitRy),
                            size = Size(orbitRx * 2f, orbitRy * 2f),
                            style = Stroke(
                                width = if (isSelected) 2.5f else 1.2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                        )

                        val angle = simTime * planet.speedFactor + idx * 0.85f
                        val pos = Offset(
                            x = center.x + cos(angle) * orbitRx,
                            y = center.y + sin(angle) * orbitRy
                        )
                        val planetR = (planet.sizeDp * 0.62f).dp.toPx()

                        if (isSelected) {
                            drawCircle(
                                color = Color(planet.colorHex).copy(alpha = 0.35f),
                                radius = planetR * 1.9f,
                                center = pos
                            )
                        }

                        // Saturn rings
                        if (planet.hasRings) {
                            rotate(degrees = -22f, pivot = pos) {
                                drawOval(
                                    color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                                    topLeft = Offset(pos.x - planetR * 1.85f, pos.y - planetR * 0.45f),
                                    size = Size(planetR * 3.7f, planetR * 0.9f),
                                    style = Stroke(width = 3.5f)
                                )
                            }
                        }

                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(planet.secondaryHex), Color(planet.colorHex)),
                                center = Offset(pos.x - planetR * 0.25f, pos.y - planetR * 0.25f),
                                radius = planetR * 1.4f
                            ),
                            radius = planetR,
                            center = pos
                        )

                        // Earth's orbiting Moon
                        if (planet.id == "toka") {
                            val moonAngle = simTime * 6f
                            val moonPos = Offset(
                                pos.x + cos(moonAngle) * planetR * 2.0f,
                                pos.y + sin(moonAngle) * planetR * 2.0f
                            )
                            drawCircle(color = Color(0xFFE2E8F0), radius = 3.2.dp.toPx(), center = moonPos)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onTogglePlay,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("planet_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "Ndalo Orbitat" else "Nis Orbitat")
                }
                FilledTonalButton(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("planet_speed_btn")
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    val label = when (speedMultiplier) {
                        2.2f -> "Shpejtësi 2x"
                        0.45f -> "Ngadalë 0.5x"
                        else -> "Shpejtësi 1x"
                    }
                    Text(label)
                }
            }
        }
    }
}

@Composable
private fun PlanetFactAndQuizCard(
    planet: PlanetInfo,
    alreadySolved: Boolean,
    tts: TextToSpeechHelper,
    soundManager: SoundManager,
    onSolved: () -> Unit
) {
    var picked by remember(planet.id) { mutableIntStateOf(-1) }
    var wrong by remember(planet.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alreadySolved) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, Color(planet.colorHex).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(planet.emoji, fontSize = 30.sp)
                    Column {
                        Text(
                            text = planet.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "🌡️ ${planet.temperature} • 🌙 ${planet.moonsLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF334155)
                        )
                    }
                }
                SpeakQuestionButton(
                    tts = tts,
                    tag = "planet_${planet.id}",
                    speechText = "${planet.name}. ${planet.funFact} Pyetje: ${planet.question}",
                    accentColor = Color(planet.colorHex),
                    soundManager = soundManager,
                    testTagName = "planet_tts_btn"
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(planet.colorHex).copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = planet.funFact,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛸 Sfida Kozmike",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Surface(shape = CircleShape, color = Color(0xFFFEF3C7)) {
                    Text(
                        text = if (alreadySolved) "✅ +${planet.rewardStars} ⭐ fituar" else "+${planet.rewardStars} ⭐",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = planet.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )

            planet.options.forEachIndexed { idx, opt ->
                val isCorrect = idx == planet.correctIndex
                val isPicked = picked == idx
                val bg = when {
                    alreadySolved && isCorrect -> Color(0xFF16A34A)
                    isPicked && isCorrect -> Color(0xFF16A34A)
                    isPicked && !isCorrect -> Color(0xFFDC2626)
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
                val fg = if ((alreadySolved && isCorrect) || isPicked) Color.White else Color(0xFF0F172A)
                Button(
                    onClick = {
                        tts.stop()
                        picked = idx
                        if (isCorrect) {
                            wrong = false
                            soundManager.playCelebration()
                            if (!alreadySolved) onSolved()
                        } else {
                            wrong = true
                            soundManager.playWrong()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("planet_opt_${planet.id}_$idx")
                ) {
                    Text(opt, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                }
            }

            if (wrong) {
                Text(
                    text = "Provo përsëri — lexo faktin sipër!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB91C1C),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
