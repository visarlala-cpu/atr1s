package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.MascotShopCatalog
import com.example.data.MascotShopItem
import com.example.data.PetCareAction
import com.example.data.ShopCategory
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PetStageInfo(
    val stageTitle: String,
    val stageEmoji: String,
    val nextXpTarget: Int
)

private fun computePetStage(combinedXp: Int): PetStageInfo = when {
    combinedXp < 50 -> PetStageInfo("Këlysh Kureshtar", "🌱", 50)
    combinedXp < 140 -> PetStageInfo("Shok Eksplorues", "🌟", 140)
    combinedXp < 250 -> PetStageInfo("Gardian i Dijes", "🛡️", 250)
    else -> PetStageInfo("Kampion Legjendar", "👑", 250)
}

@Composable
fun PetGardenScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onPetAction: (PetCareAction) -> Unit,
    onRenamePet: (String) -> Unit,
    onSelectCompanion: (MascotShopItem) -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val equippedCompanion = MascotShopCatalog.findById(extras.equippedCompanionId)
    val equippedHat = MascotShopCatalog.findById(extras.equippedHatId)
    val equippedGlasses = MascotShopCatalog.findById(extras.equippedGlassesId)
    val equippedBg = MascotShopCatalog.findById(extras.equippedBackgroundId)

    val activePetEmoji = equippedCompanion?.emoji ?: "🦊"
    val activePetSpecies = equippedCompanion?.title ?: "Dhelpra Kureshtare"
    val combinedXp = profile.totalStars.toInt() + extras.petCareXp
    val stageInfo = remember(combinedXp) { computePetStage(combinedXp) }

    var showRenameDialog by remember { mutableStateOf(false) }
    var reactionEmoji by remember { mutableStateOf<String?>(null) }
    var reactionCounter by remember { mutableIntStateOf(0) }
    val hopAnim = remember { Animatable(0f) }

    LaunchedEffect(reactionCounter) {
        if (reactionCounter > 0) {
            delay(1100L)
            reactionEmoji = null
        }
    }

    fun triggerPetReaction(emoji: String) {
        reactionEmoji = emoji
        reactionCounter += 1
        scope.launch {
            hopAnim.animateTo(-22f, animationSpec = tween(140))
            hopAnim.animateTo(0f, animationSpec = spring(dampingRatio = 0.45f))
        }
    }

    val unlockedCompanions = remember(extras.unlockedItemIds) {
        MascotShopCatalog.items.filter { it.category == ShopCategory.COMPANION && it.id in extras.unlockedItemIds }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("pet_garden_screen")
    ) {
        item {
            PetGardenStageCard(
                petName = extras.petName,
                speciesTitle = activePetSpecies,
                petEmoji = activePetEmoji,
                hatEmoji = equippedHat?.emoji,
                glassesEmoji = equippedGlasses?.emoji,
                bgStart = if (equippedBg != null) Color(equippedBg.bgHexStart) else Color(0xFFBAE6FD),
                bgEnd = if (equippedBg != null) Color(equippedBg.bgHexEnd) else Color(0xFFE0F2FE),
                stageInfo = stageInfo,
                hopOffset = hopAnim.value,
                reactionEmoji = reactionEmoji,
                onTapPet = {
                    soundManager.playStarPop()
                    triggerPetReaction("💖")
                    onPetAction(PetCareAction.PET)
                },
                onEditName = {
                    soundManager.playTap()
                    showRenameDialog = true
                }
            )
        }

        item {
            PetStatsCard(
                happiness = extras.petHappiness,
                energy = extras.petEnergy,
                careXp = extras.petCareXp,
                combinedXp = combinedXp,
                stageInfo = stageInfo
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "✨ Kujdesu për ${extras.petName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Çdo 30 XP kujdes të sjellin +5 ⭐ bonus yje!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PetCareAction.entries.forEach { action ->
                            val btnColor = when (action) {
                                PetCareAction.FEED -> Color(0xFFEA580C)
                                PetCareAction.PLAY -> Color(0xFF2563EB)
                                PetCareAction.PET -> Color(0xFFDB2777)
                            }
                            Button(
                                onClick = {
                                    when (action) {
                                        PetCareAction.FEED -> soundManager.playCorrect()
                                        PetCareAction.PLAY -> soundManager.playStarPop()
                                        PetCareAction.PET -> soundManager.playStarPop()
                                    }
                                    triggerPetReaction(action.emoji)
                                    onPetAction(action)
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("pet_action_${action.name.lowercase()}")
                            ) {
                                Text(
                                    text = "${action.emoji} ${action.label}",
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🐾 Miqtë e Tu në Kopsht",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (unlockedCompanions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            unlockedCompanions.forEach { companion ->
                                FilterChip(
                                    selected = extras.equippedCompanionId == companion.id,
                                    onClick = {
                                        soundManager.playTap()
                                        onSelectCompanion(companion)
                                    },
                                    label = { Text("${companion.emoji} ${companion.title}") }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Tani po luan me Dhelprën Kureshtare 🦊. Mund të zhbllokosh Zogun, Këlyshin, Fluturën, Njëbrirëshin dhe Dragoin te Dyqani!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            soundManager.playTap()
                            onOpenShop()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pet_open_shop_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.ShoppingBag, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hap Dyqanin për Kapele & Kafshë të Reja")
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        RenamePetDialog(
            currentName = extras.petName,
            onDismiss = { showRenameDialog = false },
            onSave = { newName ->
                showRenameDialog = false
                soundManager.playCorrect()
                onRenamePet(newName)
            }
        )
    }
}

@Composable
private fun PetGardenStageCard(
    petName: String,
    speciesTitle: String,
    petEmoji: String,
    hatEmoji: String?,
    glassesEmoji: String?,
    bgStart: Color,
    bgEnd: Color,
    stageInfo: PetStageInfo,
    hopOffset: Float,
    reactionEmoji: String?,
    onTapPet: () -> Unit,
    onEditName: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "garden_scene")
    val idleBob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pet_idle"
    )
    val cloudShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cloud_shift"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(bgStart, bgEnd)))

                // Sun
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = 0.4f),
                    radius = 46f,
                    center = Offset(size.width * 0.86f, size.height * 0.20f)
                )
                drawCircle(
                    color = Color(0xFFFACC15),
                    radius = 28f,
                    center = Offset(size.width * 0.86f, size.height * 0.20f)
                )

                // Soft clouds
                val cX = size.width * 0.22f + cloudShift
                drawCircle(Color.White.copy(alpha = 0.85f), 22f, Offset(cX, size.height * 0.19f))
                drawCircle(Color.White.copy(alpha = 0.85f), 28f, Offset(cX + 22f, size.height * 0.17f))
                drawCircle(Color.White.copy(alpha = 0.85f), 20f, Offset(cX + 46f, size.height * 0.20f))

                // Rolling green hills
                val hillPath = Path().apply {
                    moveTo(0f, size.height * 0.68f)
                    quadraticTo(size.width * 0.35f, size.height * 0.56f, size.width, size.height * 0.66f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(hillPath, Color(0xFF4ADE80))
                drawRect(
                    color = Color(0xFF22C55E),
                    topLeft = Offset(0f, size.height * 0.74f),
                    size = Size(size.width, size.height * 0.26f)
                )

                // Little meadow flowers
                listOf(0.14f, 0.26f, 0.76f, 0.88f).forEachIndexed { i, xFrac ->
                    val fx = size.width * xFrac
                    val fy = size.height * (0.80f + (i % 2) * 0.06f)
                    drawLine(Color(0xFF15803D), Offset(fx, fy), Offset(fx, fy + 18f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFF472B6) else Color(0xFFFACC15),
                        radius = 7f,
                        center = Offset(fx, fy)
                    )
                }
            }

            // Header badge & rename
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.90f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = stageInfo.stageEmoji, fontSize = 16.sp)
                        Column {
                            Text(
                                text = petName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "${stageInfo.stageTitle} • $speciesTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.90f)
                ) {
                    IconButton(
                        onClick = onEditName,
                        modifier = Modifier.testTag("pet_rename_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Ndrysho emrin e shokut",
                            tint = Color(0xFF0F172A)
                        )
                    }
                }
            }

            // Interactive Pet Centerpiece
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
                    .size(120.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTapPet)
                    .testTag("pet_garden_avatar")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.graphicsLayer {
                        translationY = idleBob + hopOffset
                    }
                ) {
                    Text(text = petEmoji, fontSize = 68.sp)
                    if (hatEmoji != null) {
                        Text(
                            text = hatEmoji,
                            fontSize = 30.sp,
                            modifier = Modifier.offset(y = (-40).dp)
                        )
                    }
                    if (glassesEmoji != null) {
                        Text(
                            text = glassesEmoji,
                            fontSize = 24.sp,
                            modifier = Modifier.offset(x = 24.dp, y = (-8).dp)
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = reactionEmoji != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = 56.dp, y = (-12).dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.95f),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = reactionEmoji.orEmpty(),
                        fontSize = 24.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PetStatsCard(
    happiness: Int,
    energy: Int,
    careXp: Int,
    combinedXp: Int,
    stageInfo: PetStageInfo
) {
    val milestoneProgress = (careXp % 30) / 30f
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBarColumn(
                    label = "❤️ Lumturia",
                    value = happiness,
                    barColor = Color(0xFFEC4899),
                    modifier = Modifier.weight(1f)
                )
                StatBarColumn(
                    label = "⚡ Energjia",
                    value = energy,
                    barColor = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🌟 Përvoja e Kujdesit: $careXp XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Shkalla: $combinedXp / ${stageInfo.nextXpTarget}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { milestoneProgress.coerceIn(0f, 1f) },
                    color = Color(0xFF16A34A),
                    trackColor = Color(0xFFDCFCE7),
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

@Composable
private fun StatBarColumn(
    label: String,
    value: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(text = "$value%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = barColor,
            trackColor = barColor.copy(alpha = 0.18f),
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
private fun RenamePetDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Emërto Shokun Tënd") },
        text = {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 20) nameInput = it },
                singleLine = true,
                label = { Text("Emri i kafshës") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(nameInput) }) {
                Text("Ruaj")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Anulo")
            }
        }
    )
}
