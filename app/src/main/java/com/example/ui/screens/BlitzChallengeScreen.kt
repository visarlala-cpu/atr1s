package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CurriculumRepository
import com.example.data.QuizQuestion
import com.example.ui.components.AutoReadToggleChip
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class BlitzPhase { READY, RUNNING, FINISHED }

@Composable
fun BlitzChallengeScreen(
    personalHighScore: Int,
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onBlitzFinished: (score: Int, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val scope = rememberCoroutineScope()
    var phase by rememberSaveable { mutableStateOf(BlitzPhase.READY) }
    var selectedSubjectId by rememberSaveable { mutableStateOf("all") }

    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var qIndex by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var bonusTimeVisible by remember { mutableStateOf(false) }
    var rewardRecorded by remember { mutableStateOf(false) }
    var isNewRecord by remember { mutableStateOf(false) }

    fun startBlitz() {
        soundManager.playTap()
        val pool = if (selectedSubjectId == "all") {
            CurriculumRepository.subjects.flatMap { it.allLessons }.flatMap { it.kuizi }
        } else {
            CurriculumRepository.findSubject(selectedSubjectId)?.allLessons?.flatMap { it.kuizi }
                ?: CurriculumRepository.subjects.flatMap { it.allLessons }.flatMap { it.kuizi }
        }
        questions = pool.shuffled()
        qIndex = 0
        timeLeft = 60
        score = 0
        streak = 0
        correctCount = 0
        selectedOption = null
        bonusTimeVisible = false
        rewardRecorded = false
        isNewRecord = false
        phase = BlitzPhase.RUNNING
    }

    LaunchedEffect(phase) {
        if (phase == BlitzPhase.RUNNING) {
            while (timeLeft > 0 && phase == BlitzPhase.RUNNING) {
                delay(1000L)
                timeLeft = (timeLeft - 1).coerceAtLeast(0)
                if (timeLeft in 1..10) {
                    soundManager.playTimerTick()
                }
            }
            if (timeLeft <= 0 && phase == BlitzPhase.RUNNING) {
                phase = BlitzPhase.FINISHED
            }
        }
    }

    when (phase) {
        BlitzPhase.READY -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⚡ 60 Sekonda Rrufe",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Përgjigju sa më shpejt brenda 60 sekondave! Çdo përgjigje e saktë shton +2 sekonda dhe rrit shumëfishuesin x2 / x3!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "🏆 Rekordi yt personal: $personalHighScore pikë",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Zgjidh Lëndën:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSubjectId == "all",
                        onClick = {
                            soundManager.playTap()
                            selectedSubjectId = "all"
                        },
                        label = { Text("🌟 Të gjitha lëndët") }
                    )
                    CurriculumRepository.subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubjectId == subj.id,
                            onClick = {
                                soundManager.playTap()
                                selectedSubjectId = subj.id
                            },
                            label = { Text("${subj.emoji} ${subj.emri}") }
                        )
                    }
                }

                Button(
                    onClick = { startBlitz() },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("blitz_start_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("⚡ Fillo Sfidën 60s!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        BlitzPhase.RUNNING -> {
            val question = questions.getOrNull(qIndex % questions.size.coerceAtLeast(1))
            if (question == null) {
                phase = BlitzPhase.FINISHED
                return
            }
            val multiplier = when {
                streak >= 6 -> 3
                streak >= 3 -> 2
                else -> 1
            }
            val speechTag = "blitz_q_$qIndex"
            LaunchedEffect(qIndex, autoReadQuestions, phase) {
                if (autoReadQuestions && phase == BlitzPhase.RUNNING && selectedOption == null) {
                    tts.speak(TextToSpeechHelper.prepareForSpeech(question.pyetja), tag = speechTag)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (timeLeft <= 10) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (bonusTimeVisible) "⏱️ ${timeLeft}s (+2s!)" else "⏱️ ${timeLeft}s",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (timeLeft <= 10) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    if (multiplier > 1) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "🔥 x$multiplier",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "💎 $score pikë",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            if (onToggleAutoRead != null) {
                                AutoReadToggleChip(
                                    enabled = autoReadQuestions,
                                    onToggle = {
                                        if (autoReadQuestions) tts.stop()
                                        onToggleAutoRead()
                                    },
                                    testTagName = "blitz_auto_read_toggle"
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            SpeakQuestionButton(
                                tts = tts,
                                tag = speechTag,
                                speechText = question.pyetja,
                                soundManager = soundManager,
                                testTagName = "blitz_tts_button"
                            )
                        }
                        Text(
                            text = question.pyetja,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                question.alternativat.forEachIndexed { idx, opt ->
                    val isCorrect = idx == question.indeksSakte
                    val isSelected = selectedOption == idx
                    val bg = when {
                        selectedOption == null -> MaterialTheme.colorScheme.surface
                        isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = selectedOption == null) {
                                tts.stop()
                                selectedOption = idx
                                if (isCorrect) {
                                    streak++
                                    correctCount++
                                    val mult = when {
                                        streak >= 6 -> 3
                                        streak >= 3 -> 2
                                        else -> 1
                                    }
                                    score += 10 * mult
                                    timeLeft = (timeLeft + 2).coerceAtMost(99)
                                    soundManager.playCorrect(streak)
                                    bonusTimeVisible = true
                                } else {
                                    streak = 0
                                    soundManager.playWrong()
                                }
                                scope.launch {
                                    delay(420L)
                                    bonusTimeVisible = false
                                    if (phase == BlitzPhase.RUNNING) {
                                        selectedOption = null
                                        qIndex++
                                    }
                                }
                            }
                            .testTag("blitz_option_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        BlitzPhase.FINISHED -> {
            val starsEarned = (score / 10L).coerceIn(4L, 30L)
            LaunchedEffect(phase) {
                if (!rewardRecorded) {
                    rewardRecorded = true
                    isNewRecord = score > personalHighScore
                    soundManager.playVictoryFanfare(highScore = score >= 50 || isNewRecord)
                    onBlitzFinished(score, starsEarned)
                }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ConfettiOverlay(modifier = Modifier.fillMaxSize())
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = if (isNewRecord) "🏆" else "⚡", fontSize = 52.sp)
                        Text(
                            text = if (isNewRecord) "REKORD I RI PERSONAL!" else "Koha Mbaroi!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "$score pikë • $correctCount përgjigje të sakta",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "+$starsEarned ⭐ Yje të Fituar!",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Button(
                            onClick = { startBlitz() },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Luaj Përsëri")
                        }
                        OutlinedButton(
                            onClick = {
                                soundManager.playTap()
                                onBack()
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Kthehu te Lëndët")
                        }
                    }
                }
            }
        }
    }
}
