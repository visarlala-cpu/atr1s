package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.StreakAndWeeklyHelper
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.data.Subject

private data class ParentGateChallenge(val prompt: String, val answer: Int)

private val parentChallenges = listOf(
    ParentGateChallenge("7 × 8 = ?", 56),
    ParentGateChallenge("9 × 6 = ?", 54),
    ParentGateChallenge("8 × 9 = ?", 72),
    ParentGateChallenge("12 × 4 = ?", 48)
)

@Composable
fun ParentDashboardScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onSetDailyGoal: (Int) -> Unit,
    onToggleAutoRead: () -> Unit,
    onOpenCertificates: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var unlocked by remember { mutableStateOf(false) }
    val challenge = remember { parentChallenges.random() }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    if (!unlocked) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("parent_gate_screen"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("👨‍👩‍👧", fontSize = 44.sp)
                    Text(
                        text = "Këndi i Prindit",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Për t'u siguruar që jeni prindër, zgjidhni veprimin:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = challenge.prompt,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 4) {
                                pinInput = it.filter { ch -> ch.isDigit() }
                                pinError = false
                            }
                        },
                        singleLine = true,
                        isError = pinError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Përgjigjja") },
                        modifier = Modifier.fillMaxWidth().testTag("parent_gate_input")
                    )
                    if (pinError) {
                        Text(
                            text = "Përgjigje e pasaktë. Provo përsëri.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                            if (pinInput.toIntOrNull() == challenge.answer) {
                                soundManager.playCorrect(1)
                                unlocked = true
                            } else {
                                soundManager.playWrong()
                                pinError = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("parent_gate_unlock_btn")
                    ) {
                        Text("Hyr në Raport", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val completedSet = remember(profile.completedLessonIds) { profile.completedLessonIds.toSet() }
    val totalLessons = CurriculumRepository.totalLessonCount
    val completedLessons = completedSet.count { !CurriculumRepository.isAssessmentId(it) }
    val streak = remember(extras.activeStudyDates) {
        StreakAndWeeklyHelper.currentStreakCount(extras.activeStudyDates)
    }

    val mistakesBySubject = remember(extras.mistakeQuestionKeys) {
        val map = mutableMapOf<String, Int>()
        extras.mistakeQuestionKeys.forEach { key ->
            val parts = key.split(":")
            if (parts.size == 3) {
                val subjId = when (parts[0]) {
                    "quiz" -> CurriculumRepository.findLesson(parts[1])?.first?.id
                    "assess" -> CurriculumRepository.findAssessment(parts[1])?.first?.id
                    else -> null
                }
                if (subjId != null) {
                    map[subjId] = (map[subjId] ?: 0) + 1
                }
            }
        }
        map
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_dashboard_screen")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📊 Raporti i Përparimit — ${profile.studentName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ParentStatChip("⭐ ${profile.totalStars}", "Yje Gjithsej", Modifier.weight(1f))
                        ParentStatChip("📚 $completedLessons/$totalLessons", "Mësime", Modifier.weight(1f))
                        ParentStatChip("🔥 $streak ditë", "Seria", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ParentStatChip("📝 ${profile.quizzesCompleted}", "Kuize", Modifier.weight(1f))
                        ParentStatChip("🎮 ${profile.gamesCompleted}", "Lojëra", Modifier.weight(1f))
                        ParentStatChip("🔄 ${extras.mistakeQuestionKeys.size}", "Gabime", Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily Goal + Settings
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🎯 Objektivi Ditor i Mësimit",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Sa mësime ose kuize synohet të kryejë fëmija çdo ditë?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3, 5).forEach { goal ->
                            FilterChip(
                                selected = extras.dailyLessonGoal == goal,
                                onClick = {
                                    soundManager.playTap()
                                    onSetDailyGoal(goal)
                                },
                                label = { Text("$goal / ditë") },
                                modifier = Modifier.weight(1f).testTag("parent_goal_$goal")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🔊 Lexim automatik i pyetjeve", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Ndihmon fëmijët të lexojnë pyetjet më lehtë", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = extras.autoReadQuestions,
                            onCheckedChange = { onToggleAutoRead() },
                            modifier = Modifier.testTag("parent_autoread_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            soundManager.playTap()
                            onOpenCertificates()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("🏅 Shiko Certifikatat e Nxënësit", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "📚 Analiza sipas 9 Lëndëve",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(CurriculumRepository.subjects, key = { it.id }) { subject ->
            val done = subject.allLessons.count { it.id in completedSet }
            val total = subject.totalLessons.coerceAtLeast(1)
            val mistakes = mistakesBySubject[subject.id] ?: 0
            SubjectReportRow(subject = subject, done = done, total = total, mistakes = mistakes)
        }
    }
}

@Composable
private fun ParentStatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SubjectReportRow(
    subject: Subject,
    done: Int,
    total: Int,
    mistakes: Int
) {
    val ratio = (done.toFloat() / total).coerceIn(0f, 1f)
    val badgeText = when {
        mistakes >= 3 -> "🔄 Për Përsëritje ($mistakes)"
        done >= 3 || ratio >= 0.5f -> "🌟 Shkëlqen"
        done > 0 -> "📈 Në Rritje"
        else -> "⏳ Pa filluar"
    }
    val badgeBg = when {
        mistakes >= 3 -> MaterialTheme.colorScheme.errorContainer
        done >= 3 || ratio >= 0.5f -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subject.color.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(subject.emoji, fontSize = 20.sp)
                    Text(subject.emri, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Surface(shape = CircleShape, color = badgeBg) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { ratio },
                color = subject.color,
                trackColor = subject.color.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
            )
            Text(
                text = "$done nga $total mësime të përfunduara" + if (mistakes > 0) " • $mistakes pyetje të gabuara në pritje" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
