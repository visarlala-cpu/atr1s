package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.ui.components.AutoReadToggleChip
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class RocketMathProblem(
    val prompt: String,
    val correctAnswer: Int,
    val options: List<Int>,
    val hint: String
)

private fun generateGrade4MathProblem(): RocketMathProblem {
    val kind = Random.nextInt(4)
    val (prompt, ans, hint) = when (kind) {
        0 -> { // Multiplication
            val a = Random.nextInt(3, 10)
            val b = Random.nextInt(4, 10)
            Triple("$a × $b = ?", a * b, "$a grupe me nga $b bëjnë ${a * b}")
        }
        1 -> { // Division
            val b = Random.nextInt(3, 10)
            val q = Random.nextInt(3, 10)
            val total = b * q
            Triple("$total : $b = ?", q, "$b × $q = $total")
        }
        2 -> { // Simple fraction or perimeter
            if (Random.nextBoolean()) {
                val denom = listOf(2, 3, 4).random()
                val unit = Random.nextInt(3, 11)
                val whole = denom * unit
                Triple("1/$denom e $whole = ?", unit, "$whole : $denom = $unit")
            } else {
                val side = Random.nextInt(4, 15)
                Triple("Perimetri i katrorit me brinjë $side cm?", side * 4, "4 × $side = ${side * 4} cm")
            }
        }
        else -> { // Hundreds add/sub
            val a = Random.nextInt(12, 48) * 10
            val b = Random.nextInt(5, 25) * 10
            if (Random.nextBoolean()) {
                Triple("$a + $b = ?", a + b, "Mblidh dhjetëshet dhe qindëshet")
            } else {
                Triple("${a + b} − $b = ?", a, "Zbrit $b nga ${a + b}")
            }
        }
    }

    val wrongSet = mutableSetOf<Int>()
    var attempts = 0
    while (wrongSet.size < 3 && attempts < 30) {
        attempts++
        val delta = listOf(-10, -4, -2, -1, 1, 2, 4, 6, 10).random()
        val candidate = (ans + delta).coerceAtLeast(1)
        if (candidate != ans) wrongSet.add(candidate)
    }
    var fallback = 1
    while (wrongSet.size < 3) {
        if (fallback != ans) wrongSet.add(fallback)
        fallback++
    }
    val allOpts = (wrongSet.toList() + ans).shuffled()
    return RocketMathProblem(prompt, ans, allOpts, hint)
}

