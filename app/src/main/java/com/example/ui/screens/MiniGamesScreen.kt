package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.Lesson
import com.example.data.MiniGameType
import com.example.data.Subject
import com.example.ui.components.AutoReadToggleChip
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.delay

@Composable
fun MiniGamePlayScreen(
    subject: Subject,
    lesson: Lesson,
    gameType: MiniGameType,
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onGameCompleted: (starsEarned: Long) -> Unit,
    onBack: () -> Unit,
    onReturnToLesson: () -> Unit
) {
    BackHandler(onBack = onBack)

    var resultSummary by remember(lesson.id, gameType) { mutableStateOf<Pair<String, Long>?>(null) }
    var rewardRecorded by remember(lesson.id, gameType) { mutableStateOf(false) }

    val summary = resultSummary
    if (summary != null) {
        LaunchedEffect(summary) {
            if (!rewardRecorded) {
                rewardRecorded = true
                soundManager.playVictoryFanfare(highScore = summary.second >= 15L)
                onGameCompleted(summary.second)
            }
        }
        QuizResultView(
            subjectColor = subject.color,
            title = "${gameType.title} përfundoi!",
            emoji = gameType.emoji,
            scoreLabel = summary.first,
            starsEarned = summary.second,
            bonusApplied = summary.second >= 15L,
            onReplay = {
                soundManager.playTap()
                rewardRecorded = false
                resultSummary = null
            },
            onFinish = {
                soundManager.playTap()
                onReturnToLesson()
            }
        )
        return
    }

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
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = subject.bgLight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = gameType.emoji, fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = gameType.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = lesson.titulli,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }

            when (gameType) {
                MiniGameType.SPEED_QUIZ -> SpeedQuizGame(
                    subject = subject,
                    lesson = lesson,
                    soundManager = soundManager,
                    autoReadQuestions = autoReadQuestions,
                    onToggleAutoRead = onToggleAutoRead,
                    onFinished = { correct, total ->
                        val stars = (correct * 4L + if (correct >= total - 1) 4L else 0L).coerceAtLeast(3L)
                        resultSummary = "$correct nga $total pyetje të shpejta të sakta" to stars
                    }
                )

                MiniGameType.MATCH_PAIRS -> MatchPairsGame(
                    subject = subject,
                    lesson = lesson,
                    soundManager = soundManager,
                    onFinished = { mistakes ->
                        val stars = (15L - mistakes * 2L).coerceAtLeast(6L)
                        val msg = if (mistakes == 0) {
                            "I lidhe të gjitha çiftet pa asnjë gabim!"
                        } else {
                            "I lidhe të gjitha çiftet me $mistakes gabim(e)!"
                        }
                        resultSummary = msg to stars
                    }
                )

                MiniGameType.TRUE_FALSE -> TrueFalseGame(
                    subject = subject,
                    lesson = lesson,
                    soundManager = soundManager,
                    autoReadQuestions = autoReadQuestions,
                    onToggleAutoRead = onToggleAutoRead,
                    onFinished = { correct, total ->
                        val stars = (correct * 5L).coerceAtLeast(4L)
                        resultSummary = "$correct nga $total pohime të sakta" to stars
                    }
                )

                MiniGameType.ORDER_STEPS -> OrderStepsGame(
                    subject = subject,
                    lesson = lesson,
                    soundManager = soundManager,
                    onFinished = { tries ->
                        val stars = if (tries <= 1) 15L else 10L
                        resultSummary = "I rendite hapat saktë!" to stars
                    }
                )

                MiniGameType.MEMORY_FLIP -> MemoryFlipGame(
                    subject = subject,
                    lesson = lesson,
                    soundManager = soundManager,
                    onFinished = { moves ->
                        val stars = if (moves <= 5) 18L else 12L
                        resultSummary = "I gjete të gjitha kartat me $moves lëvizje!" to stars
                    }
                )
            }
        }
    }
}

