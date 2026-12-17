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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

private enum class DuelPhase { SETUP, PLAYING, FINISHED }

@Composable
fun DuelScreen(
    defaultPlayerOneName: String,
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onDuelCompleted: (starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    var phase by rememberSaveable { mutableStateOf(DuelPhase.SETUP) }
    var p1Name by rememberSaveable { mutableStateOf(defaultPlayerOneName.ifBlank { "Lojtari 1" }) }
    var p2Name by rememberSaveable { mutableStateOf("Shoku im") }
    var p1Avatar by rememberSaveable { mutableStateOf("🦁") }
    var p2Avatar by rememberSaveable { mutableStateOf("🦊") }
    var selectedSubjectId by rememberSaveable { mutableStateOf("all") }

    var matchSeed by remember { mutableIntStateOf(1) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var turnIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var p1Score by rememberSaveable { mutableIntStateOf(0) }
    var p2Score by rememberSaveable { mutableIntStateOf(0) }
    var rewardRecorded by rememberSaveable { mutableStateOf(false) }

    val duelAvatars = remember { listOf("🦁", "🦊", "🦉", "🐼", "🚀", "🦄", "🐸", "🤖") }

    fun startNewMatch() {
        soundManager.playTap()
        val pool = if (selectedSubjectId == "all") {
            CurriculumRepository.subjects.flatMap { it.allLessons }.flatMap { it.kuizi }
        } else {
            CurriculumRepository.findSubject(selectedSubjectId)?.allLessons?.flatMap { it.kuizi }
                ?: CurriculumRepository.subjects.flatMap { it.allLessons }.flatMap { it.kuizi }
        }
        questions = pool.shuffled().take(10)
        turnIndex = 0
        selectedOption = null
        p1Score = 0
        p2Score = 0
        rewardRecorded = false
        matchSeed++
        phase = DuelPhase.PLAYING
    }

    when (phase) {
        DuelPhase.SETUP -> {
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
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "⚔️ Duel me Shokun (2 Lojtarë)",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Luani me radhë në të njëjtin telefon! Nga 5 pyetje për secilin lojtar (10 pyetje gjithsej).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                PlayerSetupCard(
                    label = "Lojtari 1",
                    name = p1Name,
                    onNameChange = { p1Name = it.take(20) },
                    selectedAvatar = p1Avatar,
                    avatars = duelAvatars,
                    onAvatarSelect = {
                        soundManager.playTap()
                        p1Avatar = it
                    }
                )

                PlayerSetupCard(
                    label = "Lojtari 2",
                    name = p2Name,
                    onNameChange = { p2Name = it.take(20) },
                    selectedAvatar = p2Avatar,
                    avatars = duelAvatars,
                    onAvatarSelect = {
                        soundManager.playTap()
                        p2Avatar = it
                    }
                )

                Text(
                    text = "Zgjidh Lëndën e Duelit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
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
                    onClick = { startNewMatch() },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("duel_start_button")
                ) {
                    Text("⚔️ Fillo Duelin Tani!", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        DuelPhase.PLAYING -> {
            val question = questions.getOrNull(turnIndex)
            if (question == null) {
                phase = DuelPhase.FINISHED
                return
            }
            val isPlayerOneTurn = turnIndex % 2 == 0
            val activeName = if (isPlayerOneTurn) p1Name.ifBlank { "Lojtari 1" } else p2Name.ifBlank { "Lojtari 2" }
            val activeEmoji = if (isPlayerOneTurn) p1Avatar else p2Avatar
            val roundNum = (turnIndex / 2) + 1
            val isAnswered = selectedOption != null
            val speechTag = "duel_q_$turnIndex"
            val speechText = remember(question) {
                TextToSpeechHelper.buildQuestionSpeechText(question.pyetja, question.alternativat)
            }
            LaunchedEffect(turnIndex, autoReadQuestions, phase) {
                if (autoReadQuestions && phase == DuelPhase.PLAYING && !isAnswered) {
                    tts.speak(speechText, tag = speechTag)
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreBannerCard(
                        name = p1Name.ifBlank { "Lojtari 1" },
                        emoji = p1Avatar,
                        score = p1Score,
                        isActive = isPlayerOneTurn,
                        modifier = Modifier.weight(1f)
                    )
                    ScoreBannerCard(
                        name = p2Name.ifBlank { "Lojtari 2" },
                        emoji = p2Avatar,
                        score = p2Score,
                        isActive = !isPlayerOneTurn,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Raundi $roundNum/5 • Radha e: $activeEmoji $activeName",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                    )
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
                                    testTagName = "duel_auto_read_toggle"
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                            SpeakQuestionButton(
                                tts = tts,
                                tag = speechTag,
                                speechText = speechText,
                                soundManager = soundManager,
                                testTagName = "duel_tts_button"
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
                        !isAnswered -> MaterialTheme.colorScheme.surface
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
                            .clickable(enabled = !isAnswered) {
                                tts.stop()
                                selectedOption = idx
                                if (isCorrect) {
                                    soundManager.playCorrect(1)
                                    if (isPlayerOneTurn) p1Score += 10 else p2Score += 10
                                } else {
                                    soundManager.playWrong()
                                }
                            }
                            .testTag("duel_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (isAnswered && isCorrect) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "E saktë",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                if (isAnswered) {
                    Button(
                        onClick = {
                            soundManager.playTap()
                            if (turnIndex < questions.lastIndex) {
                                turnIndex++
                                selectedOption = null
                            } else {
                                phase = DuelPhase.FINISHED
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("duel_next_button")
                    ) {
                        Text(if (turnIndex < questions.lastIndex) "Kalo te Lojtari Tjetër" else "Shiko Fituesin 🏆")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        DuelPhase.FINISHED -> {
            LaunchedEffect(matchSeed) {
                if (!rewardRecorded) {
                    rewardRecorded = true
                    soundManager.playVictoryFanfare(highScore = true)
                    onDuelCompleted(15L)
                }
            }

            val resultHeadline = when {
                p1Score > p2Score -> "🏆 Fitoi $p1Avatar ${p1Name.ifBlank { "Lojtari 1" }}!"
                p2Score > p1Score -> "🏆 Fitoi $p2Avatar ${p2Name.ifBlank { "Lojtari 2" }}!"
                else -> "🤝 Barazim Fantastik!"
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = "⚔️", fontSize = 48.sp)
                        Text(
                            text = resultHeadline,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ScoreBannerCard(p1Name.ifBlank { "Lojtari 1" }, p1Avatar, p1Score, p1Score >= p2Score, Modifier.weight(1f))
                            ScoreBannerCard(p2Name.ifBlank { "Lojtari 2" }, p2Avatar, p2Score, p2Score >= p1Score, Modifier.weight(1f))
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "+15 ⭐ Yje Bonus për pjesëmarrjen në Duel!",
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Button(
                            onClick = { startNewMatch() },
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

@Composable
private fun PlayerSetupCard(
    label: String,
    name: String,
    onNameChange: (String) -> Unit,
    selectedAvatar: String,
    avatars: List<String>,
    onAvatarSelect: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                label = { Text("Emri") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                avatars.forEach { emoji ->
                    Surface(
                        shape = CircleShape,
                        color = if (emoji == selectedAvatar) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = if (emoji == selectedAvatar) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onAvatarSelect(emoji) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreBannerCard(
    name: String,
    emoji: String,
    score: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(emoji, fontSize = 24.sp)
            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text("$score pikë", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
