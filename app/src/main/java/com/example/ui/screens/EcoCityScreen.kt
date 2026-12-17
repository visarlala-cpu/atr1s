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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.EcoCityCatalog
import com.example.data.EcoQuizChallenge
import com.example.data.EcoStructureItem
import com.example.data.StudentExtrasState
import com.example.ui.components.SpeakQuestionButton

@Composable
fun EcoCityScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onPlaceStructure: (slotIndex: Int, structureId: String) -> Unit,
    onSolveEcoQuiz: (EcoQuizChallenge) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    var selectedSlot by rememberSaveable { mutableIntStateOf(0) }
    var activeQuizIndex by rememberSaveable { mutableIntStateOf(0) }

    val slotMap = remember(extras.ecoCityPlacements) {
        extras.ecoCityPlacements.mapNotNull { entry ->
            val parts = entry.split(":")
            val idx = parts.getOrNull(0)?.toIntOrNull()
            val id = parts.getOrNull(1)
            if (idx != null && id != null) idx to id else null
        }.toMap()
    }

    val placedItems = remember(slotMap) {
        (0 until 6).map { idx -> slotMap[idx]?.let { EcoCityCatalog.findStructure(it) } }
    }

    val airScore = (24 + placedItems.filterNotNull().sumOf { it.airBoost }).coerceIn(0, 100)
    val energyScore = (15 + placedItems.filterNotNull().sumOf { it.energyBoost }).coerceIn(0, 100)
    val joyScore = (22 + placedItems.filterNotNull().sumOf { it.joyBoost }).coerceIn(0, 100)
    val ecoTotal = ((airScore + energyScore + joyScore) / 3)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("eco_city_screen")
    ) {
        item {
            EcoLandscapeCard(
                placedItems = placedItems,
                selectedSlot = selectedSlot,
                ecoTotal = ecoTotal,
                airScore = airScore,
                energyScore = energyScore,
                joyScore = joyScore,
                onSelectSlot = { idx ->
                    soundManager.playTap()
                    selectedSlot = idx
                }
            )
        }

        item {
            Text(
                text = "🌱 Vendos në parcelën #${selectedSlot + 1}:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EcoCityCatalog.structures.forEach { item ->
                    val currentInSlot = placedItems.getOrNull(selectedSlot)?.id == item.id
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (currentInSlot) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (currentInSlot) Color(0xFF16A34A) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .width(136.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                soundManager.playCorrect(2)
                                onPlaceStructure(selectedSlot, item.id)
                                tts.speakOrStop("${item.title}. ${item.tip}", tag = "eco_item_${item.id}")
                            }
                            .testTag("eco_build_${item.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(item.emoji, fontSize = 26.sp)
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "💨+${item.airBoost} ⚡+${item.energyBoost}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }
            }
        }

        item {
            val challenge = EcoCityCatalog.challenges[activeQuizIndex.coerceIn(0, EcoCityCatalog.challenges.lastIndex)]
            val solved = challenge.id in extras.solvedEcoQuizIds
            EcoChallengeSection(
                challenge = challenge,
                index = activeQuizIndex,
                total = EcoCityCatalog.challenges.size,
                alreadySolved = solved,
                tts = tts,
                soundManager = soundManager,
                onSelectIndex = { activeQuizIndex = it },
                onSolved = { onSolveEcoQuiz(challenge) }
            )
        }
    }
}