@Composable
fun MathRocketScreen(
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onMissionFinished: (starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    var phase by remember { mutableStateOf("ready") } // ready, flying, finished
    var fuel by remember { mutableFloatStateOf(1f) }
    var altitudeKm by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var problem by remember { mutableStateOf(generateGrade4MathProblem()) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    val targetAltitude = 1200

    LaunchedEffect(phase) {
        if (phase == "flying") {
            while (phase == "flying" && fuel > 0f && altitudeKm < targetAltitude) {
                delay(200L)
                fuel = (fuel - 0.0085f).coerceAtLeast(0f)
                if (fuel <= 0f) {
                    phase = "finished"
                    val stars = (correctCount * 2L).coerceIn(3L, 20L)
                    soundManager.playVictoryFanfare(highScore = correctCount >= 5)
                    onMissionFinished(stars)
                }
            }
        }
    }

    fun startMission() {
        soundManager.playTap()
        fuel = 1f
        altitudeKm = 0
        correctCount = 0
        streak = 0
        feedbackText = null
        problem = generateGrade4MathProblem()
        phase = "flying"
    }

    LaunchedEffect(problem, phase, autoReadQuestions) {
        if (autoReadQuestions && phase == "flying") {
            tts.speak(TextToSpeechHelper.prepareForSpeech(problem.prompt), tag = "rocket_${problem.prompt}")
        }
    }

    fun handleAnswer(choice: Int) {
        if (phase != "flying") return
        tts.stop()
        if (choice == problem.correctAnswer) {
            streak += 1
            correctCount += 1
            val climb = 120 + (streak.coerceAtMost(3) * 20)
            altitudeKm = (altitudeKm + climb).coerceAtMost(targetAltitude)
            fuel = (fuel + 0.14f).coerceAtMost(1f)
            soundManager.playCorrect(streak)
            feedbackText = "✅ +$climb km! Flakërim perfekt!"
            if (altitudeKm >= targetAltitude) {
                phase = "finished"
                val stars = (12L + (correctCount.coerceAtMost(8))).coerceAtMost(20L)
                soundManager.playCelebration()
                onMissionFinished(stars)
            } else {
                problem = generateGrade4MathProblem()
            }
        } else {
            streak = 0
            fuel = (fuel - 0.10f).coerceAtLeast(0f)
            soundManager.playWrong()
            feedbackText = "❌ Ishte ${problem.correctAnswer} (${problem.hint})"
            if (fuel <= 0f) {
                phase = "finished"
                val stars = (correctCount * 2L).coerceIn(2L, 15L)
                soundManager.playVictoryFanfare(highScore = false)
                onMissionFinished(stars)
            } else {
                problem = generateGrade4MathProblem()
            }
        }
    }

    val altitudeProgress by animateFloatAsState(
        targetValue = (altitudeKm.toFloat() / targetAltitude).coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "rocket_alt"
    )
    val infinite = rememberInfiniteTransition(label = "space_stars")
    val starScroll by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "star_scroll"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("math_rocket_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Space Canvas Scene
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF1E1B4B), Color(0xFF312E81)))
                    )
                    // Moving space stars
                    for (i in 0..19) {
                        val sx = ((i * 73) % 100) / 100f * size.width
                        val baseSy = ((i * 41) % 100) / 100f
                        val sy = ((baseSy + starScroll) % 1f) * size.height
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = if (i % 3 == 0) 3.5f else 2f,
                            center = Offset(sx, sy)
                        )
                    }

                    // Destination Planet at top right
                    drawCircle(
                        color = Color(0xFFF59E0B),
                        radius = 30f,
                        center = Offset(size.width * 0.85f, size.height * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFFFDE68A).copy(alpha = 0.3f),
                        radius = 42f,
                        center = Offset(size.width * 0.85f, size.height * 0.24f)
                    )

                    // Rocket position rising with altitudeProgress
                    val rx = size.width * 0.50f
                    val ry = size.height * (0.80f - 0.54f * altitudeProgress)

                    // Flame
                    if (phase == "flying") {
                        val flamePath = Path().apply {
                            moveTo(rx - 12f, ry + 26f)
                            lineTo(rx, ry + 52f + (starScroll * 14f))
                            lineTo(rx + 12f, ry + 26f)
                            close()
                        }
                        drawPath(flamePath, Color(0xFFF97316))
                    }

                    // Rocket body
                    val body = Path().apply {
                        moveTo(rx, ry - 34f)
                        lineTo(rx + 20f, ry + 26f)
                        lineTo(rx - 20f, ry + 26f)
                        close()
                    }
                    drawPath(body, Color(0xFFE2E8F0))
                    drawCircle(Color(0xFF38BDF8), radius = 8f, center = Offset(rx, ry + 2f))
                }

                // HUD overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                        Text(
                            text = "🚀 $altitudeKm / $targetAltitude km",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(shape = CircleShape, color = Color(0xFFFEF3C7)) {
                        Text(
                            text = "🔥 x${streak.coerceAtLeast(1)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFB45309),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Fuel Bar
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "⛽ Karburanti i Raketës",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(fuel * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (fuel < 0.25f) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            LinearProgressIndicator(
                progress = { fuel.coerceIn(0f, 1f) },
                color = if (fuel < 0.25f) Color(0xFFEF4444) else Color(0xFF22C55E),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
            )
        }

        when (phase) {
            "ready" -> {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🧮 Gati për Nisje!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Zgjidh shpejt ushtrimet e Klasës së 4-t (shumëzim, pjesëtim, thyesa e perimetër) për të çuar raketën në Planetin e Dijes (1 200 km)!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { startMission() },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("rocket_start_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nis Raketën!")
                        }
                    }
                }
            }

            "flying" -> {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onToggleAutoRead != null) {
                                AutoReadToggleChip(
                                    enabled = autoReadQuestions,
                                    onToggle = {
                                        if (autoReadQuestions) tts.stop()
                                        onToggleAutoRead()
                                    },
                                    testTagName = "rocket_auto_read_toggle"
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            SpeakQuestionButton(
                                tts = tts,
                                tag = "rocket_${problem.prompt}",
                                speechText = problem.prompt,
                                soundManager = soundManager,
                                testTagName = "rocket_tts_button"
                            )
                        }
                        Text(
                            text = problem.prompt,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("rocket_problem_prompt")
                        )

                        if (feedbackText != null) {
                            Text(
                                text = feedbackText.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (feedbackText?.startsWith("✅") == true) Color(0xFF15803D) else Color(0xFFB91C1C),
                                textAlign = TextAlign.Center
                            )
                        }

                        problem.options.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { opt ->
                                    Button(
                                        onClick = { handleAnswer(opt) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("rocket_option_$opt")
                                    ) {
                                        Text(
                                            text = "$opt",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val reachedGoal = altitudeKm >= targetAltitude
                val earnedStars = if (reachedGoal) (12L + correctCount.coerceAtMost(8)).coerceAtMost(20L) else (correctCount * 2L).coerceIn(2L, 15L)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (reachedGoal) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = if (reachedGoal) "🪐" else "🚀", fontSize = 44.sp)
                        Text(
                            text = if (reachedGoal) "Mision i Përfunduar me Sukses!" else "Karburanti Mbaroi!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Lartësia: $altitudeKm km • Përgjigje të sakta: $correctCount • +$earnedStars ⭐",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Kthehu")
                            }
                            Button(
                                onClick = { startMission() },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("rocket_replay_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Fluturo Përsëri")
                            }
                        }
                    }
                }
            }
        }
    }
}
