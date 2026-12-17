package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.SoundManager
import com.example.data.CurriculumRepository
import com.example.data.Lesson
import com.example.data.MascotShopCatalog
import com.example.data.StickerCatalog
import com.example.data.StudentExtrasState
import com.example.data.Subject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class StudentLevelInfo(
    val level: Int,
    val title: String,
    val emoji: String,
    val currentThreshold: Int,
    val nextThreshold: Int,
    val progress: Float
)

fun computeStudentLevel(totalStars: Int): StudentLevelInfo {
    val tiers = listOf(
        Triple(1, "Fillestar Kureshtar", "🐣" to 0),
        Triple(2, "Kërkues i Zgjuar", "🦊" to 25),
        Triple(3, "Eksplorues i Dijeve", "🧭" to 65),
        Triple(4, "Yll i Klasës së 4-t", "🌟" to 120),
        Triple(5, "Mjeshtër i Kuizeve", "🚀" to 200),
        Triple(6, "Kampion i Madh", "👑" to 320),
        Triple(7, "Gjeni i Shkollës", "🔮" to 480),
        Triple(8, "Udhëtar i Galaktikës", "🌌" to 680),
        Triple(9, "Legjendë e Dijes", "🏆" to 950),
        Triple(10, "Mjeshtër Suprem", "👑" to 1300)
    )
    var currentIdx = 0
    for (i in tiers.indices) {
        if (totalStars >= tiers[i].third.second) currentIdx = i
    }
    val current = tiers[currentIdx]
    val next = tiers.getOrNull(currentIdx + 1)
    val start = current.third.second
    val end = next?.third?.second ?: (start + 300)
    val progress = if (next == null) {
        ((totalStars - start).toFloat() / 300f).coerceIn(0f, 1f)
    } else {
        ((totalStars - start).toFloat() / (end - start).coerceAtLeast(1)).coerceIn(0f, 1f)
    }
    return StudentLevelInfo(
        level = current.first,
        title = current.second,
        emoji = current.third.first,
        currentThreshold = start,
        nextThreshold = end,
        progress = progress
    )
}

