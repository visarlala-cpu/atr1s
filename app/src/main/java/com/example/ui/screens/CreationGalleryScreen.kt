package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.CreationsJsonCodec
import com.example.data.SavedArtwork
import com.example.data.SavedTheaterScene
import com.example.data.StoryTheaterCatalog
import com.example.data.StudentExtrasState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreationGalleryScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onDeleteArtwork: (String) -> Unit,
    onDeleteTheaterScene: (String) -> Unit,
    onOpenArtStudio: () -> Unit,
    onOpenStoryTheater: (SavedTheaterScene?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val artworks = remember(extras.savedArtworksJson) {
        CreationsJsonCodec.decodeArtworks(extras.savedArtworksJson)
    }
    val scenes = remember(extras.savedTheaterScenesJson) {
        CreationsJsonCodec.decodeTheaterScenes(extras.savedTheaterScenesJson)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var playingSceneId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(playingSceneId) {
        val activeId = playingSceneId ?: return@LaunchedEffect
        val scene = scenes.firstOrNull { it.id == activeId }
        if (scene == null) {
            playingSceneId = null
            return@LaunchedEffect
        }
        for (actor in scene.actors) {
            if (playingSceneId != activeId) break
            tts.speak("${actor.name} thotë: ${actor.line}", tag = "gallery_${activeId}_${actor.name}")
            delay(2800L)
        }
        if (playingSceneId == activeId) playingSceneId = null
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("creation_gallery_screen")
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = {
                        soundManager.playTap()
                        selectedTab = 0
                    },
                    label = { Text("🎨 Pikturat (${artworks.size})") },
                    modifier = Modifier.weight(1f).testTag("gallery_tab_art")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = {
                        soundManager.playTap()
                        selectedTab = 1
                    },
                    label = { Text("🎭 Përrallat (${scenes.size})") },
                    modifier = Modifier.weight(1f).testTag("gallery_tab_theater")
                )
            }
        }

        if (selectedTab == 0) {
            if (artworks.isEmpty()) {
                item {
                    GalleryEmptyCard(
                        emoji = "🎨",
                        title = "Galeria e Pikturave është bosh",
                        subtitle = "Shko te Studio e Vizatimit, ngjyros një figurë ose pikturo lirshëm dhe kliko Ruaj!",
                        buttonLabel = "Hap Studion e Vizatimit",
                        onClick = {
                            soundManager.playTap()
                            onOpenArtStudio()
                        }
                    )
                }
            } else {
                items(artworks, key = { it.id }) { art ->
                    SavedArtworkCard(
                        artwork = art,
                        onDelete = {
                            soundManager.playTap()
                            onDeleteArtwork(art.id)
                        }
                    )
                }
            }
        } else {
            if (scenes.isEmpty()) {
                item {
                    GalleryEmptyCard(
                        emoji = "🎭",
                        title = "Nuk ke ruajtur ende skena teatri",
                        subtitle = "Krijo një përrallë me personazhe dhe dialog në Teatrin e Përrallave dhe ruaje!",
                        buttonLabel = "Hap Teatrin e Përrallave",
                        onClick = {
                            soundManager.playTap()
                            onOpenStoryTheater(null)
                        }
                    )
                }
            } else {
                items(scenes, key = { it.id }) { scene ->
                    val isPlaying = playingSceneId == scene.id
                    SavedTheaterSceneCard(
                        scene = scene,
                        isPlaying = isPlaying,
                        onTogglePlay = {
                            soundManager.playTap()
                            if (isPlaying) {
                                tts.stop()
                                playingSceneId = null
                            } else {
                                playingSceneId = scene.id
                            }
                        },
                        onEdit = {
                            tts.stop()
                            soundManager.playTap()
                            onOpenStoryTheater(scene)
                        },
                        onDelete = {
                            if (isPlaying) tts.stop()
                            soundManager.playTap()
                            onDeleteTheaterScene(scene.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedArtworkCard(
    artwork: SavedArtwork,
    onDelete: () -> Unit
) {
    val dateLabel = remember(artwork.createdAtMillis) {
        if (artwork.createdAtMillis <= 0L) "" else {
            SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(artwork.createdAtMillis))
        }
    }
    val template = remember(artwork.templateId) {
        ColoringTemplate.fromId(artwork.templateId)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(artwork.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    if (dateLabel.isNotBlank()) {
                        Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Fshi pikturën", tint = MaterialTheme.colorScheme.error)
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    artwork.strokes.forEach { st ->
                        val pts = st.points.map { Offset(it.x * size.width, it.y * size.height) }
                        val strokeWidth = (st.widthNorm * size.width).coerceAtLeast(3f)
                        drawStrokePath(pts, Color(st.colorArgb.toInt()), strokeWidth)
                    }
                    val scale = (minOf(size.width, size.height) / 480f).coerceIn(0.3f, 1.4f)
                    drawTemplateOutline(template, scaleFactor = scale)
                }
            }
        }
    }
}

@Composable
private fun SavedTheaterSceneCard(
    scene: SavedTheaterScene,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val backdrop = remember(scene.backdropId) {
        StoryTheaterCatalog.backdrops.firstOrNull { it.id == scene.backdropId }
            ?: StoryTheaterCatalog.backdrops.first()
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(backdrop.accentHex).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(scene.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = "${scene.actors.size} personazhe • ${scene.actors.joinToString(" ") { it.emoji }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Fshi skenën", tint = MaterialTheme.colorScheme.error)
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color(backdrop.skyTopHex), Color(backdrop.skyBottomHex))
                        )
                    )
                    drawRect(
                        color = Color(backdrop.groundHex),
                        topLeft = Offset(0f, size.height * 0.65f),
                        size = Size(size.width, size.height * 0.35f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    scene.actors.take(4).forEach { actor ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(actor.emoji, fontSize = 20.sp)
                                }
                            }
                            Text(
                                text = actor.line,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTogglePlay,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) Color(0xFFDC2626) else Color(backdrop.accentHex)
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPlaying) "Ndalo" else "Dëgjo", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("✏️ Hap në Teatër", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun GalleryEmptyCard(
    emoji: String,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(emoji, fontSize = 48.sp)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(buttonLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
