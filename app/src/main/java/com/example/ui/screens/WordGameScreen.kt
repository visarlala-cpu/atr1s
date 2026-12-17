package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.WordPuzzleCatalog
import com.example.data.WordPuzzleItem
import com.example.data.WordSubjectTag
import com.example.ui.components.SpeakQuestionButton

private data class IndexedChar(val index: Int, val char: Char)

@Composable
fun WordGameScreen(
    bestScore: Int,
    soundManager: SoundManager,
    onWordRoundFinished: (score: Int, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedMode by rememberSaveable { mutableIntStateOf(0) } // 0 = Scramble, 1 = Mystery Word
    var selectedTag by rememberSaveable { mutableStateOf<WordSubjectTag?>(null) }
    var roundSeed by remember { mutableIntStateOf(1) }

    val roundPuzzles = remember(selectedTag, roundSeed) {
        val pool = if (selectedTag == null) {
            WordPuzzleCatalog.puzzles
        } else {
            WordPuzzleCatalog.puzzles.filter { it.subject == selectedTag }
        }
        pool.shuffled().take(5)
    }

    var wordIndex by remember(roundSeed, selectedTag, selectedMode) { mutableIntStateOf(0) }
    var score by remember(roundSeed, selectedTag, selectedMode) { mutableIntStateOf(0) }
    var solvedCount by remember(roundSeed, selectedTag, selectedMode) { mutableIntStateOf(0) }
    var streak by remember(roundSeed, selectedTag, selectedMode) { mutableIntStateOf(0) }
    var finished by remember(roundSeed, selectedTag, selectedMode) { mutableStateOf(false) }
    var rewardRecorded by remember(roundSeed, selectedTag, selectedMode) { mutableStateOf(false) }

    if (finished) {
        val starsEarned = (score / 10L + 4L).coerceIn(4L, 20L)
        LaunchedEffect(finished) {
            if (!rewardRecorded) {
                rewardRecorded = true
                soundManager.playVictoryFanfare(highScore = solvedCount >= 4)
                onWordRoundFinished(score, starsEarned)
            }
        }
        QuizResultView(
            subjectColor = MaterialTheme.colorScheme.primary,
            title = if (solvedCount >= 4) "Mjeshtër i Fjalëve!" else "Punë e shkëlqyer!",
            emoji = "🔤",
            scoreLabel = "$score pikë • $solvedCount/${roundPuzzles.size} fjalë të gjetura (Rekordi: $bestScore)",
            starsEarned = starsEarned,
            bonusApplied = solvedCount >= 4,
            finishButtonLabel = "Kthehu",
            onReplay = {
                soundManager.playTap()
                roundSeed++
            },
            onFinish = onBack
        )
        return
    }

    val currentPuzzle = roundPuzzles.getOrNull(wordIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("word_game_screen")
    ) {
        TabRow(selectedTabIndex = selectedMode) {
            Tab(
                selected = selectedMode == 0,
                onClick = {
                    soundManager.playTap()
                    selectedMode = 0
                },
                text = { Text("🔤 Gara e Shkronjave") },
                modifier = Modifier.testTag("word_tab_scramble")
            )
            Tab(
                selected = selectedMode == 1,
                onClick = {
                    soundManager.playTap()
                    selectedMode = 1
                },
                text = { Text("🎈 Qëllo Fjalën") },
                modifier = Modifier.testTag("word_tab_mystery")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTag == null,
                    onClick = {
                        soundManager.playTap()
                        selectedTag = null
                    },
                    label = { Text("🌟 Të gjitha") }
                )
                WordSubjectTag.entries.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = {
                            soundManager.playTap()
                            selectedTag = tag
                        },
                        label = { Text("${tag.emoji} ${tag.label}") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "Fjala ${wordIndex + 1} / ${roundPuzzles.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = "💎 $score pikë • 🔥 x${streak.coerceAtLeast(1)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (selectedMode == 0) {
                WordScrambleBoard(
                    puzzle = currentPuzzle,
                    streak = streak,
                    soundManager = soundManager,
                    onSolved = { points ->
                        score += points
                        solvedCount++
                        streak++
                    },
                    onSkip = {
                        streak = 0
                    },
                    onNext = {
                        if (wordIndex < roundPuzzles.lastIndex) {
                            wordIndex++
                        } else {
                            finished = true
                        }
                    },
                    isLast = wordIndex == roundPuzzles.lastIndex
                )
            } else {
                MysteryWordBoard(
                    puzzle = currentPuzzle,
                    streak = streak,
                    soundManager = soundManager,
                    onSolved = { points ->
                        score += points
                        solvedCount++
                        streak++
                    },
                    onFailed = {
                        streak = 0
                    },
                    onNext = {
                        if (wordIndex < roundPuzzles.lastIndex) {
                            wordIndex++
                        } else {
                            finished = true
                        }
                    },
                    isLast = wordIndex == roundPuzzles.lastIndex
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordScrambleBoard(
    puzzle: WordPuzzleItem,
    streak: Int,
    soundManager: SoundManager,
    onSolved: (points: Int) -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    isLast: Boolean
) {
    val tts = rememberTextToSpeechHelper()
    val scrambled = remember(puzzle.id) {
        val list = puzzle.word.mapIndexed { i, ch -> IndexedChar(i, ch) }.shuffled()
        if (list.map { it.char }.joinToString("") == puzzle.word && list.size >= 2) {
            list.reversed()
        } else {
            list
        }
    }
    val chosenTiles = remember(puzzle.id) { mutableStateListOf<IndexedChar>() }
    var showHint by remember(puzzle.id) { mutableStateOf(false) }
    var wordStatus by remember(puzzle.id) { mutableStateOf<String?>(null) } // null, "won", "skipped"

    val builtWord = chosenTiles.map { it.char }.joinToString("")

    LaunchedEffect(builtWord) {
        if (wordStatus == null && builtWord.length == puzzle.word.length) {
            if (builtWord == puzzle.word) {
                wordStatus = "won"
                soundManager.playCorrect(streak + 1)
                val pts = if (showHint) 15 else 25
                onSolved(pts)
            } else {
                soundManager.playWrong()
            }
        }
    }

    ClueCard(
        puzzle = puzzle,
        showHint = showHint,
        tts = tts,
        soundManager = soundManager
    )

    // Answer slots
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (wordStatus) {
                "won" -> Color(0xFFDCFCE7)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (wordStatus == "won") Color(0xFF16A34A) else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Fjala jote (${builtWord.length}/${puzzle.word.length}):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (slotIdx in puzzle.word.indices) {
                    val placed = chosenTiles.getOrNull(slotIdx)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (placed != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = placed != null && wordStatus == null) {
                                soundManager.playTap()
                                chosenTiles.removeAt(slotIdx)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = placed?.char?.toString() ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (placed != null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (wordStatus == null && builtWord.length == puzzle.word.length && builtWord != puzzle.word) {
                Text(
                    text = "Provo përsëri — prek shkronjat sipër për t'i rregulluar!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    // Scrambled tile rack
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        scrambled.forEach { item ->
            val used = item in chosenTiles
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else Color(0xFFFEF3C7),
                border = BorderStroke(
                    1.dp,
                    if (used) Color.Transparent else Color(0xFFF59E0B)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !used && wordStatus == null) {
                        tts.stop()
                        soundManager.playTap()
                        chosenTiles.add(item)
                    }
                    .testTag("scramble_tile_${item.index}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (used) "" else item.char.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }

    if (wordStatus == null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    soundManager.playTap()
                    showHint = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ndihmë")
            }
            OutlinedButton(
                onClick = {
                    soundManager.playTap()
                    chosenTiles.clear()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pastro")
            }
            OutlinedButton(
                onClick = {
                    soundManager.playWrong()
                    wordStatus = "skipped"
                    onSkip()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Zbulo")
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (wordStatus == "won") Color(0xFFDCFCE7) else MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (wordStatus == "won") {
                    "🎉 Saktë! Fjala është ${puzzle.word}!"
                } else {
                    "💡 Fjala e saktë ishte: ${puzzle.word}"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
        Button(
            onClick = {
                soundManager.playTap()
                onNext()
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("word_next_button")
        ) {
            Text(if (isLast) "Shiko Rezultatin" else "Fjala Tjetër")
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MysteryWordBoard(
    puzzle: WordPuzzleItem,
    streak: Int,
    soundManager: SoundManager,
    onSolved: (points: Int) -> Unit,
    onFailed: () -> Unit,
    onNext: () -> Unit,
    isLast: Boolean
) {
    val tts = rememberTextToSpeechHelper()
    val guessed = remember(puzzle.id) { mutableStateListOf<Char>() }
    var wrongGuesses by remember(puzzle.id) { mutableIntStateOf(0) }
    var showHint by remember(puzzle.id) { mutableStateOf(false) }
    var outcome by remember(puzzle.id) { mutableStateOf<String?>(null) } // "won", "lost"
    val maxWrong = 6

    val alphabet = remember {
        ('A'..'Z').toList() + listOf('Ç', 'Ë')
    }

    val allRevealed = puzzle.word.all { it in guessed }

    LaunchedEffect(allRevealed, wrongGuesses) {
        if (outcome == null) {
            if (allRevealed) {
                outcome = "won"
                soundManager.playCorrect(streak + 1)
                onSolved(if (wrongGuesses <= 1) 25 else 15)
            } else if (wrongGuesses >= maxWrong) {
                outcome = "lost"
                soundManager.playWrong()
                onFailed()
            }
        }
    }

    ClueCard(
        puzzle = puzzle,
        showHint = showHint,
        tts = tts,
        soundManager = soundManager
    )

    // Balloons + Masked Word
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(maxWrong) { idx ->
                    val intact = idx < (maxWrong - wrongGuesses)
                    Text(
                        text = if (intact) "🎈" else "💥",
                        fontSize = 24.sp
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                puzzle.word.forEach { ch ->
                    val visible = ch in guessed || outcome == "lost"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ch in guessed) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (visible) ch.toString() else "_",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (outcome == "lost" && ch !in guessed) Color(0xFFDC2626) else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }
    }

    if (outcome == null) {
        OutlinedButton(
            onClick = {
                soundManager.playTap()
                showHint = true
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Shiko Ndihmën")
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            alphabet.forEach { letter ->
                val used = letter in guessed
                val hit = used && letter in puzzle.word
                val miss = used && letter !in puzzle.word
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        hit -> Color(0xFFDCFCE7)
                        miss -> Color(0xFFFEE2E2)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            hit -> Color(0xFF16A34A)
                            miss -> Color(0xFFEF4444)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 40.dp, height = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !used && outcome == null) {
                            tts.stop()
                            guessed.add(letter)
                            if (letter in puzzle.word) {
                                soundManager.playTap()
                            } else {
                                wrongGuesses++
                                soundManager.playWrong()
                            }
                        }
                        .testTag("mystery_key_$letter")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                miss -> Color(0xFFB91C1C)
                                hit -> Color(0xFF15803D)
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (outcome == "won") Color(0xFFDCFCE7) else MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (outcome == "won") {
                    "🎉 Bravo! E gjete fjalën ${puzzle.word}!"
                } else {
                    "🎈 Tollumbacet plasën! Fjala ishte: ${puzzle.word}"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
        Button(
            onClick = {
                soundManager.playTap()
                onNext()
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("mystery_next_button")
        ) {
            Text(if (isLast) "Shiko Rezultatin" else "Fjala Tjetër")
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun ClueCard(
    puzzle: WordPuzzleItem,
    showHint: Boolean,
    tts: com.example.audio.TextToSpeechHelper,
    soundManager: SoundManager
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${puzzle.subject.emoji} ${puzzle.subject.label}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                SpeakQuestionButton(
                    tts = tts,
                    tag = "word_${puzzle.id}",
                    speechText = puzzle.clue,
                    soundManager = soundManager,
                    testTagName = "word_tts_button"
                )
            }
            Text(
                text = puzzle.clue,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            if (showHint) {
                Text(
                    text = "💡 Ndihmë: ${puzzle.hint}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB45309)
                )
            }
        }
    }
}
