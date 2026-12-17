package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.remember
import com.example.data.CurriculumRepository
import com.example.data.LeaderboardEntry
import com.example.data.StreakAndWeeklyHelper
import com.example.data.StudentProfile
import com.example.ui.UiState
import com.example.ui.components.computeStudentLevel
import kotlin.math.abs

@Composable
fun LeaderboardScreen(
    currentProfile: StudentProfile,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    onOpenDuel: () -> Unit = {},
    onOpenSubject: (String) -> Unit = {},
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    when (leaderboardState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Po ngarkohet renditja live...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "⚠️", fontSize = 36.sp)
                    Text(
                        text = leaderboardState.message,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(onClick = onRetry) {
                        Text("Provo përsëri")
                    }
                }
            }
        }

        is UiState.Success -> {
            val entries = leaderboardState.data
            val myRankIndex = entries.indexOfFirst { it.userId == currentProfile.userId }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("leaderboard_screen")
            ) {
                item {
                    LeaderboardHeroCard(
                        studentName = currentProfile.studentName,
                        totalStars = currentProfile.totalStars,
                        myRank = if (myRankIndex >= 0) myRankIndex + 1 else null,
                        totalPlayers = entries.size
                    )
                }

                item {
                    val weekKey = remember { StreakAndWeeklyHelper.currentWeekKey() }
                    val featuredSubject = remember(weekKey) {
                        val subjects = CurriculumRepository.subjects
                        val idx = abs(weekKey.hashCode()) % subjects.size
                        subjects[idx]
                    }
                    val topLeader = entries.firstOrNull()
                    WeeklyClassChallengeCard(
                        weekKey = weekKey,
                        featuredSubjectEmoji = featuredSubject.emoji,
                        featuredSubjectName = featuredSubject.emri,
                        leaderName = topLeader?.studentName,
                        starsToFirst = ((topLeader?.totalStars ?: currentProfile.totalStars) - currentProfile.totalStars).coerceAtLeast(0L),
                        onOpenSubject = { onOpenSubject(featuredSubject.id) },
                        onOpenDuel = onOpenDuel
                    )
                }

                if (entries.isNotEmpty()) {
                    item {
                        PodiumSection(topThree = entries.take(3), currentUserId = currentProfile.userId)
                    }
                }

                item {
                    Text(
                        text = "🏅 Renditja e Përgjithshme (${entries.size} nxënës)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (entries.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🌟", fontSize = 36.sp)
                                Text(
                                    text = "Ti je i pari në renditje!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Fito yje te kuizet dhe mini-lojërat për të kryesuar klasën.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(entries, key = { _, item -> item.userId }) { idx, entry ->
                        LeaderboardRowCard(
                            rank = idx + 1,
                            entry = entry,
                            isMe = entry.userId == currentProfile.userId
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardHeroCard(
    studentName: String,
    totalStars: Long,
    myRank: Int?,
    totalPlayers: Int
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4338CA)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF4338CA), Color(0xFF7C3AED))
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "🏆", fontSize = 28.sp)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Renditja Live e Klasës",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = if (myRank != null) {
                            "$studentName, je në vendin #$myRank nga $totalPlayers • ⭐ $totalStars"
                        } else {
                            "$studentName • ⭐ $totalStars yje të fituara"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PodiumSection(topThree: List<LeaderboardEntry>, currentUserId: String) {
    val medals = listOf("🥇", "🥈", "🥉")
    val cardColors = listOf(Color(0xFFFEF3C7), Color(0xFFF1F5F9), Color(0xFFFFEDD5))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        topThree.forEachIndexed { idx, entry ->
            val isMe = entry.userId == currentUserId
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardColors[idx]),
                border = if (isMe) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = medals[idx], fontSize = 26.sp)
                    Text(text = entry.avatarEmoji, fontSize = 28.sp)
                    Text(
                        text = if (isMe) "${entry.studentName} (Ti)" else entry.studentName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "⭐ ${entry.totalStars}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )
                    Spacer(modifier = Modifier.height(if (idx == 0) 10.dp else 0.dp))
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    entry: LeaderboardEntry,
    isMe: Boolean
) {
    val level = computeStudentLevel(entry.totalStars.toInt())
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isMe) 2.dp else 1.dp,
            color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_row_$rank")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = when (rank) {
                    1 -> Color(0xFFFDE047)
                    2 -> Color(0xFFE2E8F0)
                    3 -> Color(0xFFFDBA74)
                    else -> MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            Text(text = entry.avatarEmoji, fontSize = 26.sp)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${entry.studentName} • Ti" else entry.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${level.emoji} Niveli ${level.level} • ${entry.lessonsCount} mësime",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFFFEF3C7)
            ) {
                Text(
                    text = "⭐ ${entry.totalStars}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFB45309),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyClassChallengeCard(
    weekKey: String,
    featuredSubjectEmoji: String,
    featuredSubjectName: String,
    leaderName: String?,
    starsToFirst: Long,
    onOpenSubject: () -> Unit,
    onOpenDuel: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_class_challenge_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🏅", fontSize = 26.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sfida e Klasës ($weekKey)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Lënda e javës: $featuredSubjectEmoji $featuredSubjectName",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = when {
                    leaderName == null -> "Bëhu i pari në renditje duke zgjidhur kuize te $featuredSubjectName!"
                    starsToFirst == 0L -> "👑 Ti je në vendin #1! Vazhdo te $featuredSubjectName dhe ruaj kreun!"
                    else -> "Të duhen edhe ⭐ $starsToFirst yje për të kaluar $leaderName në vendin #1!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenSubject,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("leaderboard_featured_subject_btn")
                ) {
                    Text("$featuredSubjectEmoji Hap Lëndën", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenDuel,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("leaderboard_duel_btn")
                ) {
                    Text("⚔️ Luaj Duel", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
