package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PianoNote(
    val index: Int,
    val label: String,
    val freqHz: Double,
    val color: Color
)

private data class PracticeMelody(
    val id: String,
    val title: String,
    val emoji: String,
    val noteIndices: List<Int>
)

private val pianoNotes = listOf(
    PianoNote(0, "Do", 523.25, Color(0xFFEF4444)),
    PianoNote(1, "Re", 587.33, Color(0xFFF97316)),
    PianoNote(2, "Mi", 659.25, Color(0xFFEAB308)),
    PianoNote(3, "Fa", 698.46, Color(0xFF22C55E)),
    PianoNote(4, "Sol", 783.99, Color(0xFF06B6D4)),
    PianoNote(5, "La", 880.00, Color(0xFF3B82F6)),
    PianoNote(6, "Si", 987.77, Color(0xFF8B5CF6)),
    PianoNote(7, "Do²", 1046.50, Color(0xFFEC4899))
)

private val practiceMelodies = listOf(
    PracticeMelody("star", "Ylli i Vogël", "⭐", listOf(0, 0, 4, 4, 5, 5, 4)),
    PracticeMelody("bee", "Bleta e Vogël", "🐝", listOf(4, 2, 2, 3, 1, 1, 0)),
    PracticeMelody("scale", "Shkalla Muzikore", "🎼", listOf(0, 1, 2, 3, 4, 5, 6, 7))
)

@Composable
fun MusicPianoScreen(
    soundManager: SoundManager,
    onMelodyCompleted: (melodyId: String, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    var selectedMelody by remember { mutableStateOf<PracticeMelody?>(practiceMelodies.first()) }
    var progressStep by remember { mutableIntStateOf(0) }
    var activeKeyIdx by remember { mutableIntStateOf(-1) }
    var melodyFinished by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf("Prek notat me ngjyra ose luaj melodinë!") }
    val playedHistory = remember { mutableStateListOf<String>() }
    val completedIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(activeKeyIdx) {
        if (activeKeyIdx >= 0) {
            delay(220L)
            activeKeyIdx = -1
        }
    }

    fun playDemo(melody: PracticeMelody) {
        scope.launch {
            statusBanner = "Dëgjo melodinë \"${melody.title}\"..."
            melody.noteIndices.forEach { idx ->
                val note = pianoNotes[idx]
                activeKeyIdx = idx
                soundManager.playMusicalNote(note.freqHz, 230)
                delay(280L)
            }
            activeKeyIdx = -1
            statusBanner = "Tani radha jote! Prek notën e ndriçuar."
        }
    }

    fun handleKeyTap(note: PianoNote) {
        activeKeyIdx = note.index
        soundManager.playMusicalNote(note.freqHz, 230)
        playedHistory.add(note.label)
        if (playedHistory.size > 10) playedHistory.removeAt(0)

        val melody = selectedMelody
        if (melody != null && !melodyFinished) {
            val expectedIdx = melody.noteIndices.getOrNull(progressStep)
            if (note.index == expectedIdx) {
                progressStep += 1
                if (progressStep >= melody.noteIndices.size) {
                    melodyFinished = true
                    statusBanner = "🎉 Bravo! E luajte perfekt \"${melody.title}\"!"
                    soundManager.playCelebration()
                    if (melody.id !in completedIds) {
                        completedIds.add(melody.id)
                        onMelodyCompleted(melody.id, 5L)
                    }
                } else {
                    val nextNote = pianoNotes[melody.noteIndices[progressStep]]
                    statusBanner = "Shkëlqyeshëm! Tani prek: ${nextNote.label}"
                }
            } else {
                statusBanner = "Ops! Nota e radhës është ${pianoNotes[expectedIdx ?: 0].label}"
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("music_piano_screen")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFEC4899)))
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🎹", fontSize = 28.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Studio e Muzikës & Ritmit",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Mëso notat muzikore dhe fito +5 ⭐ për çdo melodi!",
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
                FilterChip(
                    selected = selectedMelody == null,
                    onClick = {
                        soundManager.playTap()
                        selectedMelody = null
                        melodyFinished = false
                        progressStep = 0
                        statusBanner = "Modalitet i lirë! Krijo muzikën tënde!"
                    },
                    label = { Text("🎶 Luaj Lirshëm") },
                    modifier = Modifier.testTag("piano_mode_free")
                )
                practiceMelodies.forEach { melody ->
                    FilterChip(
                        selected = selectedMelody?.id == melody.id,
                        onClick = {
                            soundManager.playTap()
                            selectedMelody = melody
                            progressStep = 0
                            melodyFinished = false
                            statusBanner = "Prek \"Dëgjo\" ose ndiq notën e verdhë!"
                        },
                        label = {
                            Text("${melody.emoji} ${melody.title}${if (melody.id in completedIds) " ✓" else ""}")
                        },
                        modifier = Modifier.testTag("piano_melody_${melody.id}")
                    )
                }
            }
        }

        item {
            val melody = selectedMelody
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF7C3AED))
                            Text(
                                text = statusBanner,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (melody != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            melody.noteIndices.forEachIndexed { idx, noteIdx ->
                                val note = pianoNotes[noteIdx]
                                val isDone = idx < progressStep
                                val isNext = !melodyFinished && idx == progressStep
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isDone -> Color(0xFFDCFCE7)
                                        isNext -> note.color
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = if (isNext) BorderStroke(2.dp, Color(0xFF0F172A)) else null
                                ) {
                                    Text(
                                        text = note.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isNext) Color.White else Color(0xFF0F172A),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { playDemo(melody) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("piano_demo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dëgjo Melodinë", color = Color.White)
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager.playTap()
                                    progressStep = 0
                                    melodyFinished = false
                                    statusBanner = "Rifillo: prek ${pianoNotes[melody.noteIndices.first()].label}!"
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Rifillo")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rifillo")
                            }
                        }
                    } else if (playedHistory.isNotEmpty()) {
                        Text(
                            text = "Notat e luajtura: ${playedHistory.joinToString(" • ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            val melody = selectedMelody
            val expectedIndex = if (melody != null && !melodyFinished) melody.noteIndices.getOrNull(progressStep) else null
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pianoNotes.forEach { note ->
                    val isPressed = activeKeyIdx == note.index
                    val isHinted = expectedIndex == note.index
                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.93f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f),
                        label = "piano_key_${note.index}"
                    )
                    val heightDp = (176 - note.index * 6).dp
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(185.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isPressed) note.color else note.color.copy(alpha = if (isHinted) 0.95f else 0.80f),
                            border = BorderStroke(
                                width = if (isHinted) 3.dp else 1.dp,
                                color = if (isHinted) Color(0xFF0F172A) else Color.White.copy(alpha = 0.6f)
                            ),
                            shadowElevation = if (isPressed) 1.dp else 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heightDp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { handleKeyTap(note) }
                                .testTag("piano_key_${note.label}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = if (isHinted) 0.95f else 0.45f),
                                    modifier = Modifier.size(10.dp)
                                ) {}
                                Text(
                                    text = note.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
