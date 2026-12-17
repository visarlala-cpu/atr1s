package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.audio.rememberTextToSpeechHelper
import com.example.data.SavedActor
import com.example.data.SavedTheaterScene
import com.example.data.StickerCatalog
import com.example.data.StoryTheaterCatalog
import com.example.data.StudentExtrasState
import com.example.data.TheaterBackdrop
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class StageActor(
    val instanceId: Int,
    val name: String,
    val emoji: String,
    var xNorm: Float,
    var yNorm: Float,
    var line: String
)

@Composable
fun StoryTheaterScreen(
    extras: StudentExtrasState,
    soundManager: SoundManager,
    initialScene: SavedTheaterScene? = null,
    onSaveScene: (SavedTheaterScene) -> Unit = {},
    onPlayCreatedStory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tts = rememberTextToSpeechHelper()
    val initialBackdropIdx = remember(initialScene?.id) {
        val idx = StoryTheaterCatalog.backdrops.indexOfFirst { it.id == initialScene?.backdropId }
        if (idx >= 0) idx else 0
    }
    var backdropIdx by rememberSaveable(initialScene?.id) { mutableIntStateOf(initialBackdropIdx) }
    val backdrop = StoryTheaterCatalog.backdrops[backdropIdx.coerceIn(0, StoryTheaterCatalog.backdrops.lastIndex)]

    var nextActorId by remember(initialScene?.id) {
        mutableIntStateOf((initialScene?.actors?.size ?: 2) + 1)
    }
    val stageActors = remember(initialScene?.id) {
        mutableStateListOf<StageActor>().apply {
            if (initialScene != null && initialScene.actors.isNotEmpty()) {
                initialScene.actors.forEachIndexed { i, act ->
                    add(StageActor(i + 1, act.name, act.emoji, act.xNorm, act.yNorm, act.line))
                }
            } else {
                add(StageActor(1, "Kalorësi", "🛡️", 0.25f, 0.62f, "Mirë se vini në kalanë tonë të bukur!"))
                add(StageActor(2, "Dhelpra", "🦊", 0.72f, 0.64f, "Kam një enigmë matematikore për ty!"))
            }
        }
    }
    var selectedActorId by remember(initialScene?.id) { mutableIntStateOf(1) }
    var isPlayingScene by remember { mutableStateOf(false) }
    var spotlightIdx by remember { mutableIntStateOf(-1) }
    var rewardedThisSession by remember { mutableStateOf(false) }
    val sceneId = remember(initialScene?.id) {
        initialScene?.id ?: "scene_${System.currentTimeMillis()}"
    }

    val selectedActor = stageActors.firstOrNull { it.instanceId == selectedActorId }

    fun buildCurrentSavedScene(): SavedTheaterScene = SavedTheaterScene(
        id = sceneId,
        backdropId = backdrop.id,
        title = "${backdrop.emoji} ${backdrop.title}",
        actors = stageActors.map {
            SavedActor(
                name = it.name,
                emoji = it.emoji,
                xNorm = it.xNorm,
                yNorm = it.yNorm,
                line = it.line
            )
        },
        createdAtMillis = System.currentTimeMillis()
    )

    LaunchedEffect(isPlayingScene) {
        if (isPlayingScene) {
            onSaveScene(buildCurrentSavedScene())
            if (stageActors.size >= 2 && !rewardedThisSession) {
                rewardedThisSession = true
                onPlayCreatedStory()
            }
            for (i in stageActors.indices) {
                spotlightIdx = i
                val actor = stageActors[i]
                selectedActorId = actor.instanceId
                tts.speakOrStop(actor.line, tag = "theater_${actor.instanceId}")
                delay(2800L)
                if (!isPlayingScene) break
            }
            spotlightIdx = -1
            isPlayingScene = false
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("story_theater_screen")
    ) {
        item {
            TheaterStageCard(
                backdrop = backdrop,
                actors = stageActors,
                selectedActorId = selectedActorId,
                spotlightActorId = stageActors.getOrNull(spotlightIdx)?.instanceId,
                onSelectActor = { id ->
                    soundManager.playTap()
                    selectedActorId = id
                },
                onDragActor = { id, dxNorm, dyNorm ->
                    val idx = stageActors.indexOfFirst { it.instanceId == id }
                    if (idx >= 0) {
                        val cur = stageActors[idx]
                        stageActors[idx] = cur.copy(
                            xNorm = (cur.xNorm + dxNorm).coerceIn(0.10f, 0.90f),
                            yNorm = (cur.yNorm + dyNorm).coerceIn(0.24f, 0.84f)
                        )
                    }
                }
            )
        }

        // Play & Save Scene CTAs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        soundManager.playTap()
                        if (isPlayingScene) {
                            isPlayingScene = false
                            spotlightIdx = -1
                            tts.stop()
                        } else if (stageActors.isNotEmpty()) {
                            isPlayingScene = true
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlayingScene) Color(0xFFDC2626) else Color(0xFF7C3AED)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("theater_play_btn")
                ) {
                    Icon(
                        imageVector = if (isPlayingScene) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isPlayingScene) "Ndalo" else "🎬 Luaj (+5 ⭐)",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        soundManager.playCelebration()
                        onSaveScene(buildCurrentSavedScene())
                    },
                    enabled = stageActors.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("theater_save_btn")
                ) {
                    Text("💾 Ruaj", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Stage Backdrops
        item {
            Text("🎭 Sfondi i Skenës:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StoryTheaterCatalog.backdrops.forEachIndexed { idx, bg ->
                    val selected = idx == backdropIdx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) Color(bg.accentHex) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, Color(bg.accentHex).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                soundManager.playTap()
                                backdropIdx = idx
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(bg.emoji, fontSize = 18.sp)
                            Text(
                                text = bg.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }

        // Cast Actors + Owned Stickers
        item {
            Text("🧸 Shto Personazh ose Stiker në Skenë (maks 5):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StoryTheaterCatalog.actors.forEach { tmpl ->
                    OutlinedButton(
                        onClick = {
                            if (stageActors.size < 5) {
                                soundManager.playStarPop()
                                val id = nextActorId++
                                stageActors.add(
                                    StageActor(id, tmpl.name, tmpl.emoji, 0.5f, 0.58f, tmpl.defaultLine)
                                )
                                selectedActorId = id
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("${tmpl.emoji} ${tmpl.name}")
                    }
                }
                extras.ownedStickerIds.mapNotNull { StickerCatalog.findById(it) }.forEach { sticker ->
                    OutlinedButton(
                        onClick = {
                            if (stageActors.size < 5) {
                                soundManager.playStarPop()
                                val id = nextActorId++
                                stageActors.add(
                                    StageActor(id, sticker.title, sticker.emoji, 0.45f, 0.52f, "Unë jam ${sticker.title}!")
                                )
                                selectedActorId = id
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("${sticker.emoji} ${sticker.title}")
                    }
                }
            }
        }

        // Dialogue Editor for Selected Actor
        if (selectedActor != null) {
            item {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💬 Fjalët e ${selectedActor.emoji} ${selectedActor.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (stageActors.size > 1) {
                                IconButton(onClick = {
                                    soundManager.playTap()
                                    stageActors.removeAll { it.instanceId == selectedActor.instanceId }
                                    selectedActorId = stageActors.firstOrNull()?.instanceId ?: -1
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Hiq personazhin", tint = Color(0xFFDC2626))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = selectedActor.line,
                            onValueChange = { newText ->
                                val idx = stageActors.indexOfFirst { it.instanceId == selectedActor.instanceId }
                                if (idx >= 0) {
                                    stageActors[idx] = stageActors[idx].copy(line = newText.take(90))
                                }
                            },
                            singleLine = true,
                            label = { Text("Shkruaj dialogun...") },
                            modifier = Modifier.fillMaxWidth().testTag("theater_dialogue_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StoryTheaterCatalog.quickLines.forEach { qLine ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            soundManager.playTap()
                                            val idx = stageActors.indexOfFirst { it.instanceId == selectedActor.instanceId }
                                            if (idx >= 0) {
                                                stageActors[idx] = stageActors[idx].copy(line = qLine)
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(qLine, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TheaterStageCard(
    backdrop: TheaterBackdrop,
    actors: List<StageActor>,
    selectedActorId: Int,
    spotlightActorId: Int?,
    onSelectActor: (Int) -> Unit,
    onDragActor: (Int, Float, Float) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "stage_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "stage_phase"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(3.dp, Color(0xFFB91C1C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(backdrop.skyTopHex), Color(backdrop.skyBottomHex))
                    )
                )

                when (backdrop.id) {
                    "space" -> {
                        repeat(24) { i ->
                            val sx = ((i * 53 + 17) % 100) / 100f * size.width
                            val sy = ((i * 37 + 11) % 70) / 100f * size.height
                            drawCircle(Color.White.copy(alpha = 0.5f + animPhase * 0.5f), 2.5f, Offset(sx, sy))
                        }
                    }
                    "castle" -> {
                        val hill = Path().apply {
                            moveTo(0f, size.height * 0.72f)
                            lineTo(size.width * 0.35f, size.height * 0.52f)
                            lineTo(size.width * 0.72f, size.height * 0.68f)
                            lineTo(size.width, size.height * 0.50f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(hill, Color(0xFF86EFAC))
                    }
                    "ocean" -> {
                        drawCircle(Color(0xFFFDE047), 24.dp.toPx(), Offset(size.width * 0.8f, size.height * 0.22f))
                    }
                    else -> {
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.45f), 32.dp.toPx(), Offset(size.width * 0.2f + animPhase * 20f, size.height * 0.22f))
                    }
                }

                // Stage ground
                drawRect(
                    color = Color(backdrop.groundHex),
                    topLeft = Offset(0f, size.height * 0.68f),
                    size = Size(size.width, size.height * 0.32f)
                )

                // Red Theater Curtains left & right
                drawRect(Color(0xFF991B1B), Offset.Zero, Size(18.dp.toPx(), size.height))
                drawRect(Color(0xFF991B1B), Offset(size.width - 18.dp.toPx(), 0f), Size(18.dp.toPx(), size.height))
                drawRect(Color(0xFFB91C1C), Offset.Zero, Size(size.width, 16.dp.toPx()))
            }

            // Draggable Actors & Speech Bubbles
            actors.forEach { actor ->
                val isSelected = actor.instanceId == selectedActorId
                val isSpeaking = actor.instanceId == spotlightActorId
                val px = (actor.xNorm * widthPx).roundToInt()
                val py = (actor.yNorm * heightPx).roundToInt()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(px - 70, py - 88) }
                        .widthIn(max = 150.dp)
                        .pointerInput(actor.instanceId, widthPx, heightPx) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onSelectActor(actor.instanceId)
                                onDragActor(
                                    actor.instanceId,
                                    dragAmount.x / widthPx.coerceAtLeast(1f),
                                    dragAmount.y / heightPx.coerceAtLeast(1f)
                                )
                            }
                        }
                        .clickable { onSelectActor(actor.instanceId) }
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSpeaking) Color(0xFFFEF08A) else Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(
                            if (isSpeaking || isSelected) 2.dp else 1.dp,
                            if (isSpeaking) Color(0xFFD97706) else if (isSelected) Color(0xFF7C3AED) else Color(0xFFCBD5E1)
                        )
                    ) {
                        Text(
                            text = actor.line,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Transparent,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(actor.emoji, fontSize = if (isSpeaking) 38.sp else 32.sp)
                        }
                    }
                }
            }
        }
    }
}
