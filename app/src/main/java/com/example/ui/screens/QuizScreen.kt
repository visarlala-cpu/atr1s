package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.Lesson
import com.example.data.Subject
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QuizPlayScreen(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    onQuizCompleted: (starsEarned: Long) -> Unit,
    onBack: () -> Unit,
    onReturnToLesson: () -> Unit
) {
    BackHandler(onBack = onBack)

    val questions = lesson.kuizi
    var currentIndex by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(lesson.id, currentIndex) { mutableStateOf<Int?>(null) }
    var correctCount by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var showResults by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var rewardRecorded by rememberSaveable(lesson.id) { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nuk ka pyetje për këtë mësim.", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    if (showResults) {
        val baseStars = correctCount * 5L
        val bonusStars = if (correctCount >= (questions.size - 1).coerceAtLeast(1)) 5L else 0L
        val totalEarned = (baseStars + bonusStars).coerceAtLeast(2L)

        LaunchedEffect(showResults) {
            if (!rewardRecorded) {
                rewardRecorded = true
                soundManager.playCelebration()
                onQuizCompleted(totalEarned)
            }
        }

        QuizResultView(
            subjectColor = subject.color,
            title = if (correctCount >= 4) "Shkëlqyeshëm!" else if (correctCount >= 2) "Punë e mirë!" else "Vazhdo të ushtrohesh!",
            emoji = if (correctCount >= 4) "🏆" else if (correctCount >= 2) "🌟" else "💪",
            scoreLabel = "$correctCount nga ${questions.size} përgjigje të sakta",
            starsEarned = totalEarned,
            bonusApplied = bonusStars > 0,
            onReplay = {
                soundManager.playTap()
                currentIndex = 0
                selectedOption = null
                correctCount = 0
                rewardRecorded = false
                showResults = false
            },
            onFinish = {
                soundManager.playTap()
                onReturnToLesson()
            }
        )
        return
    }

    val question = questions[currentIndex.coerceIn(0, questions.lastIndex)]
    val isAnswered = selectedOption != null
    val progress = (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = subject.bgLight
                ) {
                    Text(
                        text = "Pyetja ${currentIndex + 1} / ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = subject.color,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "✅ $correctCount të sakta",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = subject.color,
                trackColor = subject.color.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = lesson.titulli,
                        style = MaterialTheme.typography.labelMedium,
                        color = subject.color
                    )
                    Text(
                        text = question.pyetja,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.alternativat.forEachIndexed { idx, optionText ->
                    val isCorrectOption = idx == question.indeksSakte
                    val isSelected = selectedOption == idx

                    val containerColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    }
                    val borderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.outline
                        isCorrectOption -> MaterialTheme.colorScheme.tertiary
                        isSelected -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                    val badgeColor = when {
                        !isAnswered -> subject.color.copy(alpha = 0.14f)
                        isCorrectOption -> MaterialTheme.colorScheme.tertiary
                        isSelected -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeTextColor = when {
                        !isAnswered -> subject.color
                        isCorrectOption || isSelected -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(if (isAnswered && (isCorrectOption || isSelected)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !isAnswered) {
                                selectedOption = idx
                                if (idx == question.indeksSakte) {
                                    correctCount++
                                    soundManager.playCorrect()
                                } else {
                                    soundManager.playWrong()
                                }
                            }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = badgeColor,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = badgeTextColor
                                    )
                                }
                            }

                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            if (isAnswered && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Përgjigje e saktë",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            } else if (isAnswered && isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = "Përgjigje e gabuar",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isAnswered,
                enter = fadeIn() + slideInVertically { it / 4 }
            ) {
                val answeredCorrectly = selectedOption == question.indeksSakte
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (answeredCorrectly) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (answeredCorrectly) "🎉 Bravo! Përgjigje e saktë (+5 ⭐)" else "💡 Shpjegimi:",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (answeredCorrectly) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                            Text(
                                text = question.shpjegimi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (answeredCorrectly) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            soundManager.playTap()
                            if (currentIndex < questions.lastIndex) {
                                currentIndex++
                                selectedOption = null
                            } else {
                                showResults = true
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = subject.color),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            text = if (currentIndex < questions.lastIndex) "Pyetja Tjetër" else "Shiko Rezultatin",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun QuizResultView(
    subjectColor: Color,
    title: String,
    emoji: String,
    scoreLabel: String,
    starsEarned: Long,
    bonusApplied: Boolean,
    onReplay: () -> Unit,
    onFinish: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ConfettiOverlay(modifier = Modifier.fillMaxSize())

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = emoji, fontSize = 54.sp)
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = scoreLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "+$starsEarned ⭐ Yje të Fituar!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (bonusApplied) {
                            Text(
                                text = "Përfshin +5 ⭐ bonus për rezultat të lartë!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Button(
                    onClick = onFinish,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = subjectColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("result_finish_button")
                ) {
                    Text(
                        text = "Kthehu te Mësimi",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("result_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Luaj Përsëri", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val angleOffset: Float,
    val sizeDp: Float,
    val color: Color
)

@Composable
internal fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val palette = remember {
        listOf(
            Color(0xFF4F46E5),
            Color(0xFFF59E0B),
            Color(0xFF10B981),
            Color(0xFFE11D48),
            Color(0xFF0EA5E9),
            Color(0xFFA855F7)
        )
    }
    val pieces = remember {
        List(28) { idx ->
            ConfettiPiece(
                xFraction = ((idx * 37 + 13) % 94 + 3) / 100f,
                speed = 0.7f + (idx % 5) * 0.16f,
                angleOffset = (idx * 45f) % 360f,
                sizeDp = (7 + (idx % 4) * 2).toFloat(),
                color = palette[idx % palette.size]
            )
        }
    }

    var progress by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (progress < 90) {
            delay(20L)
            progress++
        }
    }

    val t = (progress / 90f).coerceIn(0f, 1f)
    if (t >= 1f) return

    Canvas(modifier = modifier) {
        val alpha = (1f - t).coerceIn(0f, 1f)
        pieces.forEach { piece ->
            val y = t * piece.speed * size.height * 0.95f
            val drift = sin(t * 2.0 * PI + piece.angleOffset).toFloat() * 18.dp.toPx()
            val x = piece.xFraction * size.width + drift
            val s = piece.sizeDp.dp.toPx()
            rotate(degrees = piece.angleOffset + t * 420f, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color.copy(alpha = alpha),
                    topLeft = Offset(x - s / 2f, y - s / 2f),
                    size = Size(s, s * 0.65f)
                )
            }
        }
    }
}