@Composable
private fun EcoLandscapeCard(
    placedItems: List<EcoStructureItem?>,
    selectedSlot: Int,
    ecoTotal: Int,
    airScore: Int,
    energyScore: Int,
    joyScore: Int,
    onSelectSlot: (Int) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "eco_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "eco_phase"
    )
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "turbine_spin"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFEFF)),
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
                        text = "🌿 Qyteti Ekologjik",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF064E3B)
                    )
                    Text(
                        text = if (ecoTotal >= 75) "🌈 Qytet Super i Gjelbër! Natyra po shkëlqen!" else "Ndërto dhe pastro ajrin e qytetit!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF047857)
                    )
                }
                Surface(shape = CircleShape, color = Color(0xFF16A34A)) {
                    Text(
                        text = "🌍 $ecoTotal%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val skyTop = if (ecoTotal >= 65) Color(0xFF38BDF8) else Color(0xFF94A3B8)
                    val skyBot = if (ecoTotal >= 65) Color(0xFFBAE6FD) else Color(0xFFE2E8F0)
                    drawRect(brush = Brush.verticalGradient(listOf(skyTop, skyBot)))

                    // Sun
                    val sunCenter = Offset(size.width * 0.84f, size.height * 0.2f)
                    drawCircle(color = Color(0xFFFDE047).copy(alpha = 0.35f), radius = 34.dp.toPx(), center = sunCenter)
                    drawCircle(color = Color(0xFFFACC15), radius = 20.dp.toPx(), center = sunCenter)

                    // Rainbow if ecoTotal >= 75
                    if (ecoTotal >= 75) {
                        listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF3B82F6)).forEachIndexed { i, c ->
                            drawArc(
                                color = c.copy(alpha = 0.45f),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(size.width * 0.12f + i * 8f, size.height * 0.10f + i * 8f),
                                size = Size(size.width * 0.6f - i * 16f, size.height * 0.7f),
                                style = Stroke(width = 6f)
                            )
                        }
                    }

                    // Drifting clouds
                    val cloudX1 = ((phase * size.width * 1.2f) % (size.width + 120f)) - 60f
                    val cloudX2 = (((phase + 0.5f) * size.width * 1.2f) % (size.width + 120f)) - 60f
                    listOf(cloudX1 to size.height * 0.18f, cloudX2 to size.height * 0.28f).forEach { (cx, cy) ->
                        drawCircle(Color.White.copy(alpha = 0.9f), radius = 16.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(Color.White.copy(alpha = 0.9f), radius = 20.dp.toPx(), center = Offset(cx + 16.dp.toPx(), cy - 5.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = 0.9f), radius = 15.dp.toPx(), center = Offset(cx + 32.dp.toPx(), cy))
                    }

                    // Hills
                    val hillPath = Path().apply {
                        moveTo(0f, size.height * 0.65f)
                        quadraticTo(size.width * 0.28f, size.height * 0.45f, size.width * 0.6f, size.height * 0.62f)
                        quadraticTo(size.width * 0.85f, size.height * 0.72f, size.width, size.height * 0.55f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(hillPath, color = Color(0xFF4ADE80))

                    // River
                    drawRoundRect(
                        color = if (ecoTotal >= 55) Color(0xFF0EA5E9) else Color(0xFF64748B),
                        topLeft = Offset(0f, size.height * 0.78f),
                        size = Size(size.width, size.height * 0.22f)
                    )

                    // Draw animated placed structures on 6 spots
                    placedItems.forEachIndexed { idx, item ->
                        val slotX = size.width * (0.10f + idx * 0.16f)
                        val slotY = size.height * 0.68f
                        when (item?.id) {
                            "wind" -> {
                                drawLine(Color(0xFFE2E8F0), Offset(slotX, slotY), Offset(slotX, slotY - 46.dp.toPx()), strokeWidth = 4.dp.toPx())
                                val hub = Offset(slotX, slotY - 46.dp.toPx())
                                rotate(spin, pivot = hub) {
                                    repeat(3) { b ->
                                        rotate(b * 120f, pivot = hub) {
                                            drawLine(Color.White, hub, Offset(hub.x, hub.y - 20.dp.toPx()), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                                        }
                                    }
                                }
                            }
                            "tree" -> {
                                drawRect(Color(0xFF78350F), Offset(slotX - 4.dp.toPx(), slotY - 14.dp.toPx()), Size(8.dp.toPx(), 16.dp.toPx()))
                                drawCircle(Color(0xFF15803D), 17.dp.toPx(), Offset(slotX, slotY - 26.dp.toPx()))
                            }
                            "solar" -> {
                                drawRoundRect(Color(0xFF1E3A8A), Offset(slotX - 16.dp.toPx(), slotY - 18.dp.toPx()), Size(32.dp.toPx(), 18.dp.toPx()), CornerRadius(4f, 4f))
                                drawLine(Color(0xFF93C5FD), Offset(slotX - 14.dp.toPx(), slotY - 9.dp.toPx()), Offset(slotX + 14.dp.toPx(), slotY - 9.dp.toPx()), strokeWidth = 1.5f)
                            }
                            "garden" -> {
                                listOf(-10f, 0f, 10f).forEachIndexed { fi, dx ->
                                    drawCircle(
                                        color = if (fi == 1) Color(0xFFFACC15) else Color(0xFFEC4899),
                                        radius = 6.dp.toPx(),
                                        center = Offset(slotX + dx.dp.toPx(), slotY - 12.dp.toPx())
                                    )
                                }
                            }
                            "recycle" -> {
                                drawRoundRect(Color(0xFF16A34A), Offset(slotX - 12.dp.toPx(), slotY - 22.dp.toPx()), Size(24.dp.toPx(), 22.dp.toPx()), CornerRadius(6f, 6f))
                            }
                            "bike" -> {
                                drawCircle(Color(0xFF0F172A), 7.dp.toPx(), Offset(slotX - 9.dp.toPx(), slotY - 7.dp.toPx()), style = Stroke(2.5.dp.toPx()))
                                drawCircle(Color(0xFF0F172A), 7.dp.toPx(), Offset(slotX + 9.dp.toPx(), slotY - 7.dp.toPx()), style = Stroke(2.5.dp.toPx()))
                            }
                        }
                    }
                }
            }

            // 6 Tappable Plot Slots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                placedItems.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedSlot
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF16A34A) else Color.White,
                        border = BorderStroke(1.5.dp, if (isSelected) Color(0xFF065F46) else Color(0xFF94A3B8).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectSlot(idx) }
                            .testTag("eco_slot_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                            Text(
                                text = item?.emoji ?: "+${idx + 1}",
                                fontSize = if (item != null) 20.sp else 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EcoMetricPill("💨 Ajri", airScore, Color(0xFF0284C7), Modifier.weight(1f))
                EcoMetricPill("⚡ Energjia", energyScore, Color(0xFFD97706), Modifier.weight(1f))
                EcoMetricPill("😊 Lumturia", joyScore, Color(0xFF16A34A), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EcoMetricPill(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color.White, modifier = modifier) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF334155))
                Text("$value%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = color)
            }
            LinearProgressIndicator(
                progress = { (value / 100f).coerceIn(0f, 1f) },
                color = color,
                trackColor = color.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
            )
        }
    }
}

