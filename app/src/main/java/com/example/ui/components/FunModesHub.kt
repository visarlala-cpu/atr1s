package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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

@Composable
fun FunModesHub(
    availableStars: Long,
    blitzHighScore: Int,
    onOpenDuel: () -> Unit,
    onOpenBlitz: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenMascotShop: () -> Unit,
    onOpenSmartTutor: () -> Unit,
    onOpenVideoStudio: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "🚀 Arenë & Mjete të Zgjuara",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HubActionCard(
                emoji = "🤖",
                title = "Ndihmësi AI",
                subtitle = "Pyet & gjenero ushtrime",
                containerColor = Color(0xFFEDE9FE),
                accentColor = Color(0xFF6D28D9),
                tag = "hub_smart_tutor",
                onClick = onOpenSmartTutor
            )
            HubActionCard(
                emoji = "🎥",
                title = "Video + Kuiz",
                subtitle = "Mini-video AI & MP4",
                containerColor = Color(0xFFE0F2FE),
                accentColor = Color(0xFF0369A1),
                tag = "hub_video_studio",
                onClick = onOpenVideoStudio
            )
            HubActionCard(
                emoji = "⚔️",
                title = "Duel me Shokun",
                subtitle = "2 lojtarë në një telefon",
                containerColor = Color(0xFFFFE4E6),
                accentColor = Color(0xFFBE123C),
                tag = "hub_duel",
                onClick = onOpenDuel
            )
            HubActionCard(
                emoji = "⚡",
                title = "60s Rrufe",
                subtitle = "Rekordi: $blitzHighScore pikë",
                containerColor = Color(0xFFFEF3C7),
                accentColor = Color(0xFFB45309),
                tag = "hub_blitz",
                onClick = onOpenBlitz
            )
            HubActionCard(
                emoji = "🃏",
                title = "Karta 3D",
                subtitle = "Anglisht, Matematikë, Histori",
                containerColor = Color(0xFFDBEAFE),
                accentColor = Color(0xFF1D4ED8),
                tag = "hub_flashcards",
                onClick = onOpenFlashcards
            )
            HubActionCard(
                emoji = "🛍️",
                title = "Dyqani i Maskotës",
                subtitle = "$availableStars ⭐ të lira",
                containerColor = Color(0xFFD1FAE5),
                accentColor = Color(0xFF047857),
                tag = "hub_mascot_shop",
                onClick = onOpenMascotShop
            )
        }
    }
}

@Composable
private fun HubActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    containerColor: Color,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember(tag) { MutableInteractionSource() }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .width(154.dp)
            .bouncyPress(interactionSource)
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emoji, fontSize = 23.sp)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
