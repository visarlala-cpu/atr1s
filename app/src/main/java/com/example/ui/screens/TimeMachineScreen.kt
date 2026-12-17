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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.StudentExtrasState
import com.example.data.TimeEraStop
import com.example.data.TimeMachineCatalog
import com.example.ui.components.SpeakQuestionButton

@Composable
fun TimeMachineScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onClaimEra: (TimeEraStop) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val eras = TimeMachineCatalog.eras
    var selectedEraIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedEra = eras[selectedEraIndex.coerceIn(0, eras.lastIndex)]
    val claimedIds = extras.claimedTimeEraIds
    val solvedCount = eras.count { it.id in claimedIds }
    val progress = (solvedCount.toFloat() / eras.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("time_machine_screen")
    ) {
        item {
            TimePortalHeroCard(
                solvedCount = solvedCount,
                totalEras = eras.size,
                progress = progress,
                activeEra = selectedEra
            )
        }

        item {
            Text(
                text = "⏳ Zgjidh Epokën në Boshtin e Kohës:",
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
                eras.forEachIndexed { idx, era ->
                    val isSelected = idx == selectedEraIndex
                    val isClaimed = era.id in claimedIds
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isSelected -> Color(era.accentHex)
                                isClaimed -> Color(0xFFDCFCE7)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(era.accentHex) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                tts.stop()
                                soundManager.playTap()
                                selectedEraIndex = idx
                            }
                            .testTag("time_era_chip_${era.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(text = if (isClaimed) "${era.emoji} ✓" else era.emoji, fontSize = 22.sp)
                            Text(
                                text = era.yearLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                            )
                            Text(
                                text = era.eraLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            EraCapsuleCard(
                era = selectedEra,
                tts = tts,
                soundManager = soundManager
            )
        }

        item {
            EraChallengeCard(
                era = selectedEra,
                alreadyClaimed = selectedEra.id in claimedIds,
                tts = tts,
                soundManager = soundManager,
                onClaim = { onClaimEra(selectedEra) }
            )
        }
    }
}

@Composable
private fun TimePortalHeroCard(
    solvedCount: Int,
    totalEras: Int,
    progress: Float,
    activeEra: TimeEraStop
) {
    val infiniteTransition = rememberInfiniteTransition(label = "portal_spin")
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "portal_angle"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF0F766E))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(64.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        rotate(spin) {
                            drawCircle(
                                color = Color(0xFFFDE68A).copy(alpha = 0.65f),
                                radius = size.minDimension * 0.46f,
                                style = Stroke(width = 4f)
                            )
                            drawCircle(
                                color = Color(0xFF38BDF8),
                                radius = 5f,
                                center = Offset(size.width / 2f, size.height * 0.06f)
                            )
                        }
                    }
                    Text(activeEra.emoji, fontSize = 28.sp)
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "⏳ Makina e Kohës",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Udhëto nëpër 5 epoka historike dhe fito vula ari ($solvedCount/$totalEras)!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = Color(0xFFFBBF24),
                trackColor = Color.White.copy(alpha = 0.25f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 8.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun EraCapsuleCard(
    era: TimeEraStop,
    tts: com.example.audio.TextToSpeechHelper,
    soundManager: SoundManager
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(era.bgHex)),
        border = BorderStroke(1.5.dp, Color(era.accentHex).copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                    Text(era.emoji, fontSize = 30.sp)
                    Column {
                        Text(
                            text = "${era.title} (${era.yearLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = era.keyFigures,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(era.accentHex)
                        )
                    }
                }
                SpeakQuestionButton(
                    tts = tts,
                    tag = "era_story_${era.id}",
                    speechText = "${era.title}. ${era.story}",
                    accentColor = Color(era.accentHex),
                    soundManager = soundManager,
                    testTagName = "era_story_tts_button"
                )
            }

            Text(
                text = era.story,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF1E293B)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🏺 Kurioziteti i Epokës: ${era.artifactFact}",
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
private fun EraChallengeCard(
    era: TimeEraStop,
    alreadyClaimed: Boolean,
    tts: com.example.audio.TextToSpeechHelper,
    soundManager: SoundManager,
    onClaim: () -> Unit
) {
    var pickedIdx by remember(era.id) { mutableIntStateOf(-1) }
    var wrongTried by remember(era.id) { mutableStateOf(false) }
    val speechText = remember(era.id) {
        TextToSpeechHelper.buildQuestionSpeechText(era.challenge.question, era.challenge.options)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alreadyClaimed) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, Color(era.accentHex).copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧭 Sfida e Epokës",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SpeakQuestionButton(
                        tts = tts,
                        tag = "era_quiz_${era.id}",
                        speechText = speechText,
                        accentColor = Color(era.accentHex),
                        soundManager = soundManager,
                        testTagName = "era_quiz_tts_button"
                    )
                    Surface(shape = CircleShape, color = Color.White) {
                        Text(
                            text = if (alreadyClaimed) "✅ Vula u mor!" else "+${era.rewardStars} ⭐",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (alreadyClaimed) Color(0xFF15803D) else Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = era.challenge.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )

            era.challenge.options.forEachIndexed { idx, opt ->
                val isCorrect = idx == era.challenge.correctIndex
                val isPicked = pickedIdx == idx
                val bg = when {
                    alreadyClaimed && isCorrect -> Color(0xFF16A34A)
                    isPicked && isCorrect -> Color(0xFF16A34A)
                    isPicked && !isCorrect -> Color(0xFFDC2626)
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
                val fg = if ((alreadyClaimed && isCorrect) || isPicked) Color.White else Color(0xFF0F172A)

                Button(
                    onClick = {
                        tts.stop()
                        pickedIdx = idx
                        if (isCorrect) {
                            wrongTried = false
                            soundManager.playCelebration()
                            if (!alreadyClaimed) {
                                onClaim()
                            }
                        } else {
                            wrongTried = true
                            soundManager.playWrong()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("time_era_opt_${era.id}_$idx")
                ) {
                    Text(opt, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                }
            }

            if (alreadyClaimed || pickedIdx == era.challenge.correctIndex) {
                Text(
                    text = "💡 ${era.challenge.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF15803D)
                )
            } else if (wrongTried) {
                Text(
                    text = "Lexo historinë e epokës sipër dhe provo përsëri!",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB91C1C)
                )
            }
        }
    }
}
