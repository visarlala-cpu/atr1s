package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiMediaRepository
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.AppToolsCatalog
import com.example.data.CurriculumRepository
import com.example.data.Lesson
import com.example.data.MiniGameType
import com.example.data.Subject
import com.example.ui.AppScreen
import com.example.ui.components.ChapterTestCard
import com.example.ui.components.LessonStoryPlayerDialog
import com.example.ui.components.PeriodTestCard
import com.example.ui.components.bouncyPress

@Composable
fun SubjectDetailScreen(
    subject: Subject,
    completedLessonIds: Set<String>,
    searchQuery: String,
    selectedPeriod: Int?,
    onSearchChange: (String) -> Unit,
    onPeriodSelect: (Int?) -> Unit,
    onLessonClick: (String) -> Unit,
    onAssessmentClick: (String) -> Unit,
    onOpenScreen: (AppScreen) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val q = remember(searchQuery) { searchQuery.trim().lowercase() }
    val visiblePeriods = remember(subject, selectedPeriod) {
        subject.periudhat.filter { selectedPeriod == null || it.numri == selectedPeriod }
    }

    val filteredLessons = remember(visiblePeriods, q) {
        visiblePeriods
            .flatMap { it.mesimet }
            .filter { lesson ->
                q.isEmpty() ||
                    lesson.titulli.lowercase().contains(q) ||
                    lesson.kapitulli.lowercase().contains(q)
            }
    }

    val hasAnyMatchingAssessments = remember(visiblePeriods, subject.id, q) {
        if (q.isEmpty()) {
            true
        } else {
            visiblePeriods.any { period ->
                val periodTest = CurriculumRepository.getPeriodAssessment(subject.id, period.numri)
                val periodMatch = periodTest != null && (
                    periodTest.title.lowercase().contains(q) ||
                        "test".contains(q) ||
                        "periudha ${period.numri}".contains(q)
                    )
                val chapterMatch = period.mesimet
                    .map { it.kapitulli }
                    .distinct()
                    .any { chapterTitle ->
                        val chTest = CurriculumRepository.getChapterAssessment(subject.id, period.numri, chapterTitle)
                        chTest != null && (
                            chapterTitle.lowercase().contains(q) ||
                                chTest.title.lowercase().contains(q) ||
                                "test".contains(q)
                            )
                    }
                periodMatch || chapterMatch
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header + Search + Period Filter kept outside LazyColumn so search input never loses focus!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = subject.bgLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = subject.emoji, fontSize = 24.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.emri,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = subject.pershkrimi,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155)
                        )
                    }
                    Image(
                        painter = painterResource(id = subjectArtworkRes(subject.id)),
                        contentDescription = subject.emri,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }

            val subjectTools = remember(subject.id) { AppToolsCatalog.toolsForSubject(subject.id) }
            val nextLesson = remember(subject, completedLessonIds) {
                subject.allLessons.firstOrNull { it.id !in completedLessonIds }
            }

            if (nextLesson != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = subject.color.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, subject.color.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onLessonClick(nextLesson.id) }
                        .testTag("subject_resume_lesson")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("⚡", fontSize = 18.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vazhdo aty ku e le",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subject.color
                            )
                            Text(
                                text = nextLesson.titulli,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = subject.color
                        )
                    }
                }
            }

            if (subjectTools.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjectTools.forEach { tool ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(tool.containerHex),
                            border = BorderStroke(1.dp, Color(tool.accentHex).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenScreen(tool.screen) }
                                .testTag("subject_tool_${tool.id.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(tool.emoji, fontSize = 18.sp)
                                Text(
                                    text = tool.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(tool.accentHex)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_lessons_hint)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Pastro kërkimin")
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
                    .testTag("subject_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedPeriod == null,
                    onClick = { onPeriodSelect(null) },
                    label = { Text(stringResource(R.string.all_periods)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = subject.color,
                        selectedLabelColor = Color.White
                    )
                )
                subject.periudhat.forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period.numri,
                        onClick = { onPeriodSelect(period.numri) },
                        label = { Text("Periudha ${period.numri}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = subject.color,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (filteredLessons.isEmpty() && !hasAnyMatchingAssessments) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🔍", fontSize = 36.sp)
                    Text(
                        text = "Nuk u gjet asnjë mësim për \"$searchQuery\".",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                visiblePeriods.forEach { period ->
                    val chaptersInPeriod = period.mesimet.groupBy { it.kapitulli }
                    val periodTest = CurriculumRepository.getPeriodAssessment(subject.id, period.numri)
                    val periodTestMatches = periodTest != null && (
                        q.isEmpty() ||
                            periodTest.title.lowercase().contains(q) ||
                            "periudha ${period.numri}".contains(q) ||
                            "test".contains(q)
                        )
                    val periodHasVisibleContent = periodTestMatches || chaptersInPeriod.any { (chapterTitle, lessons) ->
                        val chTest = CurriculumRepository.getChapterAssessment(subject.id, period.numri, chapterTitle)
                        val chMatches = chTest != null && (
                            chapterTitle.lowercase().contains(q) ||
                                chTest.title.lowercase().contains(q) ||
                                "test".contains(q)
                            )
                        chMatches || lessons.any {
                            q.isEmpty() || it.titulli.lowercase().contains(q) || it.kapitulli.lowercase().contains(q)
                        }
                    }

                    if (selectedPeriod == null && periodHasVisibleContent) {
                        item(key = "period_banner_${period.numri}") {
                            Surface(
                                shape = CircleShape,
                                color = subject.color.copy(alpha = 0.12f),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Text(
                                    text = period.titulli,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = subject.color,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    chaptersInPeriod.forEach { (chapterTitle, lessonsInChapter) ->
                        val matchingLessons = lessonsInChapter.filter { lesson ->
                            q.isEmpty() ||
                                lesson.titulli.lowercase().contains(q) ||
                                lesson.kapitulli.lowercase().contains(q)
                        }
                        val chapterTest = CurriculumRepository.getChapterAssessment(
                            subjectId = subject.id,
                            periodNum = period.numri,
                            chapterTitle = chapterTitle
                        )
                        val showChapterTest = chapterTest != null && (
                            q.isEmpty() ||
                                chapterTitle.lowercase().contains(q) ||
                                chapterTest.title.lowercase().contains(q) ||
                                "test".contains(q)
                            )

                        if (matchingLessons.isNotEmpty() || showChapterTest) {
                            item(key = "header_p${period.numri}_$chapterTitle") {
                                val doneInChapter = lessonsInChapter.count { it.id in completedLessonIds }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = chapterTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = subject.color,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = if (doneInChapter == lessonsInChapter.size) Color(0xFFDCFCE7) else subject.bgLight
                                    ) {
                                        Text(
                                            text = if (doneInChapter == lessonsInChapter.size) "✅ $doneInChapter/${lessonsInChapter.size}" else "$doneInChapter/${lessonsInChapter.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (doneInChapter == lessonsInChapter.size) Color(0xFF15803D) else subject.color,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            items(matchingLessons, key = { it.id }) { lesson ->
                                val isCompleted = lesson.id in completedLessonIds
                                LessonRowCard(
                                    lesson = lesson,
                                    accentColor = subject.color,
                                    isCompleted = isCompleted,
                                    onClick = { onLessonClick(lesson.id) }
                                )
                            }
                            if (showChapterTest && chapterTest != null) {
                                item(key = chapterTest.id) {
                                    ChapterTestCard(
                                        assessment = chapterTest,
                                        accentColor = subject.color,
                                        isCompleted = chapterTest.id in completedLessonIds,
                                        onClick = { onAssessmentClick(chapterTest.id) }
                                    )
                                }
                            }
                        }
                    }

                    if (periodTestMatches && periodTest != null) {
                        item(key = periodTest.id) {
                            PeriodTestCard(
                                assessment = periodTest,
                                accentColor = subject.color,
                                bgLight = subject.bgLight,
                                isCompleted = periodTest.id in completedLessonIds,
                                onClick = { onAssessmentClick(periodTest.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonRowCard(
    lesson: Lesson,
    accentColor: Color,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isCompleted) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_item_card_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer else accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Përfunduar",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = "${lesson.numriMesimit}",
                            style = MaterialTheme.typography.titleSmall,
                            color = accentColor
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.titulli,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "5 pyetje kuizi • 5 mini-lojëra",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LessonDetailScreen(
    subject: Subject,
    lesson: Lesson,
    isCompleted: Boolean,
    soundManager: SoundManager,
    aiMediaRepository: AiMediaRepository? = null,
    onBonusStarsEarned: (Long) -> Unit = {},
    onStartQuiz: () -> Unit,
    onStartMiniGame: (MiniGameType) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tts = rememberTextToSpeechHelper()
    var showStoryPlayer by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = subject.bgLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = subject.color
                        ) {
                            Text(
                                text = "Mësimi ${lesson.numriMesimit} • Periudha ${lesson.periudhaNum}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isCompleted) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "✅ Përfunduar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = lesson.titulli,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = lesson.kapitulli,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF334155)
                    )
                }
            }
        }

        // Përmbledhja
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📝 Përmbledhja e Mësimit",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val fullSummary = lesson.permbledhja.joinToString(". ")
                                tts.speakOrStop("${lesson.titulli}. $fullSummary")
                            },
                            modifier = Modifier.testTag("lesson_tts_button")
                        ) {
                            Icon(
                                imageVector = if (tts.isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Dëgjo përmbledhjen",
                                tint = subject.color
                            )
                        }
                    }
                    lesson.permbledhja.forEach { point ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.titleMedium,
                                color = subject.color
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Kuriozitet
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "A e dije se...?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = lesson.kuriozitet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Detyra praktike
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Detyra Praktike",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = lesson.detyra,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Mini-Video e Mësimit (AI)
        if (aiMediaRepository != null) {
            item {
                FilledTonalButton(
                    onClick = {
                        tts.stop()
                        soundManager.playTap()
                        showStoryPlayer = true
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("lesson_watch_ai_story_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🎬 Shiko Mini-Videon e Mësimit (AI + Kuiz)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Kuizi Kryesor CTA
        item {
            Button(
                onClick = onStartQuiz,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = subject.color),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("start_quiz_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🎯 Fillo Kuizin (5 Pyetje) • Fito deri +25 ⭐",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }

        // 4 Mini-Lojërat
        item {
            Text(
                text = "🎮 Mini-Lojëra Interaktive",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            val gridGames = MiniGameType.entries.take(4).chunked(2)
            val featuredGame = MiniGameType.entries.drop(4).firstOrNull()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                gridGames.forEach { rowGames ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowGames.forEach { game ->
                            val interactionSource = remember(game.id) { MutableInteractionSource() }
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .bouncyPress(interactionSource)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                    ) {
                                        tts.stop()
                                        onStartMiniGame(game)
                                    }
                                    .testTag("minigame_card_${game.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = game.emoji, fontSize = 26.sp)
                                    Text(
                                        text = game.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = game.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (featuredGame != null) {
                    val featuredInteraction = remember(featuredGame.id) { MutableInteractionSource() }
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = subject.bgLight),
                        border = BorderStroke(1.5.dp, subject.color.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyPress(featuredInteraction)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = featuredInteraction,
                                indication = null
                            ) {
                                tts.stop()
                                onStartMiniGame(featuredGame)
                            }
                            .testTag("minigame_card_${featuredGame.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = featuredGame.emoji, fontSize = 26.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${featuredGame.title} • E Re!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = featuredGame.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = subject.color
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStoryPlayer && aiMediaRepository != null) {
        LessonStoryPlayerDialog(
            subject = subject,
            lesson = lesson,
            aiMediaRepository = aiMediaRepository,
            soundManager = soundManager,
            onCheckpointStarBonus = { bonus -> onBonusStarsEarned(bonus) },
            onDismiss = { showStoryPlayer = false }
        )
    }
}
