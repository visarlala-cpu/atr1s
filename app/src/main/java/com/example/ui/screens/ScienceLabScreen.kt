package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.audio.TextToSpeechHelper
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.StudentExtrasState
import com.example.ui.components.CircuitExperimentPane
import com.example.ui.components.MagnetExperimentPane
import com.example.ui.components.PhotosynthesisExperimentPane
import com.example.ui.components.SpeakQuestionButton
import com.example.ui.components.WaterStatesExperimentPane

enum class LabExperimentType(
    val id: String,
    val title: String,
    val emoji: String,
    val challengeQuestion: String,
    val options: List<String>,
    val correctIndex: Int
) {
    CIRCUIT(
        id = "circuit",
        title = "Qarku Elektrik",
        emoji = "⚡",
        challengeQuestion = "Cili material e mbyll qarkun dhe e ndez llambën?",
        options = listOf("Vizorja e drurit", "Çelësi i bakrit", "Goma fshirëse"),
        correctIndex = 1
    ),
    MAGNET(
        id = "magnet",
        title = "Magnetizmi",
        emoji = "🧲",
        challengeQuestion = "Cilin objekt e tërheq magneti me forcë?",
        options = listOf("Shishja plastike", "Fleta e letrës", "Vida e hekurit"),
        correctIndex = 2
    ),
    WATER(
        id = "water",
        title = "Gjendjet e Ujit",
        emoji = "💧",
        challengeQuestion = "Në çfarë temperature uji kthehet në avull (gjendje e gaztë)?",
        options = listOf("Nga 100°C e lart", "Nën 0°C", "Vetëm në 20°C"),
        correctIndex = 0
    ),
    PHOTOSYNTHESIS(
        id = "photosynthesis",
        title = "Fotosinteza",
        emoji = "🌿",
        challengeQuestion = "Çfarë gazi të domosdoshëm për frymëmarrje çliron bima?",
        options = listOf("Azot", "Oksigjen (O₂)", "Helium"),
        correctIndex = 1
    )
}

@Composable
fun ScienceLabScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onExperimentSolved: (experimentId: String, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedLab by rememberSaveable { mutableStateOf(LabExperimentType.CIRCUIT) }
    val solvedSet = extras.solvedLabIds

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("science_lab_screen")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0369A1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_stem_lab),
                        contentDescription = "Laboratori Virtual",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.24f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0369A1).copy(alpha = 0.92f),
                                        Color(0xFF059669).copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🧪", fontSize = 28.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Laboratori i Diturisë",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Eksperimento me duart e tua dhe fito +5 ⭐ për çdo zbulim (${solvedSet.size}/4)!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabExperimentType.entries.forEach { lab ->
                    val isDone = lab.id in solvedSet
                    FilterChip(
                        selected = selectedLab == lab,
                        onClick = {
                            soundManager.playTap()
                            selectedLab = lab
                        },
                        label = {
                            Text("${lab.emoji} ${lab.title}${if (isDone) " ✓" else ""}")
                        },
                        modifier = Modifier.testTag("lab_tab_${lab.id}")
                    )
                }
            }
        }

        item {
            when (selectedLab) {
                LabExperimentType.CIRCUIT -> CircuitExperimentPane(soundManager = soundManager)
                LabExperimentType.MAGNET -> MagnetExperimentPane(soundManager = soundManager)
                LabExperimentType.WATER -> WaterStatesExperimentPane(soundManager = soundManager)
                LabExperimentType.PHOTOSYNTHESIS -> PhotosynthesisExperimentPane(soundManager = soundManager)
            }
        }

        item {
            LabDiscoveryChallengeCard(
                lab = selectedLab,
                alreadySolved = selectedLab.id in solvedSet,
                soundManager = soundManager,
                onSolved = { onExperimentSolved(selectedLab.id, 5L) }
            )
        }
    }
}

@Composable
private fun LabDiscoveryChallengeCard(
    lab: LabExperimentType,
    alreadySolved: Boolean,
    soundManager: SoundManager,
    onSolved: () -> Unit
) {
    val tts = rememberTextToSpeechHelper()
    var pickedIndex by remember(lab.id) { mutableIntStateOf(-1) }
    var wrongShake by remember(lab.id) { mutableStateOf(false) }
    val challengeSpeechText = remember(lab.id) {
        TextToSpeechHelper.buildQuestionSpeechText(lab.challengeQuestion, lab.options)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alreadySolved) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.secondaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧠 Sfida e Shkencëtarit",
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
                        tag = "lab_${lab.id}",
                        speechText = challengeSpeechText,
                        soundManager = soundManager,
                        testTagName = "lab_challenge_tts_button"
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Text(
                            text = if (alreadySolved) "✅ Zbuluar!" else "+5 ⭐",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (alreadySolved) Color(0xFF15803D) else Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = lab.challengeQuestion,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )

            lab.options.forEachIndexed { idx, opt ->
                val isCorrectChoice = idx == lab.correctIndex
                val isPicked = pickedIndex == idx
                val containerColor = when {
                    alreadySolved && isCorrectChoice -> Color(0xFF16A34A)
                    isPicked && isCorrectChoice -> Color(0xFF16A34A)
                    isPicked && !isCorrectChoice -> Color(0xFFDC2626)
                    else -> Color.White
                }
                val textColor = if ((alreadySolved && isCorrectChoice) || isPicked) Color.White else Color(0xFF0F172A)

                Button(
                    onClick = {
                        tts.stop()
                        pickedIndex = idx
                        if (isCorrectChoice) {
                            wrongShake = false
                            soundManager.playCelebration()
                            if (!alreadySolved) {
                                onSolved()
                            }
                        } else {
                            wrongShake = true
                            soundManager.playWrong()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = containerColor,
                        contentColor = textColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("lab_challenge_opt_${lab.id}_$idx")
                ) {
                    Text(text = opt, fontWeight = FontWeight.SemiBold)
                }
            }

            if (wrongShake && !alreadySolved) {
                Text(
                    text = "Provo përsëri eksperimentin lart dhe gjej përgjigjen e saktë!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB91C1C),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
