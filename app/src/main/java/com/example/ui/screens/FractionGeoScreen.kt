package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.FractionBalanceLevel
import com.example.data.FractionGeoCatalog
import com.example.data.FractionPiece
import com.example.data.GeometryPuzzle
import com.example.ui.components.SpeakQuestionButton
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FractionGeoScreen(
    bestScore: Int,
    soundManager: SoundManager,
    onChallengeSolved: (score: Int, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fraction_geo_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 0
                },
                text = { Text("⚖️ Peshorja e Thyesave") },
                modifier = Modifier.testTag("tab_fraction_scale")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 1
                },
                text = { Text("📐 Gjeometria") },
                modifier = Modifier.testTag("tab_geometry")
            )
        }

        if (selectedTab == 0) {
            FractionScaleContent(
                bestScore = bestScore,
                soundManager = soundManager,
                onRoundComplete = onChallengeSolved
            )
        } else {
            GeometryLabContent(
                soundManager = soundManager,
                onSolvedPuzzle = { onChallengeSolved(25, 4L) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FractionScaleContent(
    bestScore: Int,
    soundManager: SoundManager,
    onRoundComplete: (score: Int, starsEarned: Long) -> Unit
) {
    val tts = rememberTextToSpeechHelper()
    val levels = FractionGeoCatalog.balanceLevels
    var levelIdx by rememberSaveable { mutableIntStateOf(0) }
    val placedPieces = remember(levelIdx) { mutableStateListOf<FractionPiece>() }
    var showHint by remember(levelIdx) { mutableStateOf(false) }
    var solvedThisLevel by remember(levelIdx) { mutableStateOf(false) }
    var sessionScore by rememberSaveable { mutableIntStateOf(0) }

    val level = levels[levelIdx.coerceIn(0, levels.lastIndex)]
    val rightValue = placedPieces.sumOf { it.value.toDouble() }.toFloat()
    val diff = rightValue - level.targetValue
    val isBalanced = abs(diff) < 0.006f

    LaunchedEffect(isBalanced) {
        if (isBalanced && !solvedThisLevel) {
            solvedThisLevel = true
            sessionScore += 20
            soundManager.playCelebration()
            onRoundComplete(sessionScore, 4L)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isBalanced) Color(0xFFDCFCE7) else Color(0xFFEFF6FF)
                ),
                border = BorderStroke(1.5.dp, if (isBalanced) Color(0xFF16A34A) else Color(0xFF3B82F6).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Niveli ${levelIdx + 1}/${levels.size}: ${level.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Rekordi: $bestScore pikë • Pikë tani: $sessionScore",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF334155)
                            )
                        }
                        SpeakQuestionButton(
                            tts = tts,
                            tag = "frac_${level.id}",
                            speechText = "Barazo peshoren duke formuar thyesën ${level.targetLabel}. ${level.hint}",
                            soundManager = soundManager
                        )
                    }

                    BalanceScaleCanvas(
                        level = level,
                        placedPieces = placedPieces,
                        rightValue = rightValue,
                        isBalanced = isBalanced
                    )

                    Text(
                        text = when {
                            isBalanced -> "🎉 Perfekt! Peshorja u barazua saktë (${level.targetLabel})! +4 ⭐"
                            diff > 0.006f -> "⬇️ Ana e djathtë është më e rëndë! Hiq një copë."
                            else -> "⬆️ Shto copa thyesash djathtas derisa të barazohet me ${level.targetLabel}!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isBalanced) Color(0xFF15803D) else Color(0xFF1E3A8A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (showHint) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 Ndihmë: ${level.hint}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "🍕 Zgjidh copa thyesash për t'i vendosur në peshore:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FractionGeoCatalog.pieces.forEach { piece ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(piece.colorHex)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !isBalanced && placedPieces.size < 8) {
                                soundManager.playTap()
                                placedPieces.add(piece)
                            }
                            .testTag("frac_piece_${piece.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = piece.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "+ Shto",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        if (placedPieces.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    placedPieces.forEachIndexed { idx, p ->
                        Surface(
                            shape = CircleShape,
                            color = Color(p.colorHex).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(p.colorHex)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !isBalanced) {
                                    soundManager.playTap()
                                    placedPieces.removeAt(idx)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = "${p.label} ✕",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(p.colorHex)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        soundManager.playTap()
                        showHint = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ndihmë")
                }
                OutlinedButton(
                    onClick = {
                        soundManager.playTap()
                        placedPieces.clear()
                    },
                    enabled = !isBalanced && placedPieces.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pastro")
                }
            }
        }

        if (isBalanced) {
            item {
                Button(
                    onClick = {
                        soundManager.playTap()
                        levelIdx = (levelIdx + 1) % levels.size
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("frac_next_btn")
                ) {
                    Text(if (levelIdx == levels.lastIndex) "Fillo Përsëri" else "Niveli Tjetër")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun BalanceScaleCanvas(
    level: FractionBalanceLevel,
    placedPieces: List<FractionPiece>,
    rightValue: Float,
    isBalanced: Boolean
) {
    val rawTilt = ((rightValue - level.targetValue) * 26f).coerceIn(-16f, 16f)
    val tilt by animateFloatAsState(
        targetValue = rawTilt,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 240f),
        label = "scale_tilt"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        ) {
            val baseCenter = Offset(size.width / 2f, size.height * 0.88f)
            val pivot = Offset(size.width / 2f, size.height * 0.36f)
            val beamHalf = size.width * 0.34f

            // Base & Pillar
            val stand = Path().apply {
                moveTo(baseCenter.x - 42.dp.toPx(), baseCenter.y)
                lineTo(baseCenter.x + 42.dp.toPx(), baseCenter.y)
                lineTo(pivot.x + 8.dp.toPx(), pivot.y)
                lineTo(pivot.x - 8.dp.toPx(), pivot.y)
                close()
            }
            drawPath(stand, color = if (isBalanced) Color(0xFF16A34A) else Color(0xFF475569))

            // Beam + Pans rotated by tilt
            rotate(degrees = tilt, pivot = pivot) {
                drawLine(
                    color = if (isBalanced) Color(0xFF15803D) else Color(0xFF1E293B),
                    start = Offset(pivot.x - beamHalf, pivot.y),
                    end = Offset(pivot.x + beamHalf, pivot.y),
                    strokeWidth = 7.dp.toPx(),
                    cap = StrokeCap.Round
                )

                val leftPanCenter = Offset(pivot.x - beamHalf, pivot.y + 42.dp.toPx())
                val rightPanCenter = Offset(pivot.x + beamHalf, pivot.y + 42.dp.toPx())

                // Strings
                drawLine(Color(0xFF64748B), Offset(pivot.x - beamHalf, pivot.y), leftPanCenter, strokeWidth = 2.5f)
                drawLine(Color(0xFF64748B), Offset(pivot.x + beamHalf, pivot.y), rightPanCenter, strokeWidth = 2.5f)

                // Left Target Pie (Pizza chart of targetValue)
                val pieR = 28.dp.toPx()
                drawCircle(Color.White, pieR, Offset(leftPanCenter.x, leftPanCenter.y - pieR * 0.55f))
                drawArc(
                    color = Color(0xFFF59E0B),
                    startAngle = -90f,
                    sweepAngle = 360f * level.targetValue.coerceIn(0f, 1f),
                    useCenter = true,
                    topLeft = Offset(leftPanCenter.x - pieR, leftPanCenter.y - pieR * 1.55f),
                    size = Size(pieR * 2f, pieR * 2f)
                )
                drawCircle(Color(0xFF0F172A), pieR, Offset(leftPanCenter.x, leftPanCenter.y - pieR * 0.55f), style = Stroke(2.dp.toPx()))

                // Right Built Pie
                drawCircle(Color.White, pieR, Offset(rightPanCenter.x, rightPanCenter.y - pieR * 0.55f))
                var curAngle = -90f
                placedPieces.forEach { piece ->
                    val sweep = 360f * piece.value
                    drawArc(
                        color = Color(piece.colorHex),
                        startAngle = curAngle,
                        sweepAngle = sweep.coerceAtMost(360f),
                        useCenter = true,
                        topLeft = Offset(rightPanCenter.x - pieR, rightPanCenter.y - pieR * 1.55f),
                        size = Size(pieR * 2f, pieR * 2f)
                    )
                    curAngle += sweep
                }
                drawCircle(Color(0xFF0F172A), pieR, Offset(rightPanCenter.x, rightPanCenter.y - pieR * 0.55f), style = Stroke(2.dp.toPx()))

                // Pan Plates
                drawLine(Color(0xFF334155), Offset(leftPanCenter.x - 36.dp.toPx(), leftPanCenter.y + 16.dp.toPx()), Offset(leftPanCenter.x + 36.dp.toPx(), leftPanCenter.y + 16.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFF334155), Offset(rightPanCenter.x - 36.dp.toPx(), rightPanCenter.y + 16.dp.toPx()), Offset(rightPanCenter.x + 36.dp.toPx(), rightPanCenter.y + 16.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            }

            drawCircle(color = Color(0xFFFACC15), radius = 10.dp.toPx(), center = pivot)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            Text(
                text = "Synimi: ${level.targetLabel}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFB45309)
            )
            val pct = (rightValue * 100f).roundToInt()
            Text(
                text = "E jotja: $pct% (${placedPieces.joinToString("+") { it.label }.ifEmpty { "0" }})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (isBalanced) Color(0xFF15803D) else Color(0xFF1D4ED8)
            )
        }
    }
}

@Composable
private fun GeometryLabContent(
    soundManager: SoundManager,
    onSolvedPuzzle: () -> Unit
) {
    val tts = rememberTextToSpeechHelper()
    val puzzles = FractionGeoCatalog.geometryPuzzles
    var idx by rememberSaveable { mutableIntStateOf(0) }
    val puzzle = puzzles[idx.coerceIn(0, puzzles.lastIndex)]
    var picked by remember(puzzle.id) { mutableIntStateOf(-1) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                puzzles.forEachIndexed { i, p ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (i == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                soundManager.playTap()
                                idx = i
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                            Text(
                                text = p.shapeName.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (i == idx) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }

        item {
            GeometryShapeCard(puzzle = puzzle, tts = tts, soundManager = soundManager)
        }

        item {
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = puzzle.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    puzzle.options.forEachIndexed { optIdx, opt ->
                        val isCorrect = optIdx == puzzle.correctIndex
                        val isPicked = picked == optIdx
                        val bg = when {
                            isPicked && isCorrect -> Color(0xFF16A34A)
                            isPicked && !isCorrect -> Color(0xFFDC2626)
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                        val fg = if (isPicked) Color.White else Color(0xFF0F172A)
                        Button(
                            onClick = {
                                picked = optIdx
                                if (isCorrect) {
                                    soundManager.playCelebration()
                                    onSolvedPuzzle()
                                } else {
                                    soundManager.playWrong()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(opt, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (picked == puzzle.correctIndex) {
                        Text(
                            text = "✅ ${puzzle.tip} (+4 ⭐)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeometryShapeCard(
    puzzle: GeometryPuzzle,
    tts: com.example.audio.TextToSpeechHelper,
    soundManager: SoundManager
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📐 ${puzzle.shapeName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4C1D95)
                )
                SpeakQuestionButton(
                    tts = tts,
                    tag = "geo_${puzzle.id}",
                    speechText = "${puzzle.shapeName}. ${puzzle.question}",
                    soundManager = soundManager
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = minOf(size.width, size.height) * 0.36f
                val pts = if (puzzle.id == "geo3") {
                    listOf(
                        Offset(cx - r * 1.4f, cy - r * 0.72f),
                        Offset(cx + r * 1.4f, cy - r * 0.72f),
                        Offset(cx + r * 1.4f, cy + r * 0.72f),
                        Offset(cx - r * 1.4f, cy + r * 0.72f)
                    )
                } else {
                    val startOffset = if (puzzle.shapeSides == 4) (PI / 4.0) else (-PI / 2.0)
                    List(puzzle.shapeSides) { i ->
                        val angle = startOffset + i * (2.0 * PI / puzzle.shapeSides)
                        Offset(cx + (cos(angle) * r).toFloat(), cy + (sin(angle) * r).toFloat())
                    }
                }
                val path = Path().apply {
                    pts.forEachIndexed { idx, p ->
                        if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(path, color = Color(0xFFDDD6FE))
                drawPath(path, color = Color(0xFF6D28D9), style = Stroke(width = 4.dp.toPx()))
                pts.forEach { p ->
                    drawCircle(color = Color(0xFFF59E0B), radius = 6.dp.toPx(), center = p)
                }
            }

            Text(
                text = "Brinjët: ${puzzle.sideLengthsCm.joinToString(" cm • ")} cm",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5B21B6),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
