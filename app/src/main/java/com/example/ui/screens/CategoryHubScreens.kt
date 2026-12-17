package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AlbaniaQuestCatalog
import com.example.data.AppToolId
import com.example.data.AppToolItem
import com.example.data.AppToolsCatalog
import com.example.data.CurriculumRepository
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.data.ToolCategory
import com.example.ui.AppScreen
import com.example.ui.components.bouncyPress

@Composable
fun ArenaHubScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onOpenScreen: (AppScreen) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val quickGames = remember { AppToolsCatalog.toolsByCategory(ToolCategory.QUICK_GAMES) }
    val subjectGames = remember { AppToolsCatalog.toolsByCategory(ToolCategory.SUBJECT_GAMES) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().testTag("arena_hub_screen")) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                HubHeroHeader(
                    emoji = "🎮",
                    title = "Arena e Lojërave",
                    subtitle = "Lojëra shpejtësie, sfida me shokë dhe kuize sipas lëndëve!",
                    bgColor = Color(0xFFE0E7FF),
                    accentColor = Color(0xFF3730A3)
                )
            }

            item {
                CategorySectionHeader(
                    title = ToolCategory.QUICK_GAMES.title,
                    emoji = ToolCategory.QUICK_GAMES.emoji
                )
            }

            item {
                ToolGrid(
                    tools = quickGames,
                    columns = columns,
                    progressBadgeFor = { tool -> toolProgressText(tool.id, profile, extras) },
                    onSelect = {
                        soundManager.playTap()
                        onOpenScreen(it.screen)
                    }
                )
            }

            item {
                CategorySectionHeader(
                    title = ToolCategory.SUBJECT_GAMES.title,
                    emoji = ToolCategory.SUBJECT_GAMES.emoji
                )
            }

            item {
                ToolGrid(
                    tools = subjectGames,
                    columns = columns,
                    progressBadgeFor = { tool -> toolProgressText(tool.id, profile, extras) },
                    onSelect = {
                        soundManager.playTap()
                        onOpenScreen(it.screen)
                    }
                )
            }
        }
    }
}

@Composable
fun ExploreHubScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onOpenScreen: (AppScreen) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val worldLabs = remember { AppToolsCatalog.toolsByCategory(ToolCategory.WORLD_LABS) }
    val creativeAi = remember { AppToolsCatalog.toolsByCategory(ToolCategory.CREATIVE_AI) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().testTag("explore_hub_screen")) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                HubHeroHeader(
                    emoji = "🔬",
                    title = "Zbulo & Krijo",
                    subtitle = "Laboratorë shkencorë, udhëtime historike dhe studio krijuese!",
                    bgColor = Color(0xFFCCFBF1),
                    accentColor = Color(0xFF0F766E)
                )
            }

            item {
                CategorySectionHeader(
                    title = ToolCategory.WORLD_LABS.title,
                    emoji = ToolCategory.WORLD_LABS.emoji
                )
            }

            item {
                ToolGrid(
                    tools = worldLabs,
                    columns = columns,
                    progressBadgeFor = { tool -> toolProgressText(tool.id, profile, extras) },
                    onSelect = {
                        soundManager.playTap()
                        onOpenScreen(it.screen)
                    }
                )
            }

            item {
                CategorySectionHeader(
                    title = ToolCategory.CREATIVE_AI.title,
                    emoji = ToolCategory.CREATIVE_AI.emoji
                )
            }

            item {
                ToolGrid(
                    tools = creativeAi,
                    columns = columns,
                    progressBadgeFor = { tool -> toolProgressText(tool.id, profile, extras) },
                    onSelect = {
                        soundManager.playTap()
                        onOpenScreen(it.screen)
                    }
                )
            }
        }
    }
}

@Composable
private fun HubHeroHeader(
    emoji: String,
    title: String,
    subtitle: String,
    bgColor: Color,
    accentColor: Color
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.size(54.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 28.sp)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
private fun CategorySectionHeader(title: String, emoji: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ToolGrid(
    tools: List<AppToolItem>,
    columns: Int,
    progressBadgeFor: (AppToolItem) -> String,
    onSelect: (AppToolItem) -> Unit
) {
    val rows = remember(tools, columns) { tools.chunked(columns) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { tool ->
                    OrganizedToolCard(
                        tool = tool,
                        statusText = progressBadgeFor(tool),
                        onClick = { onSelect(tool) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun OrganizedToolCard(
    tool: AppToolItem,
    statusText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember(tool.id) { MutableInteractionSource() }
    val accent = Color(tool.accentHex)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(tool.containerHex)),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
            .bouncyPress(interactionSource)
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .testTag("hub_tool_${tool.id.name.lowercase()}")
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
                Surface(shape = RoundedCornerShape(14.dp), color = Color.White, modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(tool.emoji, fontSize = 22.sp)
                    }
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.9f)) {
                    Text(
                        text = tool.subjectBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = statusText.ifBlank { tool.subtitle },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun toolProgressText(
    id: AppToolId,
    profile: StudentProfile,
    extras: StudentExtrasState
): String = when (id) {
    AppToolId.BLITZ -> "Rekordi: ${extras.blitzHighScore} pikë"
    AppToolId.WORD_GAME -> "Rekordi: ${extras.wordGameBestScore} pikë"
    AppToolId.FRACTION_GEO -> "Rekordi: ${extras.fractionGeoBestScore} pikë"
    AppToolId.TREASURE_ISLAND -> "${extras.solvedTreasureIslandIds.size}/4 thesare të gjetura"
    AppToolId.PLANETARIUM -> "${extras.exploredPlanetIds.size}/8 planetë të zbuluar"
    AppToolId.ECO_CITY -> "${extras.solvedEcoQuizIds.size}/4 sfida ekologjike"
    AppToolId.TIME_MACHINE -> "${extras.claimedTimeEraIds.size}/5 epoka historike"
    AppToolId.SCIENCE_LAB -> "${extras.solvedLabIds.size}/4 eksperimente"
    AppToolId.STORY_THEATER -> "${extras.storyTheaterCreations} shfaqje të krijuara"
    AppToolId.DICTATION_VOICE -> "${extras.dictationSolvedCount} ushtrime të kaluara"
    AppToolId.MATH_SHOP -> "${extras.mathShopSolvedCount} klientë të shërbyer"
    AppToolId.CODING_BLOCKS -> "${extras.clearedCodingLevels.size}/5 nivele të zgjidhura"
    AppToolId.ALBANIA_MAP -> {
        val completedCount = profile.completedLessonIds.toSet().count { !CurriculumRepository.isAssessmentId(it) }
        val unlocked = AlbaniaQuestCatalog.stops.count { completedCount >= it.requiredLessons }
        "$unlocked/10 qytete të hapura"
    }
    else -> ""
}
