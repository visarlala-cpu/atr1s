package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.SoundManager
import com.example.data.StickerCatalog
import com.example.data.StickerItem
import com.example.data.StickerSet
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile

@Composable
fun StickerShopScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    revealedMysterySticker: StickerItem?,
    onBuySticker: (StickerItem) -> Unit,
    onOpenMysteryPack: () -> Unit,
    onDismissMysteryReveal: () -> Unit,
    onToggleFavoriteSticker: (StickerItem) -> Unit,
    onOpenMascotShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSet by rememberSaveable { mutableStateOf<StickerSet?>(null) }
    var inspectedSticker by remember { mutableStateOf<StickerItem?>(null) }

    val availableStars = (profile.totalStars - extras.spentStars).coerceAtLeast(0L)
    val ownedSet = extras.ownedStickerIds
    val totalStickers = StickerCatalog.stickers.size
    val ownedCount = ownedSet.size
    val collectionProgress = (ownedCount.toFloat() / totalStickers.coerceAtLeast(1)).coerceIn(0f, 1f)
    val favoriteSticker = StickerCatalog.findById(extras.favoriteStickerId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sticker_shop_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 0
                },
                text = { Text("📖 Albumi ($ownedCount/$totalStickers)") },
                modifier = Modifier.testTag("sticker_tab_album")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    soundManager.playTap()
                    selectedTab = 1
                },
                text = { Text("🎁 Dyqani i Yjeve") },
                modifier = Modifier.testTag("sticker_tab_shop")
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                StickerBalanceHeroCard(
                    studentName = profile.studentName,
                    avatarEmoji = profile.avatarEmoji,
                    favoriteSticker = favoriteSticker,
                    availableStars = availableStars,
                    totalLifetimeStars = profile.totalStars,
                    ownedCount = ownedCount,
                    totalStickers = totalStickers,
                    progress = collectionProgress,
                    onOpenMascotShop = {
                        soundManager.playTap()
                        onOpenMascotShop()
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSet == null,
                        onClick = {
                            soundManager.playTap()
                            selectedSet = null
                        },
                        label = { Text("✨ Të gjitha setet") }
                    )
                    StickerSet.entries.forEach { set ->
                        FilterChip(
                            selected = selectedSet == set,
                            onClick = {
                                soundManager.playTap()
                                selectedSet = set
                            },
                            label = { Text("${set.emoji} ${set.title}") }
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                val visibleSets = if (selectedSet == null) StickerSet.entries else listOf(selectedSet!!)
                visibleSets.forEach { set ->
                    val setStickers = StickerCatalog.bySet(set)
                    val setOwnedCount = setStickers.count { it.id in ownedSet }
                    val isSetComplete = setOwnedCount == setStickers.size

                    item(key = "set_header_${set.id}") {
                        SetProgressBanner(
                            set = set,
                            ownedCount = setOwnedCount,
                            totalCount = setStickers.size,
                            isComplete = isSetComplete
                        )
                    }

                    items(setStickers.chunked(3), key = { row -> "album_row_${set.id}_${row.first().id}" }) { rowStickers ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowStickers.forEach { sticker ->
                                val isOwned = sticker.id in ownedSet
                                val isFav = extras.favoriteStickerId == sticker.id
                                StickerAlbumTile(
                                    sticker = sticker,
                                    isOwned = isOwned,
                                    isFavorite = isFav,
                                    onClick = {
                                        soundManager.playTap()
                                        inspectedSticker = sticker
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowStickers.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                item(key = "mystery_pack_banner") {
                    MysteryPackCard(
                        availableStars = availableStars,
                        allCollected = ownedCount >= totalStickers,
                        remainingCount = (totalStickers - ownedCount).coerceAtLeast(0),
                        onOpenPack = onOpenMysteryPack
                    )
                }

                val filteredStickers = StickerCatalog.stickers
                    .filter { selectedSet == null || it.set == selectedSet }
                    .sortedBy { if (it.id in ownedSet) 1 else 0 }

                items(filteredStickers, key = { "shop_${it.id}" }) { sticker ->
                    val isOwned = sticker.id in ownedSet
                    val canAfford = availableStars >= sticker.costStars
                    StickerShopRowCard(
                        sticker = sticker,
                        isOwned = isOwned,
                        canAfford = canAfford,
                        onBuy = { onBuySticker(sticker) },
                        onInspect = {
                            soundManager.playTap()
                            inspectedSticker = sticker
                        }
                    )
                }
            }
        }
    }

    val detailSticker = inspectedSticker
    if (detailSticker != null) {
        val isOwned = detailSticker.id in ownedSet
        StickerDetailDialog(
            sticker = detailSticker,
            isOwned = isOwned,
            isFavorite = extras.favoriteStickerId == detailSticker.id,
            canAfford = availableStars >= detailSticker.costStars,
            onToggleFavorite = {
                onToggleFavoriteSticker(detailSticker)
                inspectedSticker = null
            },
            onBuy = {
                onBuySticker(detailSticker)
                inspectedSticker = null
            },
            onDismiss = { inspectedSticker = null }
        )
    }

    if (revealedMysterySticker != null) {
        MysteryPackRevealDialog(
            sticker = revealedMysterySticker,
            onDismiss = onDismissMysteryReveal
        )
    }
}

@Composable
private fun StickerBalanceHeroCard(
    studentName: String,
    avatarEmoji: String,
    favoriteSticker: StickerItem?,
    availableStars: Long,
    totalLifetimeStars: Long,
    ownedCount: Int,
    totalStickers: Int,
    progress: Float,
    onOpenMascotShop: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFEF3C7), Color(0xFFFCE7F3), Color(0xFFEDE9FE))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = favoriteSticker?.emoji ?: avatarEmoji,
                            fontSize = 30.sp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "🎟️ Albumi i $studentName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Surface(shape = CircleShape, color = Color.White) {
                        Text(
                            text = "⭐ Yje për shpenzim: $availableStars (Totali: $totalLifetimeStars)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Progresi i Koleksionit: $ownedCount / $totalStickers stikerë",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF7C3AED)
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = Color(0xFF7C3AED),
                    trackColor = Color.White.copy(alpha = 0.7f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            OutlinedButton(
                onClick = onOpenMascotShop,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("sticker_to_mascot_shop_button")
            ) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shiko edhe Dyqanin e Maskotës 🛍️", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SetProgressBanner(
    set: StickerSet,
    ownedCount: Int,
    totalCount: Int,
    isComplete: Boolean
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(set.bgHex),
        border = BorderStroke(1.dp, Color(set.accentHex).copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(set.emoji, fontSize = 22.sp)
                Column {
                    Text(
                        text = set.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "$ownedCount/$totalCount stikerë",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(set.accentHex),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = if (isComplete) Color(0xFF16A34A) else Color.White
            ) {
                Text(
                    text = if (isComplete) "✅ Kompletuar!" else "🎁 +${StickerCatalog.SET_COMPLETION_BONUS} ⭐",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isComplete) Color.White else Color(0xFFB45309),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun StickerAlbumTile(
    sticker: StickerItem,
    isOwned: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOwned) Color(sticker.set.bgHex) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            width = if (isOwned) 2.5.dp else 1.dp,
            color = if (isOwned) Color.White else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isOwned) 3.dp else 0.dp),
        modifier = modifier
            .heightIn(min = 122.dp)
            .graphicsLayer {
                if (isOwned) rotationZ = sticker.tiltDeg
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("sticker_tile_${sticker.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            if (isFavorite && isOwned) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF59E0B),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Stikeri favorit",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isOwned) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(sticker.emoji, fontSize = 28.sp)
                        }
                    }
                    Text(
                        text = sticker.title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(sticker.rarity.badgeHex)
                    ) {
                        Text(
                            text = sticker.rarity.label,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(sticker.rarity.textHex),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(46.dp)
                            .alpha(0.75f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "I kyçur",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = sticker.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${sticker.costStars} ⭐",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MysteryPackCard(
    availableStars: Long,
    allCollected: Boolean,
    remainingCount: Int,
    onOpenPack: () -> Unit
) {
    val canAfford = availableStars >= StickerCatalog.MYSTERY_PACK_COST && !allCollected
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4F46E5)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)))
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🎁", fontSize = 34.sp)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Pako Surprizë Stikerash",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = if (allCollected) {
                        "Urime! I ke zhbllokuar të gjithë stikerat!"
                    } else {
                        "Zhbllokon një stiker të ri që nuk e ke ($remainingCount mbeten)!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpenPack,
                    enabled = canAfford,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color(0xFF0F172A)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mystery_pack_open_button")
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (allCollected) "Kompletuar 24/24" else "Hap Pakon (${StickerCatalog.MYSTERY_PACK_COST} ⭐)",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerShopRowCard(
    sticker: StickerItem,
    isOwned: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit,
    onInspect: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isOwned) Color(0xFF16A34A).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onInspect)
            .testTag("sticker_shop_row_${sticker.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(sticker.set.bgHex),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(sticker.emoji, fontSize = 28.sp)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sticker.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(sticker.rarity.badgeHex)
                    ) {
                        Text(
                            text = sticker.rarity.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(sticker.rarity.textHex),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${sticker.set.emoji} ${sticker.set.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isOwned) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFDCFCE7)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Në album",
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Në Album",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sticker_buy_${sticker.id}")
                ) {
                    Text("Bli ${sticker.costStars} ⭐", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StickerDetailDialog(
    sticker: StickerItem,
    isOwned: Boolean,
    isFavorite: Boolean,
    canAfford: Boolean,
    onToggleFavorite: () -> Unit,
    onBuy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(sticker.set.bgHex),
                    border = BorderStroke(3.dp, Color(sticker.set.accentHex).copy(alpha = 0.4f)),
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer { rotationZ = sticker.tiltDeg * 1.5f }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(sticker.emoji, fontSize = 48.sp)
                    }
                }

                Surface(shape = CircleShape, color = Color(sticker.rarity.badgeHex)) {
                    Text(
                        text = sticker.rarity.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(sticker.rarity.textHex),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = sticker.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${sticker.set.emoji} ${sticker.set.title}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(sticker.set.accentHex)
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${sticker.funFact}",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (isOwned) {
                    Button(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFavorite) "✓ Stikeri yt Favorit (Hiq)" else "Vendos si Stiker Favorit")
                    }
                } else {
                    Button(
                        onClick = onBuy,
                        enabled = canAfford,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Bli për ${sticker.costStars} ⭐")
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Mbyll")
                }
            }
        }
    }
}

@Composable
private fun MysteryPackRevealDialog(
    sticker: StickerItem,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(contentAlignment = Alignment.Center) {
            ConfettiOverlay(modifier = Modifier.size(340.dp))
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B)
                        )
                        Text(
                            text = "STIKER I RI!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4F46E5)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(sticker.set.bgHex),
                        border = BorderStroke(3.dp, Color(0xFFF59E0B)),
                        modifier = Modifier
                            .size(104.dp)
                            .graphicsLayer { rotationZ = sticker.tiltDeg * 1.8f }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(sticker.emoji, fontSize = 54.sp)
                        }
                    }

                    Surface(shape = CircleShape, color = Color(sticker.rarity.badgeHex)) {
                        Text(
                            text = sticker.rarity.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(sticker.rarity.textHex),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = sticker.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = sticker.funFact,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("mystery_reveal_close_button")
                    ) {
                        Text("Shto në Album! 🎉", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
