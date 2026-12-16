package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.AiMediaRepository
import com.example.ai.AnimatedLessonStory
import com.example.audio.SoundManager
import com.example.audio.rememberAiAudioPlayer
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.Lesson
import com.example.data.Subject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LessonStoryPlayerDialog(
    subject: Subject,
    lesson: Lesson,
    aiMediaRepository: AiMediaRepository,
    soundManager: SoundManager,
    onCheckpointStarBonus: (stars: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val deviceTts = rememberTextToSpeechHelper()
    val aiAudioPlayer = rememberAiAudioPlayer()

    var story by remember(lesson.id) { mutableStateOf<AnimatedLessonStory?>(null) }
    var isLoading by remember(lesson.id) { mutableStateOf(true) }
    var errorMsg by remember(lesson.id) { mutableStateOf<String?>(null) }
    var loadTrigger by remember(lesson.id) { mutableIntStateOf(0) }

    var sceneIdx by remember(lesson.id) { mutableIntStateOf(0) }
    var isPlaying by remember(lesson.id) { mutableStateOf(true) }
    var sceneElapsedSec by remember(lesson.id) { mutableIntStateOf(0) }

    var showCheckpointModal by remember(lesson.id) { mutableStateOf(false) }
    var checkpointAnswered by remember(lesson.id) { mutableStateOf(false) }
    var checkpointChoice by remember(lesson.id) { mutableStateOf<Int?>(null) }

    var isGeneratingAiVoice by remember { mutableStateOf(false) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lesson.id, loadTrigger) {
        isLoading = true
        errorMsg = null
        try {
            story = aiMediaRepository.generateAnimatedLessonStory(
                subjectName = subject.emri,
                lessonTitle = lesson.titulli,
                summaryPoints = lesson.permbledhja
            )
            sceneIdx = 0
            sceneElapsedSec = 0
            isPlaying = true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMsg = e.localizedMessage ?: "Nuk u krijua mini-videoja."
        } finally {
            isLoading = false
        }
    }

    val currentStory = story
    LaunchedEffect(currentStory, isPlaying, sceneIdx, showCheckpointModal) {
        if (currentStory == null || !isPlaying || showCheckpointModal) return@LaunchedEffect
        val scene = currentStory.scenes.getOrNull(sceneIdx) ?: return@LaunchedEffect
        while (sceneElapsedSec < scene.durationSeconds && isPlaying && !showCheckpointModal) {
            delay(1000L)
            sceneElapsedSec += 1
        }
        if (!isPlaying || showCheckpointModal) return@LaunchedEffect

        if (sceneIdx == 1 && !checkpointAnswered) {
            isPlaying = false
            showCheckpointModal = true
            soundManager.playStarPop()
        } else if (sceneIdx < currentStory.scenes.lastIndex) {
            sceneIdx += 1
            sceneElapsedSec = 0
        } else {
            isPlaying = false
            soundManager.playVictoryFanfare(highScore = true)
        }
    }

    Dialog(
        onDismissRequest = {
            deviceTts.stop()
            aiAudioPlayer.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .verticalScroll(rememberScrollState())
                .testTag("lesson_story_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🎬 Mini-Video e Mësimit (AI)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = currentStory?.videoTitle ?: lesson.titulli,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            deviceTts.stop()
                            aiAudioPlayer.stop()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("story_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Mbyll")
                    }
                }

                when {
                    isLoading -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = subject.bgLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(20.dp)
                            ) {
                                CircularProgressIndicator(color = subject.color)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Regjisori AI po animon skenat e mësimit...",
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }

                    errorMsg != null -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = errorMsg.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Button(onClick = { loadTrigger += 1 }) {
                                    Text("Provo përsëri")
                                }
                            }
                        }
                    }

                    currentStory != null -> {
                        val scene = currentStory.scenes[sceneIdx]
                        val totalScenes = currentStory.scenes.size
                        val overallProgress = ((sceneIdx.toFloat() + (sceneElapsedSec.toFloat() / scene.durationSeconds.coerceAtLeast(1))) / totalScenes.coerceAtLeast(1)).coerceIn(0f, 1f)

                        // Video viewport
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(2.dp, subject.color.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(225.dp)
                        ) {
                            Box {
                                AnimatedContent(
                                    targetState = scene.visualTheme,
                                    label = "story_visual_scene"
                                ) { visualTheme ->
                                    StorySceneCanvas(
                                        theme = visualTheme,
                                        isPlaying = isPlaying && !showCheckpointModal
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.60f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "${scene.visualTheme.badgeEmoji} Skena ${sceneIdx + 1}/$totalScenes • ${scene.sceneTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.Black.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "✨ ${scene.keyFact}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFDE68A),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Timeline
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { overallProgress },
                                color = subject.color,
                                trackColor = subject.color.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${sceneElapsedSec}s / ${scene.durationSeconds}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (checkpointAnswered) "✅ Pikë kontrolli e kaluar" else "⏸️ Kuiz surprizë pas skenës 2",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Narration subtitle box + Voice buttons
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = scene.narration,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            aiAudioPlayer.stop()
                                            deviceTts.speakOrStop(scene.narration)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("story_device_tts_button")
                                    ) {
                                        Icon(
                                            imageVector = if (deviceTts.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (deviceTts.isSpeaking) "Ndalo" else "Dëgjo")
                                    }

                                    Button(
                                        onClick = {
                                            if (aiAudioPlayer.isPlaying) {
                                                aiAudioPlayer.stop()
                                                return@Button
                                            }
                                            deviceTts.stop()
                                            voiceError = null
                                            isGeneratingAiVoice = true
                                            scope.launch {
                                                try {
                                                    val audio = aiMediaRepository.synthesizeNaturalSpeech(scene.narration)
                                                    aiAudioPlayer.playAudio(audio.bytes, audio.mimeType)
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (e: Exception) {
                                                    voiceError = e.localizedMessage ?: "Zëri AI nuk u gjenerua."
                                                } finally {
                                                    isGeneratingAiVoice = false
                                                }
                                            }
                                        },
                                        enabled = !isGeneratingAiVoice,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("story_ai_voice_button")
                                    ) {
                                        if (isGeneratingAiVoice) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (aiAudioPlayer.isPlaying) Icons.Rounded.Stop else Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            when {
                                                isGeneratingAiVoice -> "Po flas..."
                                                aiAudioPlayer.isPlaying -> "Ndalo AI"
                                                else -> "Zëri AI"
                                            }
                                        )
                                    }
                                }

                                if (voiceError != null) {
                                    Text(
                                        text = voiceError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        // Mid-video interactive checkpoint
                        if (showCheckpointModal) {
                            val cp = currentStory.checkpointQuestion
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "⏸️ Pikë Kontrolli • Fito +5 ⭐",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = cp.pyetja,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    cp.alternativat.forEachIndexed { idx, opt ->
                                        val isPicked = checkpointChoice == idx
                                        val isRight = idx == cp.indeksSakte
                                        OutlinedButton(
                                            onClick = {
                                                if (checkpointAnswered) return@OutlinedButton
                                                checkpointChoice = idx
                                                checkpointAnswered = true
                                                if (isRight) {
                                                    soundManager.playCorrect(2)
                                                    onCheckpointStarBonus(5L)
                                                } else {
                                                    soundManager.playWrong()
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    checkpointAnswered && isRight -> "✅ $opt"
                                                    checkpointAnswered && isPicked -> "❌ $opt"
                                                    else -> opt
                                                }
                                            )
                                        }
                                    }
                                    if (checkpointAnswered) {
                                        Text(
                                            text = cp.shpjegimi,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Button(
                                            onClick = {
                                                showCheckpointModal = false
                                                sceneIdx = 2.coerceAtMost(currentStory.scenes.lastIndex)
                                                sceneElapsedSec = 0
                                                isPlaying = true
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Vazhdo Videon")
                                        }
                                    }
                                }
                            }
                        }

                        // Playback Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    soundManager.playTap()
                                    if (sceneIdx > 0) {
                                        sceneIdx -= 1
                                        sceneElapsedSec = 0
                                    }
                                },
                                enabled = sceneIdx > 0
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Skena e mëparshme")
                            }

                            Button(
                                onClick = {
                                    soundManager.playTap()
                                    if (!isPlaying && sceneIdx == currentStory.scenes.lastIndex && sceneElapsedSec >= scene.durationSeconds) {
                                        sceneIdx = 0
                                        sceneElapsedSec = 0
                                        isPlaying = true
                                    } else {
                                        isPlaying = !isPlaying
                                    }
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("story_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = when {
                                        isPlaying -> Icons.Rounded.Pause
                                        sceneIdx == currentStory.scenes.lastIndex && sceneElapsedSec >= scene.durationSeconds -> Icons.Rounded.Replay
                                        else -> Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (isPlaying) "Ndalo" else "Luaj"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isPlaying) "Pauzë" else "Luaj")
                            }

                            IconButton(
                                onClick = {
                                    soundManager.playTap()
                                    if (sceneIdx < currentStory.scenes.lastIndex) {
                                        sceneIdx += 1
                                        sceneElapsedSec = 0
                                    }
                                },
                                enabled = sceneIdx < currentStory.scenes.lastIndex
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Skena tjetër")
                            }
                        }
                    }
                }
            }
        }
    }
}
