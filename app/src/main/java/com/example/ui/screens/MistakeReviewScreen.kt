package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.SmartTutorRepository
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CurriculumRepository
import com.example.data.QuizQuestion
import com.example.data.Subject
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class MistakeEntry(
    val key: String,
    val subject: Subject,
    val sourceTitle: String,
    val question: QuizQuestion
)

private fun resolveMistakeEntries(keys: Set<String>): List<MistakeEntry> {
    return keys.sorted().mapNotNull { key ->
        val parts = key.split(":")
        if (parts.size != 3) return@mapNotNull null
        val kind = parts[0]
        val itemId = parts[1]
        val qIdx = parts[2].toIntOrNull() ?: return@mapNotNull null
        when (kind) {
            "quiz" -> {
                val found = CurriculumRepository.findLesson(itemId) ?: return@mapNotNull null
                val q = found.second.kuizi.getOrNull(qIdx) ?: return@mapNotNull null
                MistakeEntry(key, found.first, found.second.titulli, q)
            }
            "assess" -> {
                val found = CurriculumRepository.findAssessment(itemId) ?: return@mapNotNull null
                val q = found.second.questions.getOrNull(qIdx) ?: return@mapNotNull null
                MistakeEntry(key, found.first, found.second.title, q)
            }
            else -> null
        }
    }
}

