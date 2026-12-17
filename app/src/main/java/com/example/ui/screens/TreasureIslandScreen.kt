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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.StudentExtrasState
import com.example.data.TreasureIslandCatalog
import com.example.data.TreasureIslandQuest
import com.example.ui.components.SpeakQuestionButton

@Composable
fun TreasureIslandScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onClaimIsland: (TreasureIslandQuest) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val quests = TreasureIslandCatalog.quests
    var questIdx by rememberSaveable { mutableIntStateOf(0) }
    val quest = quests[questIdx.coerceIn(0, quests.lastIndex)]

    var playerX by remember(quest.id) { mutableIntStateOf(quest.startX) }
    var playerY by remember(quest.id) { mutableIntStateOf(quest.startY) }
    var compassAngle by remember(quest.id) { mutableFloatStateOf(0f) }
    val trail = remember(quest.id) { mutableStateListOf(quest.startX to quest.startY) }
    var bumpWarning by remember(quest.id) { mutableStateOf(false) }

    val foundChest = playerX == quest.targetX && playerY == quest.targetY
    val alreadyClaimed = quest.id in extras.solvedTreasureIslandIds

    fun tryMove(dx: Int, dy: Int, targetAngle: Float) {
        if (foundChest) return
        compassAngle = targetAngle
        val nx = playerX + dx
        val ny = playerY + dy
        val n = TreasureIslandCatalog.GRID_SIZE
        if (nx !in 0 until n || ny !in 0 until n || (nx to ny) in quest.obstacles) {
            bumpWarning = true
            soundManager.playWrong()
            return
        }
        bumpWarning = false
        playerX = nx
        playerY = ny
        trail.add(nx to ny)
        if (nx == quest.targetX && ny == quest.targetY) {
            soundManager.playVictoryFanfare(highScore = true)
            if (!alreadyClaimed) onClaimIsland(quest)
        } else {
            soundManager.playTap()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("treasure_island_screen")
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quests.forEachIndexed { idx, item ->
                    val selected = idx == questIdx
                    val solved = item.id in extras.solvedTreasureIslandIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            selected -> Color(0xFF0284C7)
                            solved -> Color(0xFFDCFCE7)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.4f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                tts.stop()
                                soundManager.playTap()
                                questIdx = idx
                            }
                            .testTag("island_chip_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(item.emoji, fontSize = 18.sp)
                            Text(
                                text = if (solved) "${item.title} ✓" else item.title,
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
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧭 ${quest.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF92400E)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SpeakQuestionButton(
                                tts = tts,
                                tag = "isle_${quest.id}",
                                speechText = "${quest.title}. ${quest.clue}",
                                accentColor = Color(0xFFB45309),
                                soundManager = soundManager
                            )
                            Surface(shape = CircleShape, color = Color.White) {
                                Text(
                                    text = if (alreadyClaimed) "✅ +${quest.rewardStars} ⭐" else "+${quest.rewardStars} ⭐",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = quest.clue,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF78350F)
                    )
                    Text(
                        text = "📍 Vendndodhja tani: ($playerX, $playerY) • Synimi: (${quest.targetX}, ${quest.targetY})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1)
                    )
                }
            }
        }

        item {
            IslandMapCanvas(
                quest = quest,
                playerX = playerX,
                playerY = playerY,
                trail = trail,
                compassAngle = compassAngle,
                foundChest = foundChest
            )
        }

        if (bumpWarning) {
            item {
                Text(
                    text = "⚠️ Kujdes! Aty ka shkëmb ose ujë — zgjidh një drejtim tjetër!",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDC2626),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (foundChest) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "💎 Urime! E gjete Thesarinnë (${quest.targetX}, ${quest.targetY})!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF15803D)
                        )
                        Text(
                            text = "💡 ${quest.fact}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF166534),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Compass Controls
        item {
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { tryMove(0, -1, 0f) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(150.dp).heightIn(min = 48.dp).testTag("compass_north")
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Veri (V)")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = { tryMove(-1, 0, -90f) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compass_west")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Perëndim (P)")
                        }
                        Button(
                            onClick = { tryMove(1, 0, 90f) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compass_east")
                        ) {
                            Text("Lindje (L)")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = { tryMove(0, 1, 180f) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.width(150.dp).heightIn(min = 48.dp).testTag("compass_south")
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Jug (J)")
                        }
                        OutlinedButton(
                            onClick = {
                                soundManager.playTap()
                                playerX = quest.startX
                                playerY = quest.startY
                                compassAngle = 0f
                                trail.clear()
                                trail.add(quest.startX to quest.startY)
                                bumpWarning = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Rifillo")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IslandMapCanvas(
    quest: TreasureIslandQuest,
    playerX: Int,
    playerY: Int,
    trail: List<Pair<Int, Int>>,
    compassAngle: Float,
    foundChest: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "island_waves")
    val waveShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "wave_shift"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0284C7)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val n = TreasureIslandCatalog.GRID_SIZE
                // Ocean gradient
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1))),
                    cornerRadius = CornerRadius(24f, 24f)
                )

                // Shimmering waves
                repeat(4) { w ->
                    val y = size.height * (0.14f + w * 0.22f)
                    val xOff = waveShift * 18.dp.toPx()
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(12f + xOff, y),
                        end = Offset(size.width - 12f - xOff, y),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }

                val pad = size.minDimension * 0.09f
                val boardSize = size.minDimension - pad * 2f
                val originX = (size.width - boardSize) / 2f
                val originY = (size.height - boardSize) / 2f
                val cell = boardSize / n

                // Sand & Grass Island
                drawRoundRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(originX - 10.dp.toPx(), originY - 10.dp.toPx()),
                    size = Size(boardSize + 20.dp.toPx(), boardSize + 20.dp.toPx()),
                    cornerRadius = CornerRadius(32f, 32f)
                )
                drawRoundRect(
                    color = Color(0xFF86EFAC),
                    topLeft = Offset(originX, originY),
                    size = Size(boardSize, boardSize),
                    cornerRadius = CornerRadius(20f, 20f)
                )

                // Grid Lines
                for (i in 0..n) {
                    val x = originX + i * cell
                    val y = originY + i * cell
                    drawLine(Color(0xFF15803D).copy(alpha = 0.25f), Offset(x, originY), Offset(x, originY + boardSize), strokeWidth = 1.5f)
                    drawLine(Color(0xFF15803D).copy(alpha = 0.25f), Offset(originX, y), Offset(originX + boardSize, y), strokeWidth = 1.5f)
                }

                // Obstacles (Rocks/Palms)
                quest.obstacles.forEach { (ox, oy) ->
                    val center = Offset(originX + (ox + 0.5f) * cell, originY + (oy + 0.5f) * cell)
                    drawCircle(color = Color(0xFF64748B), radius = cell * 0.34f, center = center)
                    drawCircle(color = Color(0xFF94A3B8), radius = cell * 0.2f, center = Offset(center.x - 3f, center.y - 3f))
                }

                // Dotted Trail
                if (trail.size >= 2) {
                    val path = Path().apply {
                        trail.forEachIndexed { idx, (tx, ty) ->
                            val pt = Offset(originX + (tx + 0.5f) * cell, originY + (ty + 0.5f) * cell)
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFB45309),
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                    )
                }

                // Treasure Chest
                val chestCenter = Offset(originX + (quest.targetX + 0.5f) * cell, originY + (quest.targetY + 0.5f) * cell)
                drawCircle(
                    color = if (foundChest) Color(0xFFFACC15) else Color(0xFFF59E0B).copy(alpha = 0.4f),
                    radius = cell * (0.36f + waveShift * 0.08f),
                    center = chestCenter
                )
                drawRoundRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(chestCenter.x - cell * 0.26f, chestCenter.y - cell * 0.20f),
                    size = Size(cell * 0.52f, cell * 0.40f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawLine(
                    color = Color(0xFFFACC15),
                    start = Offset(chestCenter.x - cell * 0.26f, chestCenter.y),
                    end = Offset(chestCenter.x + cell * 0.26f, chestCenter.y),
                    strokeWidth = 3.dp.toPx()
                )

                // Player Marker
                val pCenter = Offset(originX + (playerX + 0.5f) * cell, originY + (playerY + 0.5f) * cell)
                drawCircle(color = Color.White, radius = cell * 0.34f, center = pCenter)
                drawCircle(color = Color(0xFF2563EB), radius = cell * 0.26f, center = pCenter)

                // Rotating Compass Rose top-right
                val compCenter = Offset(size.width - 28.dp.toPx(), 28.dp.toPx())
                drawCircle(color = Color.White.copy(alpha = 0.92f), radius = 22.dp.toPx(), center = compCenter)
                rotate(compassAngle, pivot = compCenter) {
                    drawLine(Color(0xFFDC2626), compCenter, Offset(compCenter.x, compCenter.y - 14.dp.toPx()), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF1E293B), compCenter, Offset(compCenter.x, compCenter.y + 14.dp.toPx()), strokeWidth = 4f, cap = StrokeCap.Round)
                }
            }
        }
    }
}
