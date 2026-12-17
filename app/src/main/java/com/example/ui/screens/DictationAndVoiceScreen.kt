package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper

private data class VoicePracticeItem(
    val id: String,
    val langTag: String,
    val langLabel: String,
    val phrase: String,
    val translationOrHint: String
)

private val voicePracticeItems = listOf(
    VoicePracticeItem("sq1", "sq-AL", "🇦🇱 Shqip", "Shqiponja fluturon lart mbi male", "Kujdes me shkronjat e mëdha dhe 'sh'."),
    VoicePracticeItem("sq2", "sq-AL", "🇦🇱 Shqip", "Libri është shoku më i mirë i fëmijës", "Kujdes shkronjën 'ë' te fjala 'është' dhe 'fëmijës'."),
    VoicePracticeItem("sq3", "sq-AL", "🇦🇱 Shqip", "Çdo mëngjes dielli ngroh fushën e gjelbër", "Fillo me shkronjën 'Ç' dhe kujdes 'ngroh'."),
    VoicePracticeItem("en1", "en-US", "🇬🇧 Anglisht", "Good morning, I love reading books", "Mirëmëngjes, më pëlqen të lexoj libra."),
    VoicePracticeItem("en2", "en-US", "🇬🇧 Anglisht", "The blue butterfly is in the garden", "Flutura blu është në kopsht."),
    VoicePracticeItem("en3", "en-US", "🇬🇧 Anglisht", "My school bag has four notebooks", "Çanta ime e shkollës ka katër fletore.")
)

