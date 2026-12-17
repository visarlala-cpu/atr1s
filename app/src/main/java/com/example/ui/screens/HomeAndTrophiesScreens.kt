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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.data.AppToolsCatalog
import com.example.data.CurriculumRepository
import com.example.data.Lesson
import com.example.data.SmartCurriculumHelper
import com.example.data.StreakAndWeeklyHelper
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.data.Subject
import com.example.ui.AppScreen
import com.example.ui.components.AdventureWheelDialog
import com.example.ui.components.MascotAndLevelCard
import com.example.ui.components.bouncyPress

@Composable
fun HomeScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    todayDate: String,
    soundManager: SoundManager,
    onSubjectClick: (String) -> Unit,
    onAdventureLessonClick: (subjectId: String, lessonId: String) -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onClaimDailyChest: () -> Unit,
    onClaimWeeklyChallenge: () -> Unit = {},
    onMascotCheer: () -> Unit
) {
    val completedSet = profile.completedLessonIds.toSet()
    val totalLessons = CurriculumRepository.totalLessonCount
    val completedCount = completedSet.count { !CurriculumRepository.isAssessmentId(it) }
    val overallProgress = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f
    var showAdventureWheel by remember { mutableStateOf(false) }
    var homeSearch by rememberSaveable { mutableStateOf("") }

    val searchResults = remember(homeSearch) { SmartCurriculumHelper.searchAll(homeSearch) }
    val nextRecommended = remember(completedSet) {
        SmartCurriculumHelper.findNextRecommendedLesson(completedSet)
    }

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

            // Unified Search Bar
            item {
                OutlinedTextField(
                    value = homeSearch,
                    onValueChange = { homeSearch = it },
                    singleLine = true,
                    placeholder = { Text("🔍 Kërko mësim, lojë ose laborator...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (homeSearch.isNotEmpty()) {
                            IconButton(onClick = { homeSearch = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Pastro kërkimin")
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_smart_search_input")
                )
            }

            // Search Results when active
            if (homeSearch.trim().length >= 2) {
                item {
                    SearchResultsCard(
                        query = homeSearch,
                        tools = searchResults.matchingTools,
                        lessons = searchResults.matchingLessons,
                        onOpenTool = { tool ->
                            soundManager.playTap()
                            onOpenScreen(tool.screen)
                        },
                        onOpenLesson = { subj, lesson ->
                            soundManager.playTap()
                            onAdventureLessonClick(subj.id, lesson.id)
                        }
                    )
                }
            }

            // Daily Quests Card
            item {
                DailyQuestsCard(
                    extras = extras,
                    todayDate = todayDate,
                    onClaimChest = onClaimDailyChest,
                    onGoQuiz = {
                        nextRecommended?.let { (subj, lesson) ->
                            soundManager.playTap()
                            onAdventureLessonClick(subj.id, lesson.id)
                        }
                    },
                    onGoExplore = {
                        soundManager.playTap()
                        onOpenScreen(AppScreen.ExploreHub)
                    },
                    onGoPlay = {
                        soundManager.playTap()
                        onOpenScreen(AppScreen.ArenaHub)
                    }
                )
            }

            // 7-Day Streak & Weekly Challenge Card
            item {
                StreakAndWeeklyCard(
                    extras = extras,
                    onClaimWeekly = onClaimWeeklyChallenge
                )
            }

            // Mistake Vault Quick Shortcut (visible when mistakes exist)
            if (extras.mistakeQuestionKeys.isNotEmpty()) {
                item {
                    MistakePracticeShortcutCard(
                        mistakeCount = extras.mistakeQuestionKeys.size,
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.MistakeReview)
                        }
                    )
                }
            }

            // Smart Resume Next Lesson
            if (nextRecommended != null) {
                item {
                    SmartResumeCard(
                        subject = nextRecommended.first,
                        lesson = nextRecommended.second,
                        onClick = {
                            soundManager.playTap()
                            onAdventureLessonClick(nextRecommended.first.id, nextRecommended.second.id)
                        }
                    )
                }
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
                    onOpenPetGarden = { onOpenScreen(AppScreen.PetGarden) },
                    onOpenStickerShop = { onOpenScreen(AppScreen.StickerShop) },
                    onMascotTap = {
                        soundManager.playStarPop()
                        onMascotCheer()
                    }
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
                    Column {
                        Text(
                            text = "📚 Lëndët e Klasës së 4-t",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Çdo lëndë ka mësimet, kuizet dhe lojërat e veta brenda!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                        val toolEmojis = remember(subj.id) {
                            AppToolsCatalog.toolsForSubject(subj.id).map { it.emoji }
                        }
                        SubjectCard(
                            subject = subj,
                            completedCount = doneInSubj,
                            toolEmojis = toolEmojis,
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
private fun SearchResultsCard(
    query: String,
    tools: List<com.example.data.AppToolItem>,
    lessons: List<Pair<Subject, Lesson>>,
    onOpenTool: (com.example.data.AppToolItem) -> Unit,
    onOpenLesson: (Subject, Lesson) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tools.isEmpty() && lessons.isEmpty()) {
                Text(
                    text = "Asnjë rezultat për \"$query\". Provo fjalë si 'thyesa', 'planet', 'histori' ose 'piano'.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                tools.take(4).forEach { tool ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenTool(tool) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(tool.emoji, fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(tool.subjectBadge, style = MaterialTheme.typography.labelSmall, color = Color(tool.accentHex))
                        }
                        Text("Hap →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                lessons.take(5).forEach { (subj, lesson) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenLesson(subj, lesson) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(subj.emoji, fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lesson.titulli, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${subj.emri} • ${lesson.kapitulli}", style = MaterialTheme.typography.labelSmall, color = subj.color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("Mëso →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = subj.color)
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuestsCard(
    extras: StudentExtrasState,
    todayDate: String,
    onClaimChest: () -> Unit,
    onGoQuiz: () -> Unit,
    onGoExplore: () -> Unit,
    onGoPlay: () -> Unit
) {
    val isToday = extras.dailyQuestsDate == todayDate
    val quizDone = isToday && extras.dailyQuizDone
    val exploreDone = isToday && extras.dailyExploreDone
    val playDone = isToday && extras.dailyPlayDone
    val doneCount = listOf(quizDone, exploreDone, playDone).count { it }
    val alreadyClaimed = extras.dailyRewardClaimedDate == todayDate

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.2.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("daily_quests_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎯 Misionet e Ditës",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF92400E)
                )
                Surface(shape = CircleShape, color = Color.White) {
                    Text(
                        text = if (alreadyClaimed) "✅ Arka u hap!" else "$doneCount/3 • +12 ⭐",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (alreadyClaimed) Color(0xFF15803D) else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            DailyQuestRow("Përfundo 1 kuiz mësimi", quizDone, onGoQuiz)
            DailyQuestRow("Zbulo 1 botë ose laborator", exploreDone, onGoExplore)
            DailyQuestRow("Luaj 1 mini-lojë ose kujdesu për mikun", playDone, onGoPlay)

            if (doneCount == 3 && !alreadyClaimed) {
                Button(
                    onClick = onClaimChest,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("claim_daily_chest_btn")
                ) {
                    Text("🎁 Hap Arkën Ditore (+12 ⭐)", fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DailyQuestRow(label: String, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !done, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) Color(0xFF16A34A) else Color(0xFFD97706),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
            color = if (done) Color(0xFF15803D) else Color(0xFF451A03),
            modifier = Modifier.weight(1f)
        )
        if (!done) {
            Text(
                text = "Shko →",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309)
            )
        }
    }
}

@Composable
private fun StreakAndWeeklyCard(
    extras: StudentExtrasState,
    onClaimWeekly: () -> Unit
) {
    val weekDays = remember(extras.activeStudyDates) {
        StreakAndWeeklyHelper.weekDaysStatus(extras.activeStudyDates)
    }
    val streak = remember(extras.activeStudyDates) {
        StreakAndWeeklyHelper.currentStreakCount(extras.activeStudyDates)
    }
    val weekKey = remember { StreakAndWeeklyHelper.currentWeekKey() }
    val weeklySpec = remember(weekKey) { StreakAndWeeklyHelper.weeklyChallengeForWeek(weekKey) }
    val weeklyDone = remember(extras.weeklyActivityEntries, weekKey) {
        StreakAndWeeklyHelper.weeklyActivityCount(extras.weeklyActivityEntries, weekKey)
    }
    val weeklyClaimed = extras.weeklyClaimedKey == weekKey

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().testTag("streak_weekly_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🔥", fontSize = 20.sp)
                    Text(
                        text = if (streak > 0) "Seria jote: $streak ditë radhazi!" else "Fillo serinë tënde sot!",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "${weekDays.count { it.isCompleted }}/7 ditë",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDays.forEach { day ->
                    val bg = when {
                        day.isCompleted -> MaterialTheme.colorScheme.tertiary
                        day.isToday -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val txtColor = when {
                        day.isCompleted -> Color.White
                        day.isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = if (day.isToday && !day.isCompleted) {
                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            } else null,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (day.isCompleted) "✓" else day.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = txtColor
                                )
                            }
                        }
                        Text(
                            text = day.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = weeklySpec.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (weeklyClaimed) "✅ +${weeklySpec.rewardStars} ⭐" else "${weeklyDone.coerceAtMost(weeklySpec.targetCount)}/${weeklySpec.targetCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (weeklyClaimed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = weeklySpec.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { (weeklyDone.toFloat() / weeklySpec.targetCount).coerceIn(0f, 1f) },
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                    if (weeklyDone >= weeklySpec.targetCount && !weeklyClaimed) {
                        Button(
                            onClick = onClaimWeekly,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("claim_weekly_challenge_btn")
                        ) {
                            Text("🏆 Merr Çmimin Javor (+${weeklySpec.rewardStars} ⭐)", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakePracticeShortcutCard(
    mistakeCount: Int,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("home_mistake_shortcut")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🔄", fontSize = 26.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ke $mistakeCount pyetje për përsëritje",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "Zgjidhi saktë dhe fito +3 ⭐ për secilën!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = "Ushtro →",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun SmartResumeCard(
    subject: Subject,
    lesson: Lesson,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = subject.bgLight),
        border = BorderStroke(1.5.dp, subject.color.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_smart_resume_card")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(subject.emoji, fontSize = 24.sp)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⚡ Vazhdo aty ku e le • ${subject.emri}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = subject.color
                )
                Text(
                    text = lesson.titulli,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Vazhdo mësimin",
                tint = subject.color
            )
        }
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
                            text = "Zgjidh një lëndë ose hap misionin e ditës!",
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
    toolEmojis: List<String>,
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = subject.bgLight,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = subject.emoji, fontSize = 22.sp)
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

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Image(
                    painter = painterResource(id = subjectArtworkRes(subject.id)),
                    contentDescription = subject.emri,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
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
                    text = if (toolEmojis.isNotEmpty()) {
                        "$total mësime • ${toolEmojis.joinToString(" ")}"
                    } else {
                        "$total mësime"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    "gjuhe_shqipe", "histori", "qytetari" -> R.drawable.img_albania_heritage
    else -> R.drawable.img_creative_world
}
