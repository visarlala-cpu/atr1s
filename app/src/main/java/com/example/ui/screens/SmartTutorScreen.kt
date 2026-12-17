package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiMediaRepository
import com.example.ai.InteractiveStoryQuest
import com.example.ai.SmartTutorRepository
import com.example.ai.TutorChatMessage
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberAiAudioPlayer
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CurriculumRepository
import com.example.data.QuizQuestion
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SmartTutorScreen(
    studentName: String,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository,
    aiMediaRepository: AiMediaRepository? = null,
    mistakeSamples: List<Pair<String, String>> = emptyList(),
    onPracticeQuizCompleted: (starsEarned: Long) -> Unit,
    onStoryQuestCompleted: (starsEarned: Long) -> Unit = onPracticeQuizCompleted,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSubjectId by rememberSaveable { mutableStateOf("matematike") }
    val selectedSubject = remember(selectedSubjectId) {
        CurriculumRepository.findSubject(selectedSubjectId) ?: CurriculumRepository.subjects.first()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 0
                },
                text = { Text("💬 Pyet") },
                modifier = Modifier.testTag("tutor_tab_chat")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 1
                },
                text = { Text("✨ Ushtrime") },
                modifier = Modifier.testTag("tutor_tab_practice")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 2
                },
                text = { Text("📖 Përrallë AI") },
                modifier = Modifier.testTag("tutor_tab_story")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CurriculumRepository.subjects.forEach { subj ->
                FilterChip(
                    selected = subj.id == selectedSubjectId,
                    onClick = {
                        soundManager.playTap()
                        selectedSubjectId = subj.id
                    },
                    label = { Text("${subj.emoji} ${subj.emri}") }
                )
            }
        }

        when (selectedTab) {
            0 -> TutorChatTab(
                studentName = studentName,
                subjectName = selectedSubject.emri,
                soundManager = soundManager,
                tutorRepository = tutorRepository,
                aiMediaRepository = aiMediaRepository
            )
            1 -> TutorPracticeGeneratorTab(
                subjectName = selectedSubject.emri,
                mistakeSamples = mistakeSamples,
                soundManager = soundManager,
                tutorRepository = tutorRepository,
                onPracticeQuizCompleted = onPracticeQuizCompleted
            )
            else -> TutorInteractiveStoryTab(
                subjectName = selectedSubject.emri,
                soundManager = soundManager,
                tutorRepository = tutorRepository,
                onStoryQuestCompleted = onStoryQuestCompleted
            )
        }
    }
}

@Composable
private fun TutorChatTab(
    studentName: String,
    subjectName: String,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository,
    aiMediaRepository: AiMediaRepository?
) {
    val scope = rememberCoroutineScope()
    val tts = rememberTextToSpeechHelper()
    val aiAudioPlayer = rememberAiAudioPlayer()
    var activeVoiceMsgId by remember { mutableStateOf<String?>(null) }
    val messages = remember {
        mutableStateListOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "Përshëndetje $studentName! 👋 Unë jam Ndihmësi yt i Mësimit. Më pyet çdo gjë për $subjectName ose lëndët e tjera të klasës së 4-t dhe ta shpjegoj hap pas hapi!"
            )
        )
    }
    var inputText by rememberSaveable { mutableStateOf("") }
    var streamingText by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickPrompts = remember(subjectName) {
        listOf(
            "Shpjegomë një koncept të rëndësishëm te $subjectName",
            "Jepmë një shembull të thjeshtë për $subjectName",
            "Më trego një hile për ta mbajtur mend më lehtë"
        )
    }

    fun sendQuestion(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || isLoading) return
        soundManager.playTap()
        errorMessage = null
        val historySnapshot = messages.toList()
        messages += TutorChatMessage("u_${System.currentTimeMillis()}", isUser = true, text = clean)
        inputText = ""
        isLoading = true
        streamingText = ""

        scope.launch {
            try {
                val reply = tutorRepository.streamTutorChat(
                    history = historySnapshot,
                    userMessage = clean,
                    subjectFocus = subjectName,
                    onPartialUpdate = { partial -> streamingText = partial }
                )
                streamingText = null
                messages += TutorChatMessage("m_${System.currentTimeMillis()}", isUser = false, text = reply)
                soundManager.playStarPop()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                streamingText = null
                errorMessage = e.localizedMessage ?: "Lidhja me Ndihmësin dështoi. Provo përsëri."
            } finally {
                isLoading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                OutlinedButton(
                    onClick = { sendQuestion(prompt) },
                    enabled = !isLoading,
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(prompt, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                TutorMessageBubble(
                    isUser = msg.isUser,
                    text = msg.text,
                    isSpeaking = tts.isSpeakingTag(msg.id),
                    isAiVoiceLoading = activeVoiceMsgId == msg.id,
                    hasAiVoice = aiMediaRepository != null,
                    onSpeakClick = {
                        aiAudioPlayer.stop()
                        tts.speakOrStop(msg.text, tag = msg.id)
                    },
                    onAiSpeakClick = {
                        if (aiAudioPlayer.isPlaying) {
                            aiAudioPlayer.stop()
                            return@TutorMessageBubble
                        }
                        if (aiMediaRepository == null || activeVoiceMsgId != null) return@TutorMessageBubble
                        tts.stop()
                        errorMessage = null
                        activeVoiceMsgId = msg.id
                        scope.launch {
                            try {
                                val audio = aiMediaRepository.synthesizeNaturalSpeech(msg.text)
                                aiAudioPlayer.playAudio(audio.bytes, audio.mimeType)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                errorMessage = e.localizedMessage ?: "Zëri AI nuk u gjenerua dot."
                            } finally {
                                activeVoiceMsgId = null
                            }
                        }
                    }
                )
            }

            if (isLoading) {
                item(key = "streaming") {
                    val liveText = streamingText
                    if (liveText.isNullOrBlank()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp))
                                Text("Po përgatis shpjegimin...")
                            }
                        }
                    } else {
                        TutorMessageBubble(
                            isUser = false,
                            text = liveText,
                            isSpeaking = false,
                            onSpeakClick = {}
                        )
                    }
                }
            }

            if (errorMessage != null) {
                item(key = "error") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Shkruaj pyetjen tënde...") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutor_chat_input")
            )
            Button(
                onClick = { sendQuestion(inputText) },
                enabled = !isLoading && inputText.isNotBlank(),
                shape = CircleShape,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("tutor_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Dërgo pyetjen"
                )
            }
        }
    }
}

