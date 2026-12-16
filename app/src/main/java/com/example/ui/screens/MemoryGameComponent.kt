package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.Lesson
import com.example.data.Subject
import kotlinx.coroutines.delay

private data class MemoryCardItem(
    val uid: Int,
    val pairIndex: Int,
    val text: String,
    val isConcept: Boolean
)

@Composable
fun MemoryFlipGame(
    subject: Subject,
    lesson: Lesson,
    soundManager: SoundManager,
    onFinished: (moves: Int) -> Unit
) {
    val cards = remember(lesson.id) {
        val list = lesson.gameData.pairs.flatMapIndexed { pairIdx, pair ->
            listOf(
                MemoryCardItem(pairIdx * 2, pairIdx, pair.left, true),
                MemoryCardItem(pairIdx * 2 + 1, pairIdx, pair.right, false)
            )
        }
        // Deterministic shuffle based on lesson ID
        val mutable = list.toMutableList()
        var seed = lesson.id.hashCode().toUInt()
        for (i in mutable.lastIndex downTo 1) {
            seed = seed * 1664525u + 1013904223u
            val j = (seed % (i + 1).toUInt()).toInt()
            val tmp = mutable[i]
            mutable[i] = mutable[j]
            mutable[j] = tmp
        }
        mutable.toList()
    }

    val matchedPairs = remember(lesson.id) { mutableStateListOf<Int>() }
    val flippedCardUids = remember(lesson.id) { mutableStateListOf<Int>() }
    var isCheckingMismatch by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var matchStreak by remember { mutableIntStateOf(0) }
    var bannerText by remember { mutableStateOf("Kthe dy karta për të gjetur konceptin dhe shpjegimin e tij!") }

    LaunchedEffect(isCheckingMismatch) {
        if (isCheckingMismatch && flippedCardUids.size == 2) {
            delay(750L)
            flippedCardUids.clear()
            isCheckingMismatch = false
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = bannerText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = "$moves lëvizje",
                    style = MaterialTheme.typography.labelLarge,
                    color = subject.color,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }

    val rows = remember(cards) { cards.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowCards ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCards.forEach { card ->
                    val isMatched = card.pairIndex in matchedPairs
                    val isFaceUp = isMatched || card.uid in flippedCardUids
                    val rotationY by animateFloatAsState(
                        targetValue = if (isFaceUp) 180f else 0f,
                        animationSpec = tween(durationMillis = 280),
                        label = "card_flip_${card.uid}"
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                                isFaceUp -> MaterialTheme.colorScheme.surface
                                else -> subject.color
                            }
                        ),
                        border = BorderStroke(
                            width = if (isMatched) 2.dp else 1.dp,
                            color = if (isMatched) MaterialTheme.colorScheme.tertiary else subject.color
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 106.dp)
                            .graphicsLayer {
                                this.rotationY = rotationY
                                cameraDistance = 12f * density
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !isFaceUp && !isCheckingMismatch) {
                                soundManager.playCardFlip()
                                flippedCardUids.add(card.uid)
                                if (flippedCardUids.size == 2) {
                                    moves++
                                    val first = cards.first { it.uid == flippedCardUids[0] }
                                    val second = cards.first { it.uid == flippedCardUids[1] }
                                    if (first.pairIndex == second.pairIndex) {
                                        matchedPairs.add(first.pairIndex)
                                        flippedCardUids.clear()
                                        matchStreak++
                                        soundManager.playCorrect(matchStreak)
                                        bannerText = "🎉 Fantastike! Gjete një çift!"
                                        if (matchedPairs.size == lesson.gameData.pairs.size) {
                                            onFinished(moves)
                                        }
                                    } else {
                                        matchStreak = 0
                                        soundManager.playWrong()
                                        bannerText = "🔄 Provo përsëri — mbaj mend vendet!"
                                        isCheckingMismatch = true
                                    }
                                }
                            }
                            .testTag("memory_card_${card.uid}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 106.dp)
                                .padding(12.dp)
                                .graphicsLayer {
                                    if (rotationY > 90f) {
                                        this.rotationY = 180f
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (rotationY <= 90f) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = subject.emoji, fontSize = 24.sp)
                                    Text(
                                        text = "?",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            } else {
                                Text(
                                    text = card.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (card.isConcept) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