@Composable
fun Modifier.bouncyPress(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "bouncy_press"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private val mascotTips = listOf(
    "Prek maskotën sa herë të duash një fakt zbavitës ose këshillë!",
    "Çdo pyetje e saktë në kuiz të jep +5 yje ⭐ — e me 4+ të sakta merr bonus!",
    "Provo 'Kartat e Kujtesës' dhe 'Lidh Çiftet' brenda çdo mësimi!",
    "Me butonin e zërit 🔊 mund t'i dëgjosh mësimet duke u lexuar me zë!",
    "Rrotullo Rrotën e Aventurës për të zbuluar një mësim surprizë!"
)

@Composable
fun MascotAndLevelCard(
    studentName: String,
    avatarEmoji: String,
    totalStars: Int,
    extras: StudentExtrasState = StudentExtrasState(),
    onOpenAdventureWheel: () -> Unit,
    onOpenPetGarden: () -> Unit = {},
    onOpenStickerShop: () -> Unit = {},
    onMascotTap: () -> Unit
) {
    val levelInfo = remember(totalStars) { computeStudentLevel(totalStars) }
    var tipIdx by remember { mutableIntStateOf(0) }
    val equippedHat = MascotShopCatalog.findById(extras.equippedHatId)
    val equippedGlasses = MascotShopCatalog.findById(extras.equippedGlassesId)
    val equippedCompanion = MascotShopCatalog.findById(extras.equippedCompanionId)
    val equippedBg = MascotShopCatalog.findById(extras.equippedBackgroundId)
    val favoriteSticker = StickerCatalog.findById(extras.favoriteStickerId)

    val infiniteTransition = rememberInfiniteTransition(label = "mascot_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_y"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (equippedBg != null) Color(equippedBg.bgHexStart) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReactiveMascotAvatar(
                    avatarEmoji = avatarEmoji,
                    equippedHat = equippedHat,
                    equippedGlasses = equippedGlasses,
                    size = 60.dp,
                    onTap = {
                        tipIdx = (tipIdx + 1) % mascotTips.size
                        onMascotTap()
                    },
                    modifier = Modifier.testTag("mascot_cheer_button")
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${levelInfo.emoji} Niveli ${levelInfo.level}: ${levelInfo.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (favoriteSticker != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFFEF3C7),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable(onClick = onOpenStickerShop)
                                        .testTag("mascot_card_sticker_chip")
                                ) {
                                    Text(
                                        text = "${favoriteSticker.emoji} ${extras.ownedStickerIds.size}/24",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFDCFCE7),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenPetGarden)
                                    .testTag("mascot_card_pet_chip")
                            ) {
                                Text(
                                    text = "${equippedCompanion?.emoji ?: "🦊"} ${extras.petName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { levelInfo.progress },
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.secondaryContainer,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = if (levelInfo.level >= 6) {
                            "Urime $studentName! Ke arritur nivelin më të lartë! 👑"
                        } else {
                            "Edhe ${(levelInfo.nextThreshold - totalStars).coerceAtLeast(0)} ⭐ deri në nivelin ${levelInfo.level + 1}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        tipIdx = (tipIdx + 1) % mascotTips.size
                        onMascotTap()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = mascotTips[tipIdx],
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = onOpenAdventureWheel,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("adventure_wheel_open_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Casino,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🎡 Rrota e Aventurës • Mësim Surprizë!",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AdventureWheelDialog(
    completedLessonIds: Set<String>,
    soundManager: SoundManager,
    onDismiss: () -> Unit,
    onPlayLesson: (subjectId: String, lessonId: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var picked by remember {
        val allPairs = CurriculumRepository.subjects.flatMap { s -> s.allLessons.map { l -> s to l } }
        val preferred = allPairs.filter { it.second.id !in completedLessonIds }.ifEmpty { allPairs }
        mutableStateOf(preferred.firstOrNull())
    }

    fun spinWheel() {
        if (isSpinning) return
        val allPairs = CurriculumRepository.subjects.flatMap { s -> s.allLessons.map { l -> s to l } }
        val pool = allPairs.filter { it.second.id !in completedLessonIds }.ifEmpty { allPairs }
        if (pool.isEmpty()) return

        isSpinning = true
        soundManager.playTap()
        scope.launch {
            val tickerJob = launch {
                repeat(7) { idx ->
                    delay((70 + idx * 25).toLong())
                    soundManager.playWheelTick()
                }
            }
            val targetRot = rotation.value + 720f + (120..320).random().toFloat()
            rotation.animateTo(
                targetValue = targetRot,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
            tickerJob.cancel()
            picked = pool.random()
            soundManager.playVictoryFanfare(highScore = true)
            isSpinning = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rrota e Aventurës",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Mbyll")
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = picked?.first?.bgLight ?: MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(4.dp, picked?.first?.color ?: MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer { rotationZ = rotation.value }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isSpinning) "🎡" else (picked?.first?.emoji ?: "✨"),
                            fontSize = 48.sp
                        )
                    }
                }

                val currentPick = picked
                if (currentPick != null && !isSpinning) {
                    val (subj, lesson) = currentPick
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = subj.emri,
                            style = MaterialTheme.typography.labelLarge,
                            color = subj.color
                        )
                        Text(
                            text = lesson.titulli,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lesson.kapitulli,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "Po zgjedhim një aventurë të re...",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedButton(
                    onClick = { spinWheel() },
                    enabled = !isSpinning,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("spin_wheel_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Casino, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rrotullo Përsëri!")
                }

                val readyPick = picked
                if (readyPick != null) {
                    Button(
                        onClick = {
                            soundManager.playTap()
                            onPlayLesson(readyPick.first.id, readyPick.second.id)
                        },
                        enabled = !isSpinning,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = readyPick.first.color),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("play_wheel_lesson_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fillo Mësimin!", color = Color.White)
                    }
                }
            }
        }
    }
}
