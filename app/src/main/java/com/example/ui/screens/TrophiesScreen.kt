package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiMediaRepository
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.StudentProfile
import com.example.data.TrophyCategory
import com.example.ui.components.AiPosterDialog
import com.example.ui.components.bouncyPress
import com.example.ui.components.computeStudentLevel

private enum class TrophyFilter(val label: String) {
    ALL("Të gjitha"),
    UNLOCKED("Të fituara"),
    LOCKED("Për t'u fituar"),
    QUIZ("🎯 Kuize"),
    GAME("🎮 Mini-Lojëra"),
    MASTERY("⭐ Yje & Lëndë")
}

@Composable
fun TrophiesScreen(
    profile: StudentProfile,
    subjectsTouched: Int,
    soundManager: SoundManager,
    aiMediaRepository: AiMediaRepository? = null,
    onTrophyTap: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedFilter by rememberSaveable { mutableStateOf(TrophyFilter.ALL) }
    var showPosterDialog by remember { mutableStateOf(false) }

    val completedSet = profile.completedLessonIds.toSet()
    val stars = profile.totalStars.toInt()
    val completedCount = completedSet.count { !CurriculumRepository.isAssessmentId(it) }
    val quizzes = profile.quizzesCompleted.toInt()
    val games = profile.gamesCompleted.toInt()
    val levelInfo = remember(stars) { computeStudentLevel(stars) }

    val allTrophies = CurriculumRepository.trophies
    val unlockedCount = allTrophies.count {
        it.isUnlocked(stars, completedCount, quizzes, games, subjectsTouched)
    }
    val collectionRatio = (unlockedCount.toFloat() / allTrophies.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    val filteredTrophies = remember(selectedFilter, stars, completedCount, quizzes, games, subjectsTouched) {
        allTrophies.filter { trophy ->
            val unlocked = trophy.isUnlocked(stars, completedCount, quizzes, games, subjectsTouched)
            when (selectedFilter) {
                TrophyFilter.ALL -> true
                TrophyFilter.UNLOCKED -> unlocked
                TrophyFilter.LOCKED -> !unlocked
                TrophyFilter.QUIZ -> trophy.category == TrophyCategory.QUIZ
                TrophyFilter.GAME -> trophy.category == TrophyCategory.GAME
                TrophyFilter.MASTERY -> trophy.category == TrophyCategory.MASTERY
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_trophy_confetti),
                        contentDescription = "Kupa e trofeve",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(text = levelInfo.emoji, fontSize = 38.sp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Koleksioni • Niveli ${levelInfo.level}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${levelInfo.title} • $unlockedCount/${allTrophies.size} medalje të fituara",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "$quizzes kuize • $games lojëra • $subjectsTouched/9 lëndë",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { collectionRatio },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )

                        if (aiMediaRepository != null) {
                            Button(
                                onClick = {
                                    soundManager.playTap()
                                    showPosterDialog = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_ai_poster_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("🎨 Krijo Posterin Tënd të Fitores (AI)")
                            }
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(TrophyFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = {
                            soundManager.playTap()
                            selectedFilter = filter
                        },
                        label = { Text(filter.label) },
                        modifier = Modifier.testTag("trophy_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredTrophies.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (selectedFilter == TrophyFilter.UNLOCKED) "🌱" else "🏆",
                            fontSize = 34.sp
                        )
                        Text(
                            text = if (selectedFilter == TrophyFilter.UNLOCKED) {
                                "Ende nuk ke fituar medalje në këtë kategori."
                            } else {
                                "Bravo! I ke fituar të gjitha medaljet!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Përfundo kuize dhe mini-lojëra për të mbledhur trofe të rinj!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredTrophies, key = { it.id }) { trophy ->
                val unlocked = trophy.isUnlocked(stars, completedCount, quizzes, games, subjectsTouched)
                val fraction = trophy.progressFraction(stars, completedCount, quizzes, games, subjectsTouched)
                val progressText = trophy.progressText(stars, completedCount, quizzes, games, subjectsTouched)
                val interactionSource = remember(trophy.id) { MutableInteractionSource() }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                    ),
                    border = if (unlocked) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f))
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPress(interactionSource)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(interactionSource = interactionSource, indication = null) {
                            if (unlocked) {
                                soundManager.playCelebration()
                                onTrophyTap("🏆 E fitove medaljen \"${trophy.title}\" (${trophy.tierLabel})!")
                            } else {
                                soundManager.playTap()
                                onTrophyTap("🔒 \"${trophy.title}\": ${trophy.description} ($progressText)")
                            }
                        }
                        .testTag("trophy_card_${trophy.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (unlocked) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = trophy.emoji,
                                        fontSize = 28.sp,
                                        modifier = Modifier.alpha(if (unlocked) 1f else 0.45f)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = trophy.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (unlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "E fituar",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "E bllokuar",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${trophy.tierLabel} • ${trophy.category.emoji} ${trophy.category.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = trophy.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (unlocked) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ) {
                                Text(
                                    text = if (unlocked) "✓ Fituar" else trophy.requirementLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (!unlocked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surface,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Progresi sipas Lëndëve",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(CurriculumRepository.subjects) { subj ->
            val done = subj.allLessons.count { it.id in completedSet }
            val total = subj.totalLessons.coerceAtLeast(1)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = subj.emoji, fontSize = 18.sp)
                            Text(text = subj.emri, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "$done / $total",
                            style = MaterialTheme.typography.labelSmall,
                            color = subj.color
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (done.toFloat() / total).coerceIn(0f, 1f) },
                        color = subj.color,
                        trackColor = subj.color.copy(alpha = 0.14f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }

    if (showPosterDialog && aiMediaRepository != null) {
        AiPosterDialog(
            studentName = profile.studentName,
            aiMediaRepository = aiMediaRepository,
            soundManager = soundManager,
            onDismiss = { showPosterDialog = false }
        )
    }
}