@Composable
private fun SpeedQuizGame(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onFinished: (correct: Int, total: Int) -> Unit
) {
    val tts = rememberTextToSpeechHelper()
    val questions = remember(lesson.id) { lesson.kuizi.take(4) }
    var qIndex by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var secondsLeft by remember { mutableIntStateOf(15) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }

    if (questions.isEmpty()) return
    val current = questions[qIndex]
    val speechTag = "speed_q_$qIndex"
    LaunchedEffect(qIndex, autoReadQuestions) {
        if (autoReadQuestions && selected == null) {
            tts.speak(TextToSpeechHelper.prepareForSpeech(current.pyetja), tag = speechTag)
        }
    }

    LaunchedEffect(qIndex, selected) {
        if (selected == null) {
            secondsLeft = 15
            while (secondsLeft > 0) {
                delay(1000L)
                secondsLeft--
                if (secondsLeft in 1..4) {
                    soundManager.playTimerTick()
                }
            }
            if (selected == null) {
                selected = -1
                streak = 0
                soundManager.playWrong()
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Sfida ${qIndex + 1} / ${questions.size}",
            style = MaterialTheme.typography.titleSmall,
            color = subject.color
        )
        Surface(
            shape = CircleShape,
            color = if (secondsLeft <= 5) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${secondsLeft}s",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    LinearProgressIndicator(
        progress = { secondsLeft / 15f },
        color = if (secondsLeft <= 5) MaterialTheme.colorScheme.error else subject.color,
        strokeCap = StrokeCap.Round,
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(CircleShape)
    )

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
                        accentColor = subject.color,
                        onToggle = {
                            if (autoReadQuestions) tts.stop()
                            onToggleAutoRead()
                        },
                        testTagName = "speed_auto_read_toggle"
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                SpeakQuestionButton(
                    tts = tts,
                    tag = speechTag,
                    speechText = current.pyetja,
                    accentColor = subject.color,
                    soundManager = soundManager,
                    testTagName = "speed_tts_button"
                )
            }
            Text(
                text = current.pyetja,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        current.alternativat.forEachIndexed { idx, option ->
            val answered = selected != null
            val isCorrect = idx == current.indeksSakte
            val isPicked = selected == idx
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        isPicked -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !answered) {
                        tts.stop()
                        selected = idx
                        if (isCorrect) {
                            correctCount++
                            streak++
                            soundManager.playCorrect(streak)
                        } else {
                            streak = 0
                            soundManager.playWrong()
                        }
                    }
                    .testTag("speed_quiz_option_$idx")
            ) {
                Box(
                    modifier = Modifier.padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(text = option, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    if (selected != null) {
        Button(
            onClick = {
                soundManager.playTap()
                if (qIndex < questions.lastIndex) {
                    qIndex++
                    selected = null
                } else {
                    onFinished(correctCount, questions.size)
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = subject.color),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("speed_quiz_next_button")
        ) {
            Text(
                text = if (qIndex < questions.lastIndex) "Vazhdo" else "Përfundo Sfidën",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun MatchPairsGame(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    onFinished: (mistakes: Int) -> Unit
) {
    val pairs = lesson.gameData.pairs
    val shuffledRightIndices = remember(lesson.id) {
        val list = pairs.indices.toMutableList()
        if (list.size >= 2) {
            val first = list.removeAt(0)
            list.add(first)
        }
        list.toList()
    }

    var selectedLeft by remember { mutableStateOf<Int?>(null) }
    var selectedRightOrig by remember { mutableStateOf<Int?>(null) }
    val matchedIndices = remember { mutableStateListOf<Int>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var pairStreak by remember { mutableIntStateOf(0) }
    var feedbackText by remember { mutableStateOf("Prek një koncept majtas dhe lidhe me shpjegimin djathtas.") }

    fun evaluateMatch(leftIdx: Int, rightOrigIdx: Int) {
        if (leftIdx == rightOrigIdx) {
            matchedIndices.add(leftIdx)
            selectedLeft = null
            selectedRightOrig = null
            pairStreak++
            soundManager.playCorrect(pairStreak)
            feedbackText = "🎉 Saktë! U lidh çifti!"
            if (matchedIndices.size == pairs.size) {
                onFinished(mistakes)
            }
        } else {
            mistakes++
            pairStreak = 0
            selectedLeft = null
            selectedRightOrig = null
            soundManager.playWrong()
            feedbackText = "❌ Jo kjo dyshe — provo një tjetër!"
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = feedbackText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(12.dp)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Koncepti",
                style = MaterialTheme.typography.labelLarge,
                color = subject.color
            )
            pairs.forEachIndexed { idx, pair ->
                val isMatched = idx in matchedIndices
                val isSelected = selectedLeft == idx
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                            isSelected -> subject.color
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(1.dp, if (isSelected) subject.color else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isMatched) {
                            soundManager.playTap()
                            val rightPick = selectedRightOrig
                            if (rightPick != null) {
                                evaluateMatch(idx, rightPick)
                            } else {
                                selectedLeft = if (isSelected) null else idx
                            }
                        }
                        .testTag("match_left_$idx")
                ) {
                    Box(
                        modifier = Modifier.padding(12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = pair.left,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Shpjegimi",
                style = MaterialTheme.typography.labelLarge,
                color = subject.color
            )
            shuffledRightIndices.forEachIndexed { pos, origIdx ->
                val pair = pairs[origIdx]
                val isMatched = origIdx in matchedIndices
                val isSelected = selectedRightOrig == origIdx
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                            isSelected -> subject.color
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(1.dp, if (isSelected) subject.color else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isMatched) {
                            soundManager.playTap()
                            val leftPick = selectedLeft
                            if (leftPick != null) {
                                evaluateMatch(leftPick, origIdx)
                            } else {
                                selectedRightOrig = if (isSelected) null else origIdx
                            }
                        }
                        .testTag("match_right_$pos")
                ) {
                    Box(
                        modifier = Modifier.padding(12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = pair.right,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrueFalseGame(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    autoReadQuestions: Boolean = false,
    onToggleAutoRead: (() -> Unit)? = null,
    onFinished: (correct: Int, total: Int) -> Unit
) {
    val tts = rememberTextToSpeechHelper()
    val items = lesson.gameData.trueFalseItems
    var idx by remember { mutableIntStateOf(0) }
    var answeredChoice by remember { mutableStateOf<Boolean?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var tfStreak by remember { mutableIntStateOf(0) }

    if (items.isEmpty()) return
    val current = items[idx]
    val speechTag = "tf_q_$idx"
    LaunchedEffect(idx, autoReadQuestions) {
        if (autoReadQuestions && answeredChoice == null) {
            tts.speak(TextToSpeechHelper.prepareForSpeech(current.text), tag = speechTag)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Pohimi ${idx + 1} / ${items.size}",
            style = MaterialTheme.typography.titleSmall,
            color = subject.color
        )
        if (onToggleAutoRead != null) {
            AutoReadToggleChip(
                enabled = autoReadQuestions,
                accentColor = subject.color,
                onToggle = {
                    if (autoReadQuestions) tts.stop()
                    onToggleAutoRead()
                },
                testTagName = "tf_auto_read_toggle"
            )
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = current.text,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            SpeakQuestionButton(
                tts = tts,
                tag = speechTag,
                speechText = current.text,
                accentColor = subject.color,
                soundManager = soundManager,
                testTagName = "tf_tts_button"
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val isAnswered = answeredChoice != null
        Button(
            onClick = {
                tts.stop()
                answeredChoice = true
                if (current.isTrue) {
                    correctCount++
                    tfStreak++
                    soundManager.playCorrect(tfStreak)
                } else {
                    tfStreak = 0
                    soundManager.playWrong()
                }
            },
            enabled = !isAnswered,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .testTag("tf_true_button")
        ) {
            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("E Vërtetë")
        }

        Button(
            onClick = {
                tts.stop()
                answeredChoice = false
                if (!current.isTrue) {
                    correctCount++
                    tfStreak++
                    soundManager.playCorrect(tfStreak)
                } else {
                    tfStreak = 0
                    soundManager.playWrong()
                }
            },
            enabled = !isAnswered,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .testTag("tf_false_button")
        ) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("E Gabuar")
        }
    }

    if (answeredChoice != null) {
        val wasRight = answeredChoice == current.isTrue
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (wasRight) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (wasRight) {
                    "✅ Saktë! Ky pohim është ${if (current.isTrue) "i vërtetë" else "i gabuar"}."
                } else {
                    "💡 Në fakt, ky pohim është ${if (current.isTrue) "i vërtetë" else "i gabuar"}."
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(14.dp)
            )
        }

        Button(
            onClick = {
                soundManager.playTap()
                if (idx < items.lastIndex) {
                    idx++
                    answeredChoice = null
                } else {
                    onFinished(correctCount, items.size)
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = subject.color),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("tf_next_button")
        ) {
            Text(
                text = if (idx < items.lastIndex) "Pohimi Tjetër" else "Shiko Rezultatin",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun OrderStepsGame(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    onFinished: (tries: Int) -> Unit
) {
    val correctSteps = lesson.gameData.steps
    val shuffledOrder = remember(lesson.id) {
        when (correctSteps.size) {
            3 -> listOf(correctSteps[2], correctSteps[0], correctSteps[1])
            2 -> listOf(correctSteps[1], correctSteps[0])
            else -> correctSteps.reversed()
        }
    }

    val chosenSteps = remember { mutableStateListOf<String>() }
    var tries by remember { mutableIntStateOf(0) }
    var errorBanner by remember { mutableStateOf<String?>(null) }

    Text(
        text = "Prek hapat më poshtë sipas radhës së duhur (nga 1 te ${correctSteps.size}):",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    // Chosen sequence preview
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Radha jote (${chosenSteps.size}/${correctSteps.size}):",
                style = MaterialTheme.typography.labelLarge,
                color = subject.color
            )
            if (chosenSteps.isEmpty()) {
                Text(
                    text = "Asnjë hap i zgjedhur ende.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                chosenSteps.forEachIndexed { i, step ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = subject.bgLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                soundManager.playTap()
                                chosenSteps.removeAt(i)
                                errorBanner = null
                            }
                    ) {
                        Text(
                            text = "Hapi ${i + 1}: $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }

    if (errorBanner != null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = errorBanner.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        shuffledOrder.forEachIndexed { idx, stepText ->
            val alreadyPicked = stepText in chosenSteps
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (alreadyPicked) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !alreadyPicked) {
                        soundManager.playTap()
                        errorBanner = null
                        chosenSteps.add(stepText)
                    }
                    .testTag("order_step_option_$idx")
            ) {
                Box(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (alreadyPicked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = {
                soundManager.playTap()
                chosenSteps.clear()
                errorBanner = null
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
        ) {
            Text("Pastro")
        }

        Button(
            onClick = {
                tries++
                if (chosenSteps.toList() == correctSteps) {
                    soundManager.playCorrect()
                    onFinished(tries)
                } else {
                    soundManager.playWrong()
                    errorBanner = "Radha nuk është ende e saktë. Prek hapat sipër për t'i rregulluar!"
                }
            },
            enabled = chosenSteps.size == correctSteps.size,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = subject.color),
            modifier = Modifier
                .weight(1.5f)
                .height(50.dp)
                .testTag("order_steps_check_button")
        ) {
            Text("Kontrollo Radhën", color = Color.White)
        }
    }
}
