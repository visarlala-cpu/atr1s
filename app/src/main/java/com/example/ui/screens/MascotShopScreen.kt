package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.MascotShopCatalog
import com.example.data.MascotShopItem
import com.example.data.ShopCategory
import com.example.data.StudentExtrasState
import com.example.data.StudentProfile
import com.example.ui.components.ReactiveMascotAvatar

@Composable
fun MascotShopScreen(
    profile: StudentProfile,
    extras: StudentExtrasState,
    soundManager: SoundManager,
    onBuyOrEquip: (MascotShopItem) -> Unit,
    onUnequip: (MascotShopItem) -> Unit,
    onOpenStickerShop: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by rememberSaveable { mutableStateOf<ShopCategory?>(null) }
    val availableStars = (profile.totalStars - extras.spentStars).coerceAtLeast(0L)

    val equippedHat = MascotShopCatalog.findById(extras.equippedHatId)
    val equippedGlasses = MascotShopCatalog.findById(extras.equippedGlassesId)
    val equippedCompanion = MascotShopCatalog.findById(extras.equippedCompanionId)
    val equippedBg = MascotShopCatalog.findById(extras.equippedBackgroundId)

    val visibleItems = remember(selectedCategory) {
        if (selectedCategory == null) MascotShopCatalog.items else MascotShopCatalog.items.filter { it.category == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            val bgStart = if (equippedBg != null) Color(equippedBg.bgHexStart) else MaterialTheme.colorScheme.secondaryContainer
            val bgEnd = if (equippedBg != null) Color(equippedBg.bgHexEnd) else MaterialTheme.colorScheme.primaryContainer

            Card(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ReactiveMascotAvatar(
                            avatarEmoji = profile.avatarEmoji,
                            equippedHat = equippedHat,
                            equippedGlasses = equippedGlasses,
                            size = 82.dp,
                            containerColor = Color.White.copy(alpha = 0.92f),
                            onTap = { soundManager.playStarPop() }
                        )

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "🛍️ Dyqani i ${profile.studentName}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                if (equippedCompanion != null) {
                                    Text(equippedCompanion.emoji, fontSize = 22.sp)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = "⭐ Yje për shpenzim: $availableStars",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Text(
                                text = "Niveli yt (${profile.totalStars} ⭐) nuk ulet kur blen!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    soundManager.playTap()
                    onOpenStickerShop()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("mascot_to_sticker_shop_button")
            ) {
                Text("🎟️ Shiko Albumin & Dyqanin e Stikerave (${extras.ownedStickerIds.size}/24)")
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = {
                        soundManager.playTap()
                        selectedCategory = null
                    },
                    label = { Text("Të gjitha") }
                )
                ShopCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            soundManager.playTap()
                            selectedCategory = cat
                        },
                        label = { Text("${cat.emoji} ${cat.label}") }
                    )
                }
            }
        }

        items(visibleItems, key = { it.id }) { item ->
            val isUnlocked = item.id in extras.unlockedItemIds
            val isEquipped = when (item.category) {
                ShopCategory.HAT -> extras.equippedHatId == item.id
                ShopCategory.GLASSES -> extras.equippedGlassesId == item.id
                ShopCategory.COMPANION -> extras.equippedCompanionId == item.id
                ShopCategory.BACKGROUND -> extras.equippedBackgroundId == item.id
            }
            val canAfford = availableStars >= item.costStars

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (isEquipped) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_item_${item.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(item.emoji, fontSize = 28.sp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    when {
                        isEquipped -> {
                            OutlinedButton(
                                onClick = {
                                    soundManager.playTap()
                                    onUnequip(item)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("✓ Hiq")
                            }
                        }

                        isUnlocked -> {
                            FilledTonalButton(
                                onClick = {
                                    soundManager.playTap()
                                    onBuyOrEquip(item)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Vish")
                            }
                        }

                        else -> {
                            Button(
                                onClick = { onBuyOrEquip(item) },
                                enabled = canAfford,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Bli ${item.costStars} ⭐")
                            }
                        }
                    }
                }
            }
        }
    }
}
