package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AppThemeStyle
import com.example.data.CreationsJsonCodec
import com.example.data.CurriculumRepository
import com.example.data.MascotShopCatalog
import com.example.data.StickerCatalog
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.ui.AppScreen

@Composable
fun StudentBackpackScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    subjectsTouched: Int,
    soundManager: SoundManager,
    onSelectTheme: (AppThemeStyle) -> Unit = {},
    onOpenScreen: (AppScreen) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val availableStars = (profile.totalStars - extras.spentStars).coerceAtLeast(0L)
    val completedLessons = profile.completedLessonIds.toSet().count { !CurriculumRepository.isAssessmentId(it) }
    val unlockedTrophies = CurriculumRepository.trophies.count {
        it.isUnlocked(
            profile.totalStars.toInt(),
            completedLessons,
            profile.quizzesCompleted.toInt(),
            profile.gamesCompleted.toInt(),
            subjectsTouched
        )
    }
    val favSticker = StickerCatalog.findById(extras.favoriteStickerId)
    val petEmoji = MascotShopCatalog.findById(extras.equippedCompanionId)?.emoji ?: "🦊"
    val savedArtCount = CreationsJsonCodec.decodeArtworks(extras.savedArtworksJson).size
    val savedSceneCount = CreationsJsonCodec.decodeTheaterScenes(extras.savedTheaterScenesJson).size
    val totalCreations = savedArtCount + savedSceneCount
    val activeTheme = AppThemeStyle.fromId(extras.appThemeId)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("student_backpack_screen")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.size(56.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(favSticker?.emoji ?: "🎒", fontSize = 30.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Çanta e ${profile.studentName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = "⭐ $availableStars yje të lira • 📚 $completedLessons mësime • 🏆 $unlockedTrophies/${CurriculumRepository.trophies.size} medalje",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "🛍️ Koleksionet & Shokët e Tu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackpackQuickTile(
                        emoji = "🎟️",
                        title = "Albumi i Stikerave",
                        stat = "${extras.ownedStickerIds.size}/${StickerCatalog.stickers.size} stikerë",
                        bg = Color(0xFFFEF3C7),
                        accent = Color(0xFFB45309),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.StickerShop)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_stickers")
                    )
                    BackpackQuickTile(
                        emoji = "🏆",
                        title = "Medaljet e Mia",
                        stat = "$unlockedTrophies/${CurriculumRepository.trophies.size} të fituara",
                        bg = Color(0xFFEDE9FE),
                        accent = Color(0xFF5B21B6),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.Trophies)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_trophies")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackpackQuickTile(
                        emoji = petEmoji,
                        title = "Kopshti: ${extras.petName}",
                        stat = "Lumturia ${extras.petHappiness}%",
                        bg = Color(0xFFFFEDD5),
                        accent = Color(0xFFC2410C),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.PetGarden)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_pet")
                    )
                    BackpackQuickTile(
                        emoji = "🛍️",
                        title = "Dyqani i Maskotës",
                        stat = "${extras.unlockedItemIds.size} artikuj",
                        bg = Color(0xFFD1FAE5),
                        accent = Color(0xFF047857),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.MascotShop)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_mascot_shop")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BackpackQuickTile(
                        emoji = "🔄",
                        title = "Përsërit Gabimet",
                        stat = if (extras.mistakeQuestionKeys.isEmpty()) {
                            "Asnjë gabim!"
                        } else {
                            "${extras.mistakeQuestionKeys.size} pyetje (+3 ⭐)"
                        },
                        bg = Color(0xFFFFE4E6),
                        accent = Color(0xFFBE123C),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.MistakeReview)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_mistakes")
                    )
                    BackpackQuickTile(
                        emoji = "🖼️",
                        title = "Galeria e Krijimeve",
                        stat = "$totalCreations të ruajtura",
                        bg = Color(0xFFE0F2FE),
                        accent = Color(0xFF0369A1),
                        onClick = {
                            soundManager.playTap()
                            onOpenScreen(AppScreen.CreationGallery)
                        },
                        modifier = Modifier.weight(1f).testTag("backpack_gallery")
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🎨 Tema e Aplikacionit & Dark Mode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeStyle.entries.forEach { style ->
                            val selected = style == activeTheme
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = if (selected) {
                                    BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        soundManager.playTap()
                                        onSelectTheme(style)
                                    }
                                    .testTag("backpack_theme_${style.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(style.emoji, fontSize = 16.sp)
                                    Text(
                                        text = style.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "🌟 Portofoli i Krijimeve & Zbulimeve",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        item {
            val portfolioItems = listOf(
                PortfolioRowData("🎓", "Certifikatat Zyrtare", "Shiko diplomat sipas lëndëve", AppScreen.Certificates),
                PortfolioRowData("👨‍👩‍👧", "Këndi i Prindit", "Raporti i progresit & objektivi ditor (${extras.dailyLessonGoal}/ditë)", AppScreen.ParentDashboard),
                PortfolioRowData("🎭", "Teatri i Përrallave", "${extras.storyTheaterCreations} skena të krijuara", AppScreen.StoryTheater),
                PortfolioRowData("🌿", "Qyteti Ekologjik", "${extras.ecoCityPlacements.size}/6 parcela të ndërtuara", AppScreen.EcoCity),
                PortfolioRowData("🌌", "Planetariumi", "${extras.exploredPlanetIds.size}/8 planetë të zbuluar", AppScreen.Planetarium),
                PortfolioRowData("⏳", "Makina e Kohës", "${extras.claimedTimeEraIds.size}/5 vula historike", AppScreen.TimeMachine),
                PortfolioRowData("🧭", "Ishulli i Thesarit", "${extras.solvedTreasureIslandIds.size}/4 thesare të gjetura", AppScreen.TreasureIsland),
                PortfolioRowData("🎨", "Studio e Vizatimit", "Pikturo dhe ngjyros kryevepra", AppScreen.ArtDrawing)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                portfolioItems.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                soundManager.playTap()
                                onOpenScreen(item.screen)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(item.emoji, fontSize = 21.sp)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Hap →", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

private data class PortfolioRowData(
    val emoji: String,
    val title: String,
    val detail: String,
    val screen: AppScreen
)

@Composable
private fun BackpackQuickTile(
    emoji: String,
    title: String,
    stat: String,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(emoji, fontSize = 26.sp)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
            Text(stat, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = accent)
        }
    }
}