@Composable
private fun TutorMessageBubble(
    isUser: Boolean,
    text: String,
    isSpeaking: Boolean,
    isAiVoiceLoading: Boolean = false,
    hasAiVoice: Boolean = false,
    onSpeakClick: () -> Unit,
    onAiSpeakClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = if (!isUser) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)) else null,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isUser) {
                    Text("🤖", fontSize = 20.sp)
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.weight(1f)
                )
                if (!isUser && text.isNotBlank()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = onSpeakClick) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Dëgjo përgjigjen"
                            )
                        }
                        if (hasAiVoice) {
                            IconButton(
                                onClick = onAiSpeakClick,
                                enabled = !isAiVoiceLoading
                            ) {
                                if (isAiVoiceLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Dëgjo me Zërin AI",
                                        tint = MaterialTheme.colorScheme.primary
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

@Composable
private fun TutorPracticeGeneratorTab(
    subjectName: String,
    mistakeSamples: List<Pair<String, String>>,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository,
    onPracticeQuizCompleted: (starsEarned: Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    val tts = rememberTextToSpeechHelper()
    var topicInput by rememberSaveable { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var generatedTitle by remember { mutableStateOf<String?>(null) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var rewardClaimed by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null)
                        Text(
                            text = "Ushtrime të Personalizuara ($subjectName)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        singleLine = true,
                        label = { Text("Tema ku do të ushtrohesh (p.sh. Thyesat, Folja)") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutor_topic_input")
                    )
                    Button(
                        onClick = {
                            soundManager.playTap()
                            isGenerating = true
                            errorMsg = null
                            answers = emptyMap()
                            rewardClaimed = false
                            scope.launch {
                                try {
                                    val (title, generated) = tutorRepository.generateCustomPracticeQuiz(
                                        subjectName = subjectName,
                                        topicFocus = topicInput
                                    )
                                    generatedTitle = title
                                    questions = generated
                                    soundManager.playCelebration()
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    errorMsg = e.localizedMessage ?: "Nuk u gjeneruan ushtrimet. Provo përsëri."
                                } finally {
                                    isGenerating = false
                                }
                            }
                        },
                        enabled = !isGenerating,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tutor_generate_quiz_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Po gjenerohen 3 pyetje të reja...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gjenero 3 Pyetje Praktike")
                        }
                    }

                    if (mistakeSamples.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                soundManager.playTap()
                                isGenerating = true
                                errorMsg = null
                                answers = emptyMap()
                                rewardClaimed = false
                                scope.launch {
                                    try {
                                        val (title, generated) = tutorRepository.generateMistakeBasedPractice(mistakeSamples)
                                        generatedTitle = title
                                        questions = generated
                                        soundManager.playCelebration()
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        errorMsg = e.localizedMessage ?: "Nuk u gjeneruan ushtrimet mbi gabimet."
                                    } finally {
                                        isGenerating = false
                                    }
                                }
                            },
                            enabled = !isGenerating,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tutor_mistake_practice_btn")
                        ) {
                            Text("🔄 Ushtrime mbi Gabimet e Mia (${mistakeSamples.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (errorMsg != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        if (questions.isNotEmpty()) {
            item {
                Text(
                    text = "📝 ${generatedTitle.orEmpty()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(questions.indices.toList()) { qIdx ->
                val q = questions[qIdx]
                val chosen = answers[qIdx]
                Card(
                    shape = RoundedCornerShape(20.dp),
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${qIdx + 1}. ${q.pyetja}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            SpeakQuestionButton(
                                tts = tts,
                                tag = "practice_q_$qIdx",
                                speechText = TextToSpeechHelper.buildQuestionSpeechText(q.pyetja, q.alternativat),
                                soundManager = soundManager,
                                testTagName = "tutor_practice_tts_$qIdx"
                            )
                        }
                        q.alternativat.forEachIndexed { altIdx, altText ->
                            val isCorrect = altIdx == q.indeksSakte
                            val isPicked = chosen == altIdx
                            val bgColor = when {
                                chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                                isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                isPicked -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = chosen == null) {
                                        tts.stop()
                                        answers = answers + (qIdx to altIdx)
                                        if (isCorrect) {
                                            soundManager.playCorrect(1)
                                        } else {
                                            soundManager.playWrong()
                                        }
                                        if (answers.size == questions.size && !rewardClaimed) {
                                            rewardClaimed = true
                                            val rightCount = questions.indices.count { i ->
                                                answers[i] == questions[i].indeksSakte
                                            }
                                            val stars = (rightCount * 5L).coerceAtLeast(3L)
                                            soundManager.playVictoryFanfare(rightCount >= 2)
                                            onPracticeQuizCompleted(stars)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(altText, modifier = Modifier.weight(1f))
                                    if (chosen != null && isCorrect) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "E saktë",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }

                        if (chosen != null) {
                            Text(
                                text = "💡 ${q.shpjegimi}",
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

@Composable
private fun TutorInteractiveStoryTab(
    subjectName: String,
    soundManager: SoundManager,
    tutorRepository: SmartTutorRepository,
    onStoryQuestCompleted: (starsEarned: Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    val tts = rememberTextToSpeechHelper()
    var heroInput by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var storyQuest by remember { mutableStateOf<InteractiveStoryQuest?>(null) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var rewarded by remember { mutableStateOf(false) }

    val quickThemes = listOf("Shqiponja e Malit", "Roboti i Zgjuar", "Ylli i Hënës")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("tutor_story_tab")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📖 Përrallë Interaktive AI ($subjectName)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    OutlinedTextField(
                        value = heroInput,
                        onValueChange = { heroInput = it },
                        singleLine = true,
                        label = { Text("Personazhi ose tema (p.sh. Shqiponja, Dhelpra, Hëna)") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutor_story_hero_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickThemes.forEach { preset ->
                            FilterChip(
                                selected = heroInput == preset,
                                onClick = {
                                    soundManager.playTap()
                                    heroInput = preset
                                },
                                label = { Text(preset) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            soundManager.playTap()
                            tts.stop()
                            isLoading = true
                            errorMsg = null
                            answers = emptyMap()
                            rewarded = false
                            scope.launch {
                                try {
                                    val generated = tutorRepository.generateInteractiveStory(
                                        subjectName = subjectName,
                                        heroOrTheme = heroInput
                                    )
                                    storyQuest = generated
                                    soundManager.playCelebration()
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    errorMsg = e.localizedMessage ?: "Përralla nuk u gjenerua. Provo përsëri."
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tutor_generate_story_btn")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Po shkruhet përralla...")
                        } else {
                            Text("✨ Krijo Përrallë + 2 Pyetje (+5 ⭐)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (errorMsg != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        val activeQuest = storyQuest
        if (activeQuest != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
                                text = "📖 ${activeQuest.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f)
                            )
                            SpeakQuestionButton(
                                tts = tts,
                                tag = "ai_story_read",
                                speechText = "${activeQuest.title}. ${activeQuest.storyText}. Mësimi: ${activeQuest.moralLesson}",
                                soundManager = soundManager,
                                testTagName = "tutor_story_tts_btn"
                            )
                        }
                        Text(
                            text = activeQuest.storyText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "💡 Mesazhi: ${activeQuest.moralLesson}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            items(activeQuest.questions.indices.toList()) { qIdx ->
                val q = activeQuest.questions[qIdx]
                val chosen = answers[qIdx]
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${qIdx + 1}. ${q.pyetja}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        q.alternativat.forEachIndexed { altIdx, altText ->
                            val isCorrect = altIdx == q.indeksSakte
                            val isPicked = chosen == altIdx
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isPicked -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = chosen == null) {
                                        answers = answers + (qIdx to altIdx)
                                        if (isCorrect) soundManager.playCorrect(1) else soundManager.playWrong()
                                        if (answers.size == activeQuest.questions.size && !rewarded) {
                                            rewarded = true
                                            val rightCount = activeQuest.questions.indices.count { i ->
                                                answers[i] == activeQuest.questions[i].indeksSakte
                                            }
                                            val stars = if (rightCount >= 1) 5L else 3L
                                            soundManager.playVictoryFanfare(rightCount == activeQuest.questions.size)
                                            onStoryQuestCompleted(stars)
                                        }
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.CenterStart,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Text(altText)
                                }
                            }
                        }
                        if (chosen != null) {
                            Text(
                                text = "💡 ${q.shpjegimi}",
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
