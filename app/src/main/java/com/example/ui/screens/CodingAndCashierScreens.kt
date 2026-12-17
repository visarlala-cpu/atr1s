package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class CodeCommand(val label: String, val emoji: String) {
    FORWARD("Ec 1", "⬆️"),
    FORWARD_2("Ec 2x", "⚡"),
    TURN_RIGHT("Djathtas", "↪️"),
    TURN_LEFT("Majtas", "↩️")
}

private enum class BotDir(val dx: Int, val dy: Int) {
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    fun turnRight(): BotDir = entries[(ordinal + 1) % 4]
    fun turnLeft(): BotDir = entries[(ordinal + 3) % 4]
}

private data class CodingLevel(
    val id: String,
    val title: String,
    val hint: String,
    val startX: Int,
    val startY: Int,
    val startDir: BotDir,
    val goalX: Int,
    val goalY: Int,
    val walls: Set<Pair<Int, Int>>
)

private val codingLevels = listOf(
    CodingLevel(
        id = "code_1",
        title = "Niveli 1: Hapi i Parë",
        hint = "Drejto robotin 🤖 drejt flamurit 🏁 me komandat Ec!",
        startX = 0, startY = 4, startDir = BotDir.RIGHT,
        goalX = 3, goalY = 4,
        walls = setOf(1 to 2, 2 to 2)
    ),
    CodingLevel(
        id = "code_2",
        title = "Niveli 2: Kthesa e Ngjyrave",
        hint = "Ec djathtas, pastaj kthehu lart (Majtas)!",
        startX = 1, startY = 4, startDir = BotDir.RIGHT,
        goalX = 3, goalY = 2,
        walls = setOf(2 to 3, 2 to 2, 4 to 4)
    ),
    CodingLevel(
        id = "code_3",
        title = "Niveli 3: Rreth Pengesave",
        hint = "Përdor ⚡ Ec 2x për rrugë më të shkurtër!",
        startX = 0, startY = 3, startDir = BotDir.UP,
        goalX = 4, goalY = 1,
        walls = setOf(0 to 0, 2 to 1, 2 to 2, 2 to 3)
    ),
    CodingLevel(
        id = "code_4",
        title = "Niveli 4: Labirinti i TIK",
        hint = "Planifiko mirë kthesat Majtas dhe Djathtas!",
        startX = 0, startY = 0, startDir = BotDir.DOWN,
        goalX = 4, goalY = 4,
        walls = setOf(1 to 0, 1 to 1, 1 to 2, 3 to 2, 3 to 3, 3 to 4)
    ),
    CodingLevel(
        id = "code_5",
        title = "Niveli 5: Mjeshtri i Algoritmit",
        hint = "Gjej rrugën e lirë përmes pengesave deri te flamuri!",
        startX = 4, startY = 4, startDir = BotDir.LEFT,
        goalX = 1, goalY = 0,
        walls = setOf(3 to 3, 2 to 3, 1 to 2, 2 to 1, 0 to 1)
    )
)