@Composable
fun DictationAndVoiceScreen(
    solvedCount: Int,
    soundManager: SoundManager,
    onExerciseSolved: (starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tts = rememberTextToSpeechHelper()
    var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Diktim, 1 = Shqiptim me zë
    var langFilter by rememberSaveable { mutableStateOf("all") }

    val filteredItems = remember(langFilter) {
        when (langFilter) {
            "sq" -> voicePracticeItems.filter { it.langTag == "sq-AL" }
            "en" -> voicePracticeItems.filter { it.langTag == "en-US" }
            else -> voicePracticeItems
        }
    }
    var itemIdx by rememberSaveable(langFilter) { mutableIntStateOf(0) }
    val active = filteredItems[itemIdx.coerceIn(0, filteredItems.lastIndex)]

    var typedInput by rememberSaveable(active.id) { mutableStateOf("") }
    var feedbackState by remember(active.id, modeTab) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var heardText by remember(active.id) { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val speechAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(context) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
            speechRecognizer = null
        }
    }

    fun startSpeechCapture() {
        if (!speechAvailable) {
            feedbackState = false to "Shërbimi i mikrofonit nuk gjendet në këtë pajisje. Provo modalitetin 'Diktim'!"
            return
        }
        runCatching { speechRecognizer?.destroy() }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                soundManager.playWrong()
                feedbackState = false to "Nuk u dëgjua qartë. Fol më afër mikrofonit ose provo Diktimin!"
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                heardText = spoken
                val matched = compareTextSimilarity(active.phrase, spoken) >= 0.65f
                if (matched) {
                    soundManager.playCorrect(1)
                    feedbackState = true to "🎉 Shqiptim i shkëlqyer! (+5 ⭐)"
                    onExerciseSolved(5L)
                } else {
                    soundManager.playWrong()
                    feedbackState = false to "Dëgjova: \"$spoken\". Dëgjoje edhe një herë dhe provo sërish!"
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, active.langTag)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        isListening = true
        runCatching { recognizer.startListening(intent) }.onFailure {
            isListening = false
            feedbackState = false to "Nuk u hap mikrofoni në këtë pajisje."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            feedbackState = false to "Leja e mikrofonit u refuzua. Mund të përdorësh 'Diktim me Shkrim'!"
        }
    }

    Column(modifier = Modifier.fillMaxSize().testTag("dictation_voice_screen")) {
        TabRow(selectedTabIndex = modeTab) {
            Tab(
                selected = modeTab == 0,
                onClick = {
                    soundManager.playTap()
                    modeTab = 0
                    feedbackState = null
                },
                text = { Text("✍️ Diktim") },
                modifier = Modifier.testTag("voice_tab_dictation")
            )
            Tab(
                selected = modeTab == 1,
                onClick = {
                    soundManager.playTap()
                    modeTab = 1
                    feedbackState = null
                },
                text = { Text("🎙️ Shqiptim") },
                modifier = Modifier.testTag("voice_tab_pronounce")
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to "Të gjitha", "sq" to "🇦🇱 Shqip", "en" to "🇬🇧 Anglisht").forEach { (id, lbl) ->
                            FilterChip(
                                selected = langFilter == id,
                                onClick = {
                                    soundManager.playTap()
                                    langFilter = id
                                    itemIdx = 0
                                },
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text = "✅ $solvedCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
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
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    text = active.langLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Ushtrimi ${itemIdx + 1}/${filteredItems.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (modeTab == 0) {
                            Text(
                                text = "Dëgjo fjalinë me kujdes dhe shkruaje saktë më poshtë:",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "💡 Ndihmë: ${active.translationOrHint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = active.phrase,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = active.translationOrHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    soundManager.playTap()
                                    tts.speakStyled(
                                        text = active.phrase,
                                        tag = "dict_normal_${active.id}",
                                        speechRate = 0.95f,
                                        languageTag = active.langTag
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Dëgjo", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager.playTap()
                                    tts.speakStyled(
                                        text = active.phrase,
                                        tag = "dict_slow_${active.id}",
                                        speechRate = 0.65f,
                                        languageTag = active.langTag
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("🐢 Ngadalë", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (modeTab == 0) {
                item {
                    OutlinedTextField(
                        value = typedInput,
                        onValueChange = { typedInput = it },
                        label = { Text("Shkruaj fjalinë që dëgjove...") },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().testTag("dictation_text_input")
                    )
                }
                item {
                    Button(
                        onClick = {
                            val score = compareTextSimilarity(active.phrase, typedInput)
                            if (score >= 0.85f) {
                                soundManager.playCorrect(1)
                                feedbackState = true to "🎉 Diktim perfekt! Fjalia: \"${active.phrase}\" (+5 ⭐)"
                                onExerciseSolved(5L)
                            } else {
                                soundManager.playWrong()
                                feedbackState = false to "Pothuajse! Kontrollo: \"${active.phrase}\""
                            }
                        },
                        enabled = typedInput.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("dictation_check_btn")
                    ) {
                        Text("✅ Kontrollo Diktimin (+5 ⭐)", fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                item {
                    Button(
                        onClick = {
                            if (isListening) {
                                runCatching { speechRecognizer?.stopListening() }
                                isListening = false
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    startSpeechCapture()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("voice_mic_btn")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isListening) "Duke dëgjuar... (Ndalo)" else "🎙️ Thuaje me Zë (+5 ⭐)",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (heardText.isNotBlank()) {
                        Text(
                            text = "Çfarë u dëgjua: \"$heardText\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }

            if (feedbackState != null) {
                val (ok, msg) = feedbackState!!
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (ok) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (ok) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        soundManager.playTap()
                        itemIdx = (itemIdx + 1) % filteredItems.size
                        typedInput = ""
                        heardText = ""
                        feedbackState = null
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Ushtrimi Tjetër →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun compareTextSimilarity(expected: String, actual: String): Float {
    val cleanExp = expected.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), "").trim()
    val cleanAct = actual.lowercase().replace(Regex("[^\\p{L}\\p{N}\\s]"), "").trim()
    if (cleanExp == cleanAct) return 1f
    val expWords = cleanExp.split(Regex("\\s+")).filter { it.isNotBlank() }
    val actWords = cleanAct.split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
    if (expWords.isEmpty()) return 0f
    val hits = expWords.count { it in actWords }
    return hits.toFloat() / expWords.size.toFloat()
}