@Composable
fun MistakeReviewScreen(
    mistakeKeys: Set<String>,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository? = null,
    onMistakeSolved: (questionKey: String, bonusStars: Long) -> Unit,
    onAiPracticeCompleted: (bonusStars: Long) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val tts = rememberTextToSpeechHelper()
    val entries = remember(mistakeKeys) { resolveMistakeEntries(mistakeKeys) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember(currentIdx, entries.size) { mutableStateOf<Int?>(null) }
    var resolvedThisSession by remember { mutableIntStateOf(0) }

    var aiGenerating by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiTitle by remember { mutableStateOf<String?>(null) }
    var aiQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var aiAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var aiRewarded by remember { mutableStateOf(false) }

    if (entries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("mistake_review_empty"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = if (resolvedThisSession > 0) "🌟" else "🎉", fontSize = 52.sp)
                    Text(
                        text = if (resolvedThisSession > 0) {
                            "Bravo! I rregullove të gjitha gabimet!"
                        } else {
                            "Asnjë gabim për përsëritje!"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (resolvedThisSession > 0) {
                            "Zgjidhe $resolvedThisSession pyetje dhe fitove +${resolvedThisSession * 3} ⭐ bonus!"
                        } else {
                            "Kur të gabosh ndonjë pyetje në kuize ose teste, ajo do të ruhet këtu që ta ushtrosh përsëri."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            soundManager.playTap()
                            onBack()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Kthehu", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val safeIdx = currentIdx.coerceIn(0, entries.lastIndex)
    val active = entries[safeIdx]
    val q = active.question
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption == q.indeksSakte

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mistake_review_screen"),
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
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🔄", fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Përsërit Gabimet (${entries.size} pyetje)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Zgjidh saktë për ta fshirë gabimin dhe fito +3 ⭐!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, active.subject.color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = active.subject.bgLight) {
                            Text(
                                text = "${active.subject.emoji} ${active.subject.emri}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = active.subject.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        SpeakQuestionButton(
                            tts = tts,
                            tag = "mistake_${active.key}",
                            speechText = TextToSpeechHelper.buildQuestionSpeechText(q.pyetja, q.alternativat),
                            accentColor = active.subject.color,
                            soundManager = soundManager,
                            testTagName = "mistake_tts_btn"
                        )
                    }
                    Text(
                        text = active.sourceTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = q.pyetja,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            q.alternativat.forEachIndexed { idx, opt ->
                val isOptCorrect = idx == q.indeksSakte
                val isOptSelected = selectedOption == idx
                val containerColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isOptCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                    isOptSelected -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline
                    isOptCorrect -> MaterialTheme.colorScheme.tertiary
                    isOptSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    border = BorderStroke(if (isAnswered && (isOptCorrect || isOptSelected)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !isAnswered) {
                            tts.stop()
                            selectedOption = idx
                            if (idx == q.indeksSakte) {
                                soundManager.playCorrect(1)
                            } else {
                                soundManager.playWrong()
                            }
                        }
                        .testTag("mistake_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = active.subject.color
                        )
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isOptCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Saktë", tint = MaterialTheme.colorScheme.tertiary)
                        } else if (isAnswered && isOptSelected) {
                            Icon(Icons.Rounded.Cancel, contentDescription = "Gabim", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isAnswered, enter = fadeIn()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isCorrect) "🎉 Saktë! Pyetja u zgjidh!" else "💡 Shpjegimi:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(text = q.shpjegimi, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (isCorrect) {
                        Button(
                            onClick = {
                                soundManager.playStarPop()
                                resolvedThisSession++
                                selectedOption = null
                                onMistakeSolved(active.key, 3L)
                                if (currentIdx >= entries.lastIndex) currentIdx = 0
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = active.subject.color),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("mistake_claim_next_btn")
                        ) {
                            Text("✅ Ruaj Suksesin (+3 ⭐)", fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                soundManager.playTap()
                                selectedOption = null
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Provo përsëri")
                        }
                    }
                }
            }

            if (tutorRepository != null) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mësuesi AI mbi Gabimet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Gjenero 3 ushtrime të reja të ngjashme për t'u stërvitur (+5 ⭐)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = {
                                soundManager.playTap()
                                aiGenerating = true
                                aiError = null
                                aiAnswers = emptyMap()
                                aiRewarded = false
                                scope.launch {
                                    try {
                                        val samples = entries.map { it.subject.emri to it.question.pyetja }
                                        val (title, generated) = tutorRepository.generateMistakeBasedPractice(samples)
                                        aiTitle = title
                                        aiQuestions = generated
                                        soundManager.playCelebration()
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        aiError = e.localizedMessage ?: "Nuk u gjeneruan dot ushtrimet AI."
                                    } finally {
                                        aiGenerating = false
                                    }
                                }
                            },
                            enabled = !aiGenerating,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("mistake_ai_generate_btn")
                        ) {
                            if (aiGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("Po krijohen 3 pyetje të ngjashme...")
                            } else {
                                Text("🤖 Gjenero 3 Ushtrime të Ngjashme me AI", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (aiError != null) {
                            Text(
                                text = aiError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (aiQuestions.isNotEmpty()) {
                            Text(
                                text = "✨ ${aiTitle.orEmpty()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            aiQuestions.forEachIndexed { qIdx, aiQ ->
                                val picked = aiAnswers[qIdx]
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${qIdx + 1}. ${aiQ.pyetja}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        aiQ.alternativat.forEachIndexed { altIdx, altText ->
                                            val right = altIdx == aiQ.indeksSakte
                                            val chosen = picked == altIdx
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = when {
                                                    picked == null -> MaterialTheme.colorScheme.surfaceVariant
                                                    right -> MaterialTheme.colorScheme.tertiaryContainer
                                                    chosen -> MaterialTheme.colorScheme.errorContainer
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable(enabled = picked == null) {
                                                        aiAnswers = aiAnswers + (qIdx to altIdx)
                                                        if (right) soundManager.playCorrect(1) else soundManager.playWrong()
                                                        if (aiAnswers.size == aiQuestions.size && !aiRewarded) {
                                                            aiRewarded = true
                                                            val score = aiQuestions.indices.count { i ->
                                                                aiAnswers[i] == aiQuestions[i].indeksSakte
                                                            }
                                                            val stars = if (score >= 2) 5L else 3L
                                                            soundManager.playVictoryFanfare(score >= 2)
                                                            onAiPracticeCompleted(stars)
                                                        }
                                                    }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.CenterStart,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                ) {
                                                    Text(altText, style = MaterialTheme.typography.bodyMedium)
                                                }
                                            }
                                        }
                                        if (picked != null) {
                                            Text(
                                                text = "💡 ${aiQ.shpjegimi}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