@Composable
fun CodingBlocksScreen(
    clearedLevelIds: Set<String>,
    soundManager: SoundManager,
    onLevelCleared: (levelId: String, starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    var levelIdx by rememberSaveable { mutableIntStateOf(0) }
    val level = codingLevels[levelIdx.coerceIn(0, codingLevels.lastIndex)]

    val commands = remember { mutableStateListOf<CodeCommand>() }
    var botX by remember(level.id) { mutableIntStateOf(level.startX) }
    var botY by remember(level.id) { mutableIntStateOf(level.startY) }
    var botDir by remember(level.id) { mutableStateOf(level.startDir) }
    var isRunning by remember { mutableStateOf(false) }
    var statusMsg by remember(level.id) { mutableStateOf<Pair<Boolean, String>?>(null) }

    fun resetBot() {
        botX = level.startX
        botY = level.startY
        botDir = level.startDir
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("coding_blocks_screen")
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                codingLevels.forEachIndexed { idx, lvl ->
                    val cleared = lvl.id in clearedLevelIds
                    FilterChip(
                        selected = idx == levelIdx,
                        onClick = {
                            if (!isRunning) {
                                soundManager.playTap()
                                levelIdx = idx
                                commands.clear()
                            }
                        },
                        label = { Text(if (cleared) "✅ ${idx + 1}" else "N${idx + 1}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, Color(0xFF4F46E5).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(level.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(level.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.15f)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cols = 5
                            val rows = 5
                            val cellW = size.width / cols
                            val cellH = size.height / rows

                            for (r in 0 until rows) {
                                for (c in 0 until cols) {
                                    val left = c * cellW + 4f
                                    val top = r * cellH + 4f
                                    val w = cellW - 8f
                                    val h = cellH - 8f
                                    val isWall = (c to r) in level.walls
                                    val isGoal = c == level.goalX && r == level.goalY
                                    val cellColor = when {
                                        isWall -> Color(0xFF334155)
                                        isGoal -> Color(0xFFDCFCE7)
                                        else -> Color(0xFFF1F5F9)
                                    }
                                    drawRoundRect(
                                        color = cellColor,
                                        topLeft = Offset(left, top),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                    drawRoundRect(
                                        color = Color(0xFFCBD5E1),
                                        topLeft = Offset(left, top),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(12f, 12f),
                                        style = Stroke(width = 2f)
                                    )
                                    if (isGoal) {
                                        drawCircle(
                                            color = Color(0xFF16A34A),
                                            radius = minOf(w, h) * 0.25f,
                                            center = Offset(left + w / 2f, top + h / 2f)
                                        )
                                    }
                                }
                            }

                            // Draw Robot with Facing Triangle
                            val cx = botX * cellW + cellW / 2f
                            val cy = botY * cellH + cellH / 2f
                            val rSize = minOf(cellW, cellH) * 0.34f
                            drawCircle(Color(0xFF4F46E5), rSize, Offset(cx, cy))
                            val tip = Offset(cx + botDir.dx * rSize * 0.9f, cy + botDir.dy * rSize * 0.9f)
                            val arrow = Path().apply {
                                moveTo(tip.x, tip.y)
                                val perpX = -botDir.dy * rSize * 0.45f
                                val perpY = botDir.dx * rSize * 0.45f
                                lineTo(cx + perpX, cy + perpY)
                                lineTo(cx - perpX, cy - perpY)
                                close()
                            }
                            drawPath(arrow, Color(0xFFFDE047))
                        }
                    }
                }
            }
        }

        // Command Queue
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧩 Blloqet e Programit (${commands.size}/10):",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    if (!isRunning && commands.isNotEmpty()) {
                                        soundManager.playTap()
                                        commands.removeAt(commands.lastIndex)
                                    }
                                },
                                enabled = !isRunning && commands.isNotEmpty()
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Fshi bllokun e fundit")
                            }
                            IconButton(
                                onClick = {
                                    if (!isRunning) {
                                        soundManager.playTap()
                                        commands.clear()
                                        resetBot()
                                        statusMsg = null
                                    }
                                },
                                enabled = !isRunning
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Rifillo")
                            }
                        }
                    }

                    Text(
                        text = if (commands.isEmpty()) "Zgjidh komandat më poshtë..." else commands.joinToString("  ") { "${it.emoji} ${it.label}" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CodeCommand.entries.forEach { cmd ->
                            OutlinedButton(
                                onClick = {
                                    if (!isRunning && commands.size < 10) {
                                        soundManager.playTap()
                                        commands.add(cmd)
                                    }
                                },
                                enabled = !isRunning && commands.size < 10,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Text("${cmd.emoji}\n${cmd.label}", fontSize = 11.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (statusMsg != null) {
            val (ok, msg) = statusMsg!!
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ok) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        fontWeight = FontWeight.Bold,
                        color = if (ok) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (isRunning || commands.isEmpty()) return@Button
                    soundManager.playTap()
                    isRunning = true
                    statusMsg = null
                    resetBot()
                    scope.launch {
                        var hitWall = false
                        loop@ for (cmd in commands) {
                            when (cmd) {
                                CodeCommand.TURN_RIGHT -> {
                                    botDir = botDir.turnRight()
                                    delay(300L)
                                }
                                CodeCommand.TURN_LEFT -> {
                                    botDir = botDir.turnLeft()
                                    delay(300L)
                                }
                                CodeCommand.FORWARD, CodeCommand.FORWARD_2 -> {
                                    val steps = if (cmd == CodeCommand.FORWARD_2) 2 else 1
                                    repeat(steps) {
                                        val nx = botX + botDir.dx
                                        val ny = botY + botDir.dy
                                        if (nx !in 0..4 || ny !in 0..4 || (nx to ny) in level.walls) {
                                            hitWall = true
                                            return@repeat
                                        }
                                        botX = nx
                                        botY = ny
                                        delay(320L)
                                    }
                                    if (hitWall) break@loop
                                }
                            }
                        }
                        if (hitWall) {
                            soundManager.playWrong()
                            statusMsg = false to "Ups! Roboti u përplas me pengesën ose kufirin. Ndrysho kodin!"
                        } else if (botX == level.goalX && botY == level.goalY) {
                            soundManager.playCelebration()
                            val firstTime = level.id !in clearedLevelIds
                            statusMsg = true to if (firstTime) {
                                "🎉 Bravo! Algoritmi funksionoi! (+5 ⭐)"
                            } else {
                                "🎉 Nivel i zgjidhur me sukses!"
                            }
                            onLevelCleared(level.id, if (firstTime) 5L else 0L)
                        } else {
                            soundManager.playWrong()
                            statusMsg = false to "Pothuajse! Roboti nuk mbërriti te rrethi i gjelbër."
                        }
                        isRunning = false
                    }
                },
                enabled = !isRunning && commands.isNotEmpty(),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("coding_run_btn")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isRunning) "Duke Ekzekutuar..." else "▶️ Ekzekuto Programin", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private data class ShopCustomerOrder(
    val customerEmoji: String,
    val customerName: String,
    val items: List<Pair<String, Int>>,
    val paidAmount: Int
) {
    val totalPrice: Int get() = items.sumOf { it.second }
    val expectedChange: Int get() = paidAmount - totalPrice
}

private val marketCatalog = listOf(
    "📓 Fletore" to 120,
    "✏️ Laps" to 40,
    "📏 Vizore" to 90,
    "🖍️ Ngjyra" to 180,
    "🍎 Mollë" to 60,
    "🧃 Lëng" to 80,
    "📖 Libër" to 350,
    "✂️ Gërshërë" to 150
)

private fun generateShopOrder(seed: Int): ShopCustomerOrder {
    val customers = listOf("👧 Era" , "👦 Jon", "👧 Klea", "👦 Noa")
    val picked = customers[seed % customers.size].split(" ")
    val a = marketCatalog[(seed * 3) % marketCatalog.size]
    val b = marketCatalog[(seed * 5 + 2) % marketCatalog.size]
    val rawTotal = a.second + b.second
    val roundedTotal = ((rawTotal + 9) / 10) * 10
    val diff = roundedTotal - rawTotal
    val adjustedB = b.first to (b.second + diff)
    val paid = when {
        roundedTotal <= 200 -> 200
        roundedTotal <= 500 -> 500
        else -> 1000
    }
    return ShopCustomerOrder(
        customerEmoji = picked[0],
        customerName = picked[1],
        items = listOf(a, adjustedB),
        paidAmount = paid
    )
}

@Composable
fun MathShopCashierScreen(
    solvedCount: Int,
    soundManager: SoundManager,
    onOrderServed: (starsEarned: Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var roundSeed by rememberSaveable { mutableIntStateOf(solvedCount + 1) }
    val order = remember(roundSeed) { generateShopOrder(roundSeed) }
    var trayAmount by rememberSaveable(roundSeed) { mutableIntStateOf(0) }
    var feedback by remember(roundSeed) { mutableStateOf<Pair<Boolean, String>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("math_shop_screen")
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(order.customerEmoji, fontSize = 40.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Klienti ${order.customerName} bleu:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        order.items.forEach { (name, price) ->
                            Text(
                                text = "• $name — $price Lekë",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                        Text(
                            text = "🛒 $solvedCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Shuma totale:", style = MaterialTheme.typography.bodyLarge)
                        Text("${order.totalPrice} Lekë", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Klienti pagoi:", style = MaterialTheme.typography.bodyLarge)
                        Text("${order.paidAmount} Lekë", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF047857))
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kusuri në arkë:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$trayAmount Lekë",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "💵 Zgjidh kartëmonedhat dhe monedhat për kusurin:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            val coins = listOf(500, 200, 100, 50, 20, 10)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                coins.chunked(3).forEach { rowCoins ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowCoins.forEach { amount ->
                            OutlinedButton(
                                onClick = {
                                    soundManager.playTap()
                                    trayAmount += amount
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("cashier_coin_$amount")
                            ) {
                                Text("+$amount L", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }

        if (feedback != null) {
            val (ok, msg) = feedback!!
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ok) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        fontWeight = FontWeight.Bold,
                        color = if (ok) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        soundManager.playTap()
                        trayAmount = 0
                        feedback = null
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    Text("Pastro", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        if (trayAmount == order.expectedChange) {
                            soundManager.playCelebration()
                            feedback = true to "🎉 Saktë! Kusuri është ${order.expectedChange} Lekë! (+5 ⭐)"
                            onOrderServed(5L)
                            roundSeed++
                        } else {
                            soundManager.playWrong()
                            val hint = if (trayAmount < order.expectedChange) "Mungon akoma kusur!" else "Ke dhënë më shumë sesa duhet!"
                            feedback = false to "$hint (${order.paidAmount} - ${order.totalPrice} = ?)"
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("cashier_submit_btn")
                ) {
                    Text("💵 Jep Kusurin (+5 ⭐)", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
