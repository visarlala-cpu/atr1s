package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CurriculumRepository
import com.example.data.StudentProfile

private data class CertificateAward(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentColor: Color,
    val progressDone: Int,
    val progressTarget: Int,
    val isUnlocked: Boolean
)

@Composable
fun CertificatesScreen(
    profile: StudentProfile,
    subjectsTouched: Int,
    soundManager: SoundManager,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val completedSet = remember(profile.completedLessonIds) { profile.completedLessonIds.toSet() }
    val totalCompletedLessons = completedSet.count { !CurriculumRepository.isAssessmentId(it) }

    val awards = remember(completedSet, subjectsTouched) {
        val grandDiploma = CertificateAward(
            id = "diploma_klasa4",
            title = "Diploma e Madhe e Klasës së 4-t",
            subtitle = "Për përfundimin e 15 mësimeve ose zbulimin e të 9 lëndëve",
            emoji = "🎓",
            accentColor = Color(0xFFB45309),
            progressDone = totalCompletedLessons.coerceAtMost(15),
            progressTarget = 15,
            isUnlocked = totalCompletedLessons >= 15 || subjectsTouched >= 9
        )
        val subjectAwards = CurriculumRepository.subjects.map { subj ->
            val done = subj.allLessons.count { it.id in completedSet }
            val periodTarget = subj.periudhat.firstOrNull()?.mesimet?.size?.coerceAtLeast(3) ?: 3
            CertificateAward(
                id = "cert_${subj.id}",
                title = "Certifikatë: ${subj.emri}",
                subtitle = "Përfundo të paktën $periodTarget mësime (Periudha 1) në ${subj.emri}",
                emoji = subj.emoji,
                accentColor = subj.color,
                progressDone = done.coerceAtMost(periodTarget),
                progressTarget = periodTarget,
                isUnlocked = done >= periodTarget
            )
        }
        listOf(grandDiploma) + subjectAwards
    }

    var selectedAwardId by remember {
        mutableStateOf(awards.firstOrNull { it.isUnlocked }?.id ?: awards.first().id)
    }
    val showcased = awards.firstOrNull { it.id == selectedAwardId } ?: awards.first()
    val unlockedCount = awards.count { it.isUnlocked }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("certificates_screen")
    ) {
        item {
            CertificateShowcaseCard(
                award = showcased,
                studentName = profile.studentName,
                totalStars = profile.totalStars,
                onReadAloud = {
                    soundManager.playTap()
                    val speech = if (showcased.isUnlocked) {
                        "Certifikatë Merite për ${profile.studentName}! ${showcased.title}. Urime për ${profile.totalStars} yjet e fituara!"
                    } else {
                        "${showcased.title}. Ke përfunduar ${showcased.progressDone} nga ${showcased.progressTarget} hapa për ta zhbllokuar!"
                    }
                    tts.speakOrStop(speech, tag = "cert_${showcased.id}")
                }
            )
        }

        item {
            Text(
                text = "🏅 Koleksioni i Certifikatave ($unlockedCount/${awards.size} të fituara)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(awards, key = { it.id }) { award ->
            val isSelected = award.id == showcased.id
            val progress = (award.progressDone.toFloat() / award.progressTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) award.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        soundManager.playTap()
                        selectedAwardId = award.id
                    }
                    .testTag("certificate_row_${award.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (award.isUnlocked) award.accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (award.isUnlocked) award.emoji else "🔒", fontSize = 22.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(award.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (award.isUnlocked) "✅ Certifikatë e Zhbllokuar!" else "${award.progressDone}/${award.progressTarget} mësime",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (award.isUnlocked) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            color = award.accentColor,
                            trackColor = award.accentColor.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificateShowcaseCard(
    award: CertificateAward,
    studentName: String,
    totalStars: Long,
    onReadAloud: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth().testTag("certificate_showcase")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val pad = 10.dp.toPx()
                drawRoundRect(
                    color = if (award.isUnlocked) Color(0xFFD97706) else Color(0xFF94A3B8),
                    topLeft = Offset(pad, pad),
                    size = Size(size.width - pad * 2, size.height - pad * 2),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
                val innerPad = 16.dp.toPx()
                drawRoundRect(
                    color = if (award.isUnlocked) Color(0xFFF59E0B).copy(alpha = 0.5f) else Color(0xFFCBD5E1),
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "CERTIFIKATË MERITE • KLASA 4",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF92400E)
                )
                Text(
                    text = if (award.isUnlocked) award.emoji else "🔒",
                    fontSize = 46.sp
                )
                Text(
                    text = award.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "I jepet nxënësit/es",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78350F)
                )
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = award.accentColor
                )
                Text(
                    text = if (award.isUnlocked) {
                        "Vula Zyrtare e Dijes • ⭐ $totalStars Yje"
                    } else {
                        award.subtitle
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onReadAloud,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = award.accentColor),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("Dëgjo Certifikatën", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
