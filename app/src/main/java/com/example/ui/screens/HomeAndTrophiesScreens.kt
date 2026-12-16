package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.data.Subject
import com.example.ui.components.AdventureWheelDialog
import com.example.ui.components.FunModesHub
import com.example.ui.components.MascotAndLevelCard
import com.example.ui.components.bouncyPress

@Composable
fun HomeScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onSubjectClick: (String) -> Unit,
    onAdventureLessonClick: (subjectId: String, lessonId: String) -> Unit,
    onOpenDuel: () -> Unit,
    onOpenBlitz: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenMascotShop: () -> Unit,
    onOpenSmartTutor: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    onMascotCheer: () -> Unit
) {
    val completedSet = profile.completedLessonIds.toSet()
    val totalLessons = CurriculumRepository.totalLessonCount
    val completedCount = completedSet.count { !CurriculumRepository.isAssessmentId(it) }
    val overallProgress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f
    val availableStars = (profile.totalStars - extras.spentStars).coerceAtLeast(0L)
    var showAdventureWheel by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val subjectRows = CurriculumRepository.subjects.chunked(columns)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                HeroWelcomeBanner(
                    studentName = profile.studentName,
                    totalStars = profile.totalStars.toInt(),
                    completedCount = completedCount,
                    totalLessons = totalLessons,
                    overallProgress = overallProgress
                )
            }

            item {
                MascotAndLevelCard(
                    studentName = profile.studentName,
                    avatarEmoji = profile.avatarEmoji,
                    totalStars = profile.totalStars.toInt(),
                    extras = extras,
                    onOpenAdventureWheel = {
                        soundManager.playTap()
                        showAdventureWheel = true
                    },
                    onMascotTap = {
                        soundManager.playStarPop()
                        onMascotCheer()
                    }
                )
            }

            item {
                FunModesHub(
                    availableStars = availableStars,
                    blitzHighScore = extras.blitzHighScore,
                    onOpenDuel = onOpenDuel,
                    onOpenBlitz = onOpenBlitz,
                    onOpenFlashcards = onOpenFlashcards,
                    onOpenMascotShop = onOpenMascotShop,
                    onOpenSmartTutor = onOpenSmartTutor,
                    onOpenVideoStudio = onOpenVideoStudio
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lëndët e Klasës së 4-t",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "9 lëndë",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(subjectRows) { rowSubjects ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowSubjects.forEach { subj ->
                        val doneInSubj = subj.allLessons.count { it.id in completedSet }
                        SubjectCard(
                            subject = subj,
                            completedCount = doneInSubj,
                            onClick = { onSubjectClick(subj.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowSubjects.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showAdventureWheel) {
        AdventureWheelDialog(
            completedLessonIds = completedSet,
            soundManager = soundManager,
            onDismiss = { showAdventureWheel = false },
            onPlayLesson = { subjectId, lessonId ->
                showAdventureWheel = false
                onAdventureLessonClick(subjectId, lessonId)
            }
        )
    }
}

@Composable
private fun HeroWelcomeBanner(
    studentName: String,
    totalStars: Int,
    completedCount: Int,
    totalLessons: Int,
    overallProgress: Float
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.img_hero_learning),
                contentDescription = stringResource(R.string.hero_banner_desc),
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
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
                                Color(0xFF6366F1).copy(alpha = 0.72f)
                            )
                        )
                    )
            )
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
                            text = "Gati për aventura, $studentName?",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Zgjidh një lëndë, luaj mini-lojëra dhe fito yje!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progresi i përgjithshëm",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "$completedCount / $totalLessons mësime • ⭐ $totalStars",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { overallProgress.coerceIn(0f, 1f) },
                        color = Color(0xFFFBBF24),
                        trackColor = Color.White.copy(alpha = 0.25f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    completedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = subject.totalLessons.coerceAtLeast(1)
    val progress = completedCount.toFloat() / total
    val interactionSource = remember(subject.id) { MutableInteractionSource() }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subject.color.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .bouncyPress(interactionSource)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("home_subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = subject.bgLight,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = subject.emoji, fontSize = 23.sp)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = subject.color.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "$completedCount/$total",
                        style = MaterialTheme.typography.labelSmall,
                        color = subject.color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Image(
                    painter = painterResource(id = subjectArtworkRes(subject.id)),
                    contentDescription = subject.emri,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Text(
                    text = subject.emri,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$total mësime",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = subject.color,
                trackColor = subject.color.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}

fun subjectArtworkRes(subjectId: String): Int = when (subjectId) {
    "matematike", "dituri_natyre", "tik" -> R.drawable.img_stem_lab
    "gjuhe_shqipe", "histori", "gjeografi", "edukate_shoqerore" -> R.drawable.img_albania_heritage
    else -> R.drawable.img_creative_world
}