@Composable
private fun EcoChallengeSection(
    challenge: EcoQuizChallenge,
    index: Int,
    total: Int,
    alreadySolved: Boolean,
    tts: TextToSpeechHelper,
    soundManager: SoundManager,
    onSelectIndex: (Int) -> Unit,
    onSolved: () -> Unit
) {
    var picked by remember(challenge.id) { mutableIntStateOf(-1) }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (alreadySolved) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "♻️ Sfida Ekologjike ${index + 1}/$total",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                SpeakQuestionButton(
                    tts = tts,
                    tag = "eco_${challenge.id}",
                    speechText = challenge.question,
                    soundManager = soundManager
                )
                Surface(shape = CircleShape, color = Color(0xFFFEF3C7)) {
                    Text(
                        text = if (alreadySolved) "✅ +${challenge.rewardStars} ⭐" else "+${challenge.rewardStars} ⭐",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(total) { i ->
                    Surface(
                        shape = CircleShape,
                        color = if (i == index) Color(0xFF16A34A) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable {
                                soundManager.playTap()
                                onSelectIndex(i)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Sfida ${i + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (i == index) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            Text(
                text = challenge.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )

            challenge.options.forEachIndexed { idx, opt ->
                val isCorrect = idx == challenge.correctIndex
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
                        picked = idx
                        if (isCorrect) {
                            soundManager.playCelebration()
                            if (!alreadySolved) onSolved()
                        } else {
                            soundManager.playWrong()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(opt, textAlign = TextAlign.Center)
                }
            }

            if (alreadySolved || picked == challenge.correctIndex) {
                Text(
                    text = "💡 ${challenge.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF15803D)
                )
            }
        }
    }
}
