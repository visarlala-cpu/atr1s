package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ai.AiMediaRepository
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CurriculumRepository
import com.example.data.QuizQuestion
import com.example.ui.components.LessonStoryPlayerDialog
import com.example.ui.components.SpeakQuestionButton
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoQuizStudioScreen(
    soundManager: SoundManager,
    aiMediaRepository: AiMediaRepository,
    onCheckpointStarsEarned: (stars: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tts = rememberTextToSpeechHelper()
    var selectedSubjectId by rememberSaveable { mutableStateOf("matematike") }
    var checkpointIntervalSec by rememberSaveable { mutableIntStateOf(20) }
    var videoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var urlInput by rememberSaveable { mutableStateOf("") }
    var playerError by remember { mutableStateOf<String?>(null) }

    var activeCheckpoint by remember { mutableStateOf<QuizQuestion?>(null) }
    var checkpointChoice by remember { mutableStateOf<Int?>(null) }
    var checkpointAnswered by remember { mutableStateOf(false) }
    var lastCheckpointTriggeredAtSec by remember { mutableIntStateOf(-1) }
    var checkpointsPassed by remember { mutableIntStateOf(0) }

    var showAiStoryDialog by remember { mutableStateOf(false) }

    val selectedSubject = remember(selectedSubjectId) {
        CurriculumRepository.findSubject(selectedSubjectId) ?: CurriculumRepository.subjects.first()
    }
    val subjectQuestions = remember(selectedSubject) {
        selectedSubject.allLessons.flatMap { it.kuizi }
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context.applicationContext).build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "Videoja nuk u hap. Kontrollo formatin ose linkun."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(videoUriString) {
        val uriStr = videoUriString ?: return@LaunchedEffect
        playerError = null
        lastCheckpointTriggeredAtSec = -1
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(uriStr)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Monitor Media3 playback position to pause automatically at quiz checkpoints
    LaunchedEffect(videoUriString, checkpointIntervalSec, subjectQuestions) {
        if (videoUriString == null || subjectQuestions.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(500L)
            if (exoPlayer.isPlaying && activeCheckpoint == null) {
                val posSec = (exoPlayer.currentPosition / 1000L).toInt()
                if (posSec >= checkpointIntervalSec &&
                    posSec % checkpointIntervalSec == 0 &&
                    posSec != lastCheckpointTriggeredAtSec
                ) {
                    lastCheckpointTriggeredAtSec = posSec
                    exoPlayer.pause()
                    checkpointChoice = null
                    checkpointAnswered = false
                    activeCheckpoint = subjectQuestions.random()
                    soundManager.playStarPop()
                }
            }
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            soundManager.playTap()
            videoUriString = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🎥 Studio Video + Pikë Kontrolli",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Shiko mini-video të animuara me AI ose ngarko një video mësimore MP4 nga telefoni. Videoja ndalon automatikisht me kuize bonus!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Button(
                    onClick = {
                        soundManager.playTap()
                        showAiStoryDialog = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_launch_ai_story")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("🎬 Gjenero Mini-Video AI për ${selectedSubject.emri}")
                }
            }
        }

        Text(
            text = "Zgjidh lëndën për pyetjet e kontrollit:",
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ndalesë kuizi:",
                style = MaterialTheme.typography.labelLarge
            )
            listOf(15, 20, 30).forEach { sec ->
                FilterChip(
                    selected = checkpointIntervalSec == sec,
                    onClick = {
                        soundManager.playTap()
                        checkpointIntervalSec = sec
                    },
                    label = { Text("Çdo ${sec}s") }
                )
            }
        }

        // Video picker & link input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    soundManager.playTap()
                    pickVideoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("pick_gallery_video_button")
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Zgjidh Video MP4")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                singleLine = true,
                placeholder = { Text("Ose vendos link videoje https://...mp4") },
                leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val trimmed = urlInput.trim()
                    if (trimmed.isNotBlank()) {
                        soundManager.playTap()
                        videoUriString = trimmed
                    }
                },
                enabled = urlInput.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Hap")
            }
        }

        if (videoUriString == null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ngarko një video nga telefoni me \"Zgjidh Video MP4\", ose provo gjeneruesin e Mini-Videos AI më lart!",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { view -> view.player = exoPlayer },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (playerError != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = playerError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (exoPlayer.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Luaj / Ndalo")
                }

                Button(
                    onClick = {
                        if (subjectQuestions.isNotEmpty()) {
                            exoPlayer.pause()
                            checkpointChoice = null
                            checkpointAnswered = false
                            activeCheckpoint = subjectQuestions.random()
                            soundManager.playStarPop()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("trigger_video_checkpoint_button")
                ) {
                    Text("⏸️ Testo Tani (+5 ⭐)")
                }
            }
        }

        if (checkpointsPassed > 0) {
            Text(
                text = "🌟 Pika kontrolli të kaluara në këtë seancë: $checkpointsPassed",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        val cp = activeCheckpoint
        if (cp != null) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_checkpoint_card")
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
                            text = "⏸️ Ndalesë Kuizi • ${selectedSubject.emri}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        SpeakQuestionButton(
                            tts = tts,
                            tag = "video_cp",
                            speechText = TextToSpeechHelper.buildQuestionSpeechText(cp.pyetja, cp.alternativat),
                            accentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            soundManager = soundManager,
                            testTagName = "video_cp_tts_button"
                        )
                    }
                    Text(
                        text = cp.pyetja,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    cp.alternativat.forEachIndexed { idx, opt ->
                        val picked = checkpointChoice == idx
                        val right = idx == cp.indeksSakte
                        OutlinedButton(
                            onClick = {
                                if (checkpointAnswered) return@OutlinedButton
                                tts.stop()
                                checkpointChoice = idx
                                checkpointAnswered = true
                                checkpointsPassed += 1
                                if (right) {
                                    soundManager.playCorrect(2)
                                    onCheckpointStarsEarned(5L)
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
                                when {
                                    checkpointAnswered && right -> "✅ $opt"
                                    checkpointAnswered && picked -> "❌ $opt"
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
                                tts.stop()
                                activeCheckpoint = null
                                exoPlayer.play()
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
    }

    if (showAiStoryDialog) {
        val sampleLesson = selectedSubject.allLessons.firstOrNull()
        if (sampleLesson != null) {
            LessonStoryPlayerDialog(
                subject = selectedSubject,
                lesson = sampleLesson,
                aiMediaRepository = aiMediaRepository,
                soundManager = soundManager,
                onCheckpointStarBonus = { stars -> onCheckpointStarsEarned(stars) },
                onDismiss = { showAiStoryDialog = false }
            )
        }
    }
}
