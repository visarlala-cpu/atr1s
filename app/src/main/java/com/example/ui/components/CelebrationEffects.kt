package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MascotShopItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarParticleSpec(
    val startXFrac: Float,
    val startYFrac: Float,
    val controlXFrac: Float,
    val controlYFrac: Float,
    val delayFrac: Float,
    val radiusDp: Float,
    val spinDeg: Float,
    val color: Color
)

/**
 * Full-screen non-blocking overlay that launches arcing golden stars
 * toward the top-right star counter whenever [burstTrigger] increments.
 */
@Composable
fun FlyingStarsOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    if (burstTrigger <= 0) return

    val progress = remember(burstTrigger) { Animatable(0f) }
    val particles = remember(burstTrigger) {
        val palette = listOf(
            Color(0xFFFBBF24),
            Color(0xFFFDE047),
            Color(0xFFF97316),
            Color(0xFF38BDF8),
            Color(0xFFA78BFA)
        )
        List(12) { idx ->
            val spread = (idx - 5.5f) / 6f
            StarParticleSpec(
                startXFrac = (0.5f + spread * 0.24f).coerceIn(0.15f, 0.85f),
                startYFrac = 0.56f + (idx % 3) * 0.06f,
                controlXFrac = (0.35f + spread * 0.35f).coerceIn(0.1f, 0.95f),
                controlYFrac = 0.20f + (idx % 4) * 0.05f,
                delayFrac = (idx % 5) * 0.045f,
                radiusDp = 10f + (idx % 3) * 4f,
                spinDeg = 220f + (idx % 4) * 90f,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(burstTrigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
        )
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val targetX = size.width - 42.dp.toPx()
            val targetY = 38.dp.toPx()
            val tGlobal = progress.value

            particles.forEach { p ->
                val localT = ((tGlobal - p.delayFrac) / (1f - p.delayFrac)).coerceIn(0f, 1f)
                if (localT <= 0f || localT >= 1f) return@forEach

                val oneMinusT = 1f - localT
                val sx = size.width * p.startXFrac
                val sy = size.height * p.startYFrac
                val cx = size.width * p.controlXFrac
                val cy = size.height * p.controlYFrac

                val x = oneMinusT * oneMinusT * sx + 2f * oneMinusT * localT * cx + localT * localT * targetX
                val y = oneMinusT * oneMinusT * sy + 2f * oneMinusT * localT * cy + localT * localT * targetY
                val alpha = if (localT < 0.15f) localT / 0.15f else (1f - localT).coerceIn(0f, 1f)
                val radius = p.radiusDp.dp.toPx() * (1f - localT * 0.35f)

                rotate(degrees = p.spinDeg * localT, pivot = Offset(x, y)) {
                    val starPath = Path()
                    for (i in 0 until 10) {
                        val angle = -PI / 2.0 + i * PI / 5.0
                        val r = if (i % 2 == 0) radius else radius * 0.46f
                        val px = x + (cos(angle) * r).toFloat()
                        val py = y + (sin(angle) * r).toFloat()
                        if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                    }
                    starPath.close()
                    drawPath(
                        path = starPath,
                        color = p.color.copy(alpha = alpha)
                    )
                }
            }
        }
    }
}

/**
 * Interactive living mascot badge that breathes gently, pulses a soft aura,
 * and performs a spring jump with floating heart/star sparkles when tapped.
 */
@Composable
fun ReactiveMascotAvatar(
    avatarEmoji: String,
    equippedHat: MascotShopItem? = null,
    equippedGlasses: MascotShopItem? = null,
    size: Dp = 60.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val jumpOffset = remember { Animatable(0f) }
    val tapScale = remember { Animatable(1f) }
    var tapCount by remember { mutableIntStateOf(0) }
    var showSparkle by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "reactive_mascot")
    val breathY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_y"
    )
    val tiltDeg by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    val reactionBadges = listOf("✨", "💖", "🌟", "🎉", "🤩")

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = containerColor,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    translationY = breathY + jumpOffset.value
                    rotationZ = tiltDeg
                    scaleX = tapScale.value
                    scaleY = tapScale.value
                }
                .clip(RoundedCornerShape(18.dp))
                .then(
                    if (onTap != null) {
                        Modifier.clickable {
                            tapCount += 1
                            showSparkle = true
                            onTap()
                            scope.launch {
                                launch {
                                    jumpOffset.animateTo(-18f, spring(stiffness = Spring.StiffnessHigh))
                                    jumpOffset.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                                }
                                launch {
                                    tapScale.animateTo(1.18f, spring(stiffness = Spring.StiffnessHigh))
                                    tapScale.animateTo(1f, spring(dampingRatio = 0.5f))
                                }
                                delay(950L)
                                showSparkle = false
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (equippedHat != null) {
                        Text(
                            text = equippedHat.emoji,
                            fontSize = (size.value * 0.22f).sp,
                            lineHeight = (size.value * 0.24f).sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = avatarEmoji,
                            fontSize = if (equippedHat != null) (size.value * 0.37f).sp else (size.value * 0.47f).sp
                        )
                        if (equippedGlasses != null) {
                            Text(text = equippedGlasses.emoji, fontSize = (size.value * 0.20f).sp)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSparkle,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(450)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (-10).dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = reactionBadges[tapCount % reactionBadges.size],
                    fontSize = 15.sp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
