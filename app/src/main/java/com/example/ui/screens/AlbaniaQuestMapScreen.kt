package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.data.AlbaniaMapStop
import com.example.data.AlbaniaQuestCatalog
import com.example.data.CurriculumRepository
import com.example.data.MascotShopCatalog
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile

@Composable
fun AlbaniaQuestMapScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onClaimTreasure: (stop: AlbaniaMapStop) -> Unit,
    onOpenRecommendedLesson: (subjectId: String, lessonId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val completedSet = remember(profile.completedLessonIds) { profile.completedLessonIds.toSet() }
    val completedLessonCount = remember(completedSet) {
        completedSet.count { !CurriculumRepository.isAssessmentId(it) }
    }
    val stops = AlbaniaQuestCatalog.stops
    val unlockedCount = remember(completedLessonCount) {
        stops.count { completedLessonCount >= it.requiredLessons }
    }
    val currentStopIndex = remember(completedLessonCount) {
        stops.indexOfLast { completedLessonCount >= it.requiredLessons }.coerceAtLeast(0)
    }

    var selectedStop by remember { mutableStateOf(stops[currentStopIndex]) }
    val companionEmoji = MascotShopCatalog.findById(extras.equippedCompanionId)?.emoji ?: profile.avatarEmoji

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("albania_quest_map_screen")
    ) {
        item {
            MapHeroCard(
                studentName = profile.studentName,
                companionEmoji = companionEmoji,
                unlockedCount = unlockedCount,
                totalStops = stops.size,
                completedLessons = completedLessonCount
            )
        }

        item {
            SelectedStopDetailCard(
                stop = selectedStop,
                isUnlocked = completedLessonCount >= selectedStop.requiredLessons,
                isClaimed = selectedStop.id in extras.claimedMapStopIds,
                completedLessons = completedLessonCount,
                soundManager = soundManager,
                onClaimTreasure = { onClaimTreasure(selectedStop) },
                onGoToLesson = {
                    val subject = CurriculumRepository.findSubject(selectedStop.recommendedSubjectId)
                    val targetLesson = subject?.allLessons?.firstOrNull { it.id !in completedSet }
                        ?: subject?.allLessons?.firstOrNull()
                    if (subject != null && targetLesson != null) {
                        soundManager.playTap()
                        onOpenRecommendedLesson(subject.id, targetLesson.id)
                    }
                }
            )
        }

        item {
            Text(
                text = "🗺️ Rrugëtimi nëpër Shqipëri",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        itemsIndexed(stops, key = { _, stop -> stop.id }) { index, stop ->
            val unlocked = completedLessonCount >= stop.requiredLessons
            val claimed = stop.id in extras.claimedMapStopIds
            val isCurrent = index == currentStopIndex
            val isSelected = selectedStop.id == stop.id

            MapTrailNodeRow(
                stop = stop,
                index = index,
                total = stops.size,
                isUnlocked = unlocked,
                isClaimed = claimed,
                isCurrent = isCurrent,
                isSelected = isSelected,
                travelerEmoji = companionEmoji,
                onSelect = {
                    soundManager.playTap()
                    selectedStop = stop
                }
            )
        }
    }
}

@Composable
private fun MapHeroCard(
    studentName: String,
    companionEmoji: String,
    unlockedCount: Int,
    totalStops: Int,
    completedLessons: Int
) {
    val progress = (unlockedCount.toFloat() / totalStops.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.img_albania_heritage),
                contentDescription = "Harta e Shqipërisë",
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
                                Color(0xFF0F766E).copy(alpha = 0.92f),
                                Color(0xFF0369A1).copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = companionEmoji, fontSize = 28.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Udhëtimi i $studentName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Përfundo mësime për të hapur çdo qytet e thesarin e tij!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$unlockedCount / $totalStops ndalesa të hapura",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$completedLessons mësime të kryera",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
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

@Composable
private fun SelectedStopDetailCard(
    stop: AlbaniaMapStop,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    completedLessons: Int,
    soundManager: SoundManager,
    onClaimTreasure: () -> Unit,
    onGoToLesson: () -> Unit
) {
    val subject = CurriculumRepository.findSubject(stop.recommendedSubjectId)
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, stop.accentColor.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_selected_stop_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = stop.accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = stop.emoji, fontSize = 28.sp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stop.order}. ${stop.city} • ${stop.region}",
                        style = MaterialTheme.typography.labelMedium,
                        color = stop.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stop.landmark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isClaimed) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = if (isClaimed) "✓ Marrë" else "+${stop.treasureStars} ⭐",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isClaimed) Color(0xFF15803D) else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stop.funFact,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (isUnlocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isClaimed) {
                        Button(
                            onClick = {
                                soundManager.playCelebration()
                                onClaimTreasure()
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("claim_map_treasure_${stop.id}")
                        ) {
                            Text("🎁 Hap Thesarin (+${stop.treasureStars} ⭐)", color = Color.White)
                        }
                    }
                    FilledTonalButton(
                        onClick = onGoToLesson,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("map_recommended_lesson_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(subject?.emri ?: "Mëso", maxLines = 1)
                    }
                }
            } else {
                val missing = (stop.requiredLessons - completedLessons).coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🔒 ${stop.challengeNote} (Edhe $missing mësime)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(
                        onClick = onGoToLesson,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = stop.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("map_unlock_lesson_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fito mësime te ${subject?.emri ?: "Lënda"}", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapTrailNodeRow(
    stop: AlbaniaMapStop,
    index: Int,
    total: Int,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    isCurrent: Boolean,
    isSelected: Boolean,
    travelerEmoji: String,
    onSelect: () -> Unit
) {
    val alignRight = index % 2 == 1
    val infinite = rememberInfiniteTransition(label = "map_traveler")
    val bobY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (alignRight) Arrangement.End else Arrangement.Start
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isSelected -> stop.accentColor.copy(alpha = 0.14f)
                        isUnlocked -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    }
                ),
                border = BorderStroke(
                    width = if (isSelected || isCurrent) 2.dp else 1.dp,
                    color = when {
                        isSelected -> stop.accentColor
                        isCurrent -> Color(0xFFF59E0B)
                        isUnlocked -> stop.accentColor.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onSelect)
                    .testTag("map_stop_${stop.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isUnlocked) stop.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isUnlocked) {
                                Text(text = stop.emoji, fontSize = 23.sp)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "E kyçur",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${stop.order}. ${stop.city}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isCurrent) {
                                Text(
                                    text = travelerEmoji,
                                    fontSize = 18.sp,
                                    modifier = Modifier.graphicsLayer { translationY = bobY }
                                )
                            }
                        }
                        Text(
                            text = stop.landmark,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isClaimed) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Thesari i marrë",
                            tint = Color(0xFF16A34A)
                        )
                    } else if (isUnlocked) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = "🎁 +${stop.treasureStars}⭐",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "${stop.requiredLessons} mësime",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (index < total - 1) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                val startX = if (alignRight) size.width * 0.72f else size.width * 0.28f
                val endX = if (alignRight) size.width * 0.28f else size.width * 0.72f
                val path = Path().apply {
                    moveTo(startX, 0f)
                    cubicTo(
                        startX, size.height * 0.5f,
                        endX, size.height * 0.5f,
                        endX, size.height
                    )
                }
                drawPath(
                    path = path,
                    color = if (isUnlocked) stop.accentColor.copy(alpha = 0.65f) else Color(0xFFCBD5E1),
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
                drawCircle(
                    color = if (isUnlocked) Color(0xFFF59E0B) else Color(0xFF94A3B8),
                    radius = 5f,
                    center = Offset((startX + endX) / 2f, size.height / 2f)
                )
            }
        }
    }
}
