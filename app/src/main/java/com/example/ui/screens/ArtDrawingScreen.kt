package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.SavedArtwork
import com.example.data.SavedPoint
import com.example.data.SavedStroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class ColoringTemplate(val id: String, val label: String, val emoji: String) {
    FREE("free", "Fletë e Lirë", "⬜"),
    CASTLE("castle", "Kalaja", "🏰"),
    FLOWER("flower", "Lulja", "🌺"),
    ROCKET("rocket", "Raketa", "🚀"),
    BUTTERFLY("butterfly", "Flutura", "🦋");

    companion object {
        fun fromId(id: String): ColoringTemplate =
            entries.firstOrNull { it.id == id } ?: FREE
    }
}

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float
)

private val artColors = listOf(
    Color(0xFFEF4444), // Red
    Color(0xFFF97316), // Orange
    Color(0xFFEAB308), // Yellow
    Color(0xFF22C55E), // Green
    Color(0xFF06B6D4), // Cyan
    Color(0xFF2563EB), // Blue
    Color(0xFF8B5CF6), // Purple
    Color(0xFFEC4899), // Pink
    Color(0xFF0F172A), // Dark ink
    Color(0xFFFFFFFF)  // Eraser
)

@Composable
fun ArtDrawingScreen(
    soundManager: SoundManager,
    onArtworkCompleted: (templateId: String, starsEarned: Long) -> Unit,
    onSaveArtwork: (SavedArtwork) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTemplate by rememberSaveable { mutableStateOf(ColoringTemplate.CASTLE) }
    var selectedColorIdx by rememberSaveable { mutableStateOf(0) }
    var brushWidthPx by rememberSaveable { mutableFloatStateOf(16f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }
    val rewardedTemplates = remember { mutableStateListOf<String>() }

    val activeColor = artColors[selectedColorIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("art_drawing_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Template picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColoringTemplate.entries.forEach { tpl ->
                FilterChip(
                    selected = selectedTemplate == tpl,
                    onClick = {
                        soundManager.playTap()
                        selectedTemplate = tpl
                    },
                    label = { Text("${tpl.emoji} ${tpl.label}") },
                    modifier = Modifier.testTag("art_template_${tpl.id}")
                )
            }
        }

        // Drawing Canvas Card (non-scrollable container for smooth finger painting)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(selectedColorIdx, brushWidthPx) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawStroke(
                                            points = currentPoints.toList(),
                                            color = activeColor,
                                            widthPx = brushWidthPx
                                        )
                                    )
                                    currentPoints.clear()
                                }
                            },
                            onDragCancel = {
                                currentPoints.clear()
                            }
                        )
                    }
                    .testTag("art_canvas")
            ) {
                // User paint strokes
                strokes.forEach { stroke ->
                    drawStrokePath(stroke.points, stroke.color, stroke.widthPx)
                }
                if (currentPoints.isNotEmpty()) {
                    drawStrokePath(currentPoints, activeColor, brushWidthPx)
                }
                // Crisp black outline template on top so coloring stays clean!
                drawTemplateOutline(selectedTemplate)
            }
        }

        // Color palette
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            artColors.forEachIndexed { idx, color ->
                val isSelected = idx == selectedColorIdx
                val isEraser = idx == artColors.lastIndex
                Surface(
                    shape = CircleShape,
                    color = color,
                    border = BorderStroke(
                        width = if (isSelected) 3.5.dp else 1.5.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (isSelected) 42.dp else 36.dp)
                        .clip(CircleShape)
                        .clickable {
                            soundManager.playTap()
                            selectedColorIdx = idx
                        }
                        .testTag("art_color_$idx")
                ) {
                    if (isEraser) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🧽", fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Brush sizes + Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(8f to "Hollë", 18f to "Mesme", 32f to "Trashë").forEach { (w, lbl) ->
                    FilterChip(
                        selected = brushWidthPx == w,
                        onClick = {
                            soundManager.playTap()
                            brushWidthPx = w
                        },
                        label = { Text(lbl, fontSize = 12.sp) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            soundManager.playTap()
                            strokes.removeAt(strokes.lastIndex)
                        }
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.testTag("art_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Zhbëj vijën e fundit")
                }
                IconButton(
                    onClick = {
                        soundManager.playTap()
                        strokes.clear()
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.testTag("art_clear_button")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Pastro kanavacën")
                }
            }
        }

        Button(
            onClick = {
                soundManager.playCelebration()
                val cw = canvasSize.width.coerceAtLeast(1).toFloat()
                val ch = canvasSize.height.coerceAtLeast(1).toFloat()
                val savedStrokes = strokes.map { st ->
                    SavedStroke(
                        points = st.points.map { pt ->
                            SavedPoint(
                                x = (pt.x / cw).coerceIn(0f, 1f),
                                y = (pt.y / ch).coerceIn(0f, 1f)
                            )
                        },
                        colorArgb = st.color.toArgb().toLong(),
                        widthNorm = (st.widthPx / cw).coerceIn(0.004f, 0.08f)
                    )
                }
                val now = System.currentTimeMillis()
                onSaveArtwork(
                    SavedArtwork(
                        id = "art_$now",
                        templateId = selectedTemplate.id,
                        title = "${selectedTemplate.emoji} ${selectedTemplate.label}",
                        strokes = savedStrokes,
                        createdAtMillis = now
                    )
                )
                val alreadyRewarded = selectedTemplate.id in rewardedTemplates
                if (!alreadyRewarded) {
                    rewardedTemplates.add(selectedTemplate.id)
                }
                onArtworkCompleted(selectedTemplate.id, if (alreadyRewarded) 0L else 5L)
            },
            enabled = strokes.size >= 2,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("art_finish_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedTemplate.id in rewardedTemplates) {
                    "✨ Ruaj Kryeveprën!"
                } else {
                    "✨ Përfundo Pikturën (+5 ⭐)"
                },
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

internal fun DrawScope.drawStrokePath(points: List<Offset>, color: Color, widthPx: Float) {
    if (points.size == 1) {
        drawCircle(color = color, radius = widthPx / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawTemplateOutline(template: ColoringTemplate, scaleFactor: Float = 1f) {
    val lineColor = Color(0xFF1E293B)
    val stroke = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cx = size.width / 2f
    val cy = size.height / 2f

    withTransform({
        if (scaleFactor != 1f) {
            scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset(cx, cy))
        }
    }) {
        when (template) {
        ColoringTemplate.FREE -> Unit
        ColoringTemplate.CASTLE -> {
            // Main castle wall
            drawRect(lineColor, Offset(cx - 140f, cy - 40f), Size(280f, 180f), style = stroke)
            // Left & right towers
            drawRect(lineColor, Offset(cx - 180f, cy - 110f), Size(65f, 250f), style = stroke)
            drawRect(lineColor, Offset(cx + 115f, cy - 110f), Size(65f, 250f), style = stroke)
            // Tower roofs
            val leftRoof = Path().apply {
                moveTo(cx - 188f, cy - 110f)
                lineTo(cx - 147.5f, cy - 175f)
                lineTo(cx - 107f, cy - 110f)
                close()
            }
            val rightRoof = Path().apply {
                moveTo(cx + 107f, cy - 110f)
                lineTo(cx + 147.5f, cy - 175f)
                lineTo(cx + 188f, cy - 110f)
                close()
            }
            drawPath(leftRoof, lineColor, style = stroke)
            drawPath(rightRoof, lineColor, style = stroke)
            // Arched gate
            drawArc(lineColor, 180f, 180f, false, Offset(cx - 42f, cy + 45f), Size(84f, 84f), style = stroke)
            drawLine(lineColor, Offset(cx - 42f, cy + 87f), Offset(cx - 42f, cy + 140f), strokeWidth = 5f)
            drawLine(lineColor, Offset(cx + 42f, cy + 87f), Offset(cx + 42f, cy + 140f), strokeWidth = 5f)
        }
        ColoringTemplate.FLOWER -> {
            // Stem & leaves
            drawLine(lineColor, Offset(cx, cy + 40f), Offset(cx, cy + 200f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawOval(lineColor, Offset(cx - 75f, cy + 95f), Size(70f, 34f), style = stroke)
            drawOval(lineColor, Offset(cx + 5f, cy + 120f), Size(70f, 34f), style = stroke)
            // Petals
            for (p in 0 until 6) {
                val ang = (2f * PI / 6 * p).toFloat()
                val px = cx + cos(ang) * 76f
                val py = (cy - 30f) + sin(ang) * 76f
                drawCircle(lineColor, radius = 44f, center = Offset(px, py), style = stroke)
            }
            drawCircle(lineColor, radius = 38f, center = Offset(cx, cy - 30f), style = stroke)
        }
        ColoringTemplate.ROCKET -> {
            val body = Path().apply {
                moveTo(cx, cy - 170f)
                cubicTo(cx + 80f, cy - 90f, cx + 70f, cy + 40f, cx + 52f, cy + 110f)
                lineTo(cx - 52f, cy + 110f)
                cubicTo(cx - 70f, cy + 40f, cx - 80f, cy - 90f, cx, cy - 170f)
                close()
            }
            drawPath(body, lineColor, style = stroke)
            drawCircle(lineColor, radius = 34f, center = Offset(cx, cy - 35f), style = stroke)
            // Fins
            val leftFin = Path().apply {
                moveTo(cx - 56f, cy + 45f)
                lineTo(cx - 105f, cy + 135f)
                lineTo(cx - 48f, cy + 110f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(cx + 56f, cy + 45f)
                lineTo(cx + 105f, cy + 135f)
                lineTo(cx + 48f, cy + 110f)
                close()
            }
            drawPath(leftFin, lineColor, style = stroke)
            drawPath(rightFin, lineColor, style = stroke)
        }
        ColoringTemplate.BUTTERFLY -> {
            // Body
            drawOval(lineColor, Offset(cx - 16f, cy - 95f), Size(32f, 190f), style = stroke)
            // Antennae
            drawLine(lineColor, Offset(cx - 8f, cy - 95f), Offset(cx - 40f, cy - 145f), strokeWidth = 4f)
            drawLine(lineColor, Offset(cx + 8f, cy - 95f), Offset(cx + 40f, cy - 145f), strokeWidth = 4f)
            // Wings
            drawOval(lineColor, Offset(cx - 165f, cy - 110f), Size(145f, 110f), style = stroke)
            drawOval(lineColor, Offset(cx + 20f, cy - 110f), Size(145f, 110f), style = stroke)
            drawOval(lineColor, Offset(cx - 135f, cy + 5f), Size(115f, 95f), style = stroke)
            drawOval(lineColor, Offset(cx + 20f, cy + 5f), Size(115f, 95f), style = stroke)
        }
    }
    }
}
