package com.kabaddiarena.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kabaddiarena.app.data.ActionEntity
import com.kabaddiarena.app.data.ActionType
import com.kabaddiarena.app.data.MatchEntity
import com.kabaddiarena.app.model.PerformanceStats
import kotlinx.coroutines.launch

@Composable
fun KabaddiArenaAppScreen(
    viewModel: KabaddiViewModel,
    onShareCard: (Bitmap) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    KabaddiTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Header()
                }

                item {
                    MatchStarter(
                        activeMatch = state.activeMatch,
                        onStart = viewModel::startMatch
                    )
                }

                if (state.activeMatch != null) {
                    item {
                        CourtLogger(
                            selectedX = state.selectedX,
                            selectedY = state.selectedY,
                            actions = state.actions,
                            onSelect = viewModel::selectZone
                        )
                    }
                    item {
                        LiveButtons(
                            canUndo = state.actions.isNotEmpty(),
                            onLog = viewModel::log,
                            onUndo = viewModel::undo
                        )
                    }
                    item {
                        PerformanceCardHost(
                            match = state.activeMatch!!,
                            stats = state.stats,
                            actions = state.actions,
                            onVideoChange = viewModel::updateVideo,
                            onShareCard = onShareCard
                        )
                    }
                }

                item {
                    MatchHistory(
                        matches = state.matches,
                        activeId = state.activeMatch?.id,
                        onOpen = viewModel::openMatch
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Kabaddi Arena",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Personal Performance Scout for Matti tournaments",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF51606B)
        )
    }
}

@Composable
private fun MatchStarter(
    activeMatch: MatchEntity?,
    onStart: (String, String) -> Unit
) {
    var opponent by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    SectionCard {
        Text("Match Start", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = opponent,
                onValueChange = { opponent = it },
                label = { Text("Opponent Team") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { onStart(opponent, date) },
            enabled = opponent.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(if (activeMatch == null) "Start Match" else "Start New Match")
        }
    }
}

@Composable
private fun CourtLogger(
    selectedX: Float,
    selectedY: Float,
    actions: List<ActionEntity>,
    onSelect: (Float, Float) -> Unit
) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Court Heatmap", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${actions.size} logs", color = Color(0xFF51606B))
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.9f)
                .background(Color(0xFFE4A35B), RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFF873F18), RoundedCornerShape(8.dp))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: continue
                            if (change.pressed) {
                                onSelect(
                                    change.position.x / size.width,
                                    change.position.y / size.height
                                )
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val line = Color(0xFF873F18)
                val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                drawLine(line, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 3f)
                drawLine(line, Offset(size.width * 0.25f, 0f), Offset(size.width * 0.25f, size.height), 2f, pathEffect = dash)
                drawLine(line, Offset(size.width * 0.75f, 0f), Offset(size.width * 0.75f, size.height), 2f, pathEffect = dash)
                drawLine(line, Offset(0f, size.height * 0.33f), Offset(size.width, size.height * 0.33f), 2f, pathEffect = dash)
                drawLine(line, Offset(0f, size.height * 0.66f), Offset(size.width, size.height * 0.66f), 2f, pathEffect = dash)

                actions.forEach { action ->
                    val color = if (action.success) Color(0xFF1D6F62) else Color(0xFFC73E1D)
                    drawCircle(
                        color = color.copy(alpha = 0.30f),
                        radius = if (action.success) 18f else 24f,
                        center = Offset(action.zoneX * size.width, action.zoneY * size.height)
                    )
                    drawCircle(
                        color = color,
                        radius = 7f,
                        center = Offset(action.zoneX * size.width, action.zoneY * size.height)
                    )
                }

                drawCircle(
                    color = Color.White,
                    radius = 16f,
                    center = Offset(selectedX * size.width, selectedY * size.height),
                    style = Stroke(width = 5f)
                )
                drawCircle(
                    color = Color(0xFF101820),
                    radius = 7f,
                    center = Offset(selectedX * size.width, selectedY * size.height)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tap the court zone before logging a raid or tackle.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF51606B)
        )
    }
}

@Composable
private fun LiveButtons(
    canUndo: Boolean,
    onLog: (ActionType) -> Unit,
    onUndo: () -> Unit
) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Live Logger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedButton(
                onClick = onUndo,
                enabled = canUndo,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Undo")
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Raid", fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LoggerButton(ActionType.EmptyRaid, onLog)
            LoggerButton(ActionType.TouchPoint, onLog)
            LoggerButton(ActionType.BonusPoint, onLog)
            LoggerButton(ActionType.FailedRaid, onLog, danger = true)
        }
        Spacer(Modifier.height(10.dp))
        Text("Tackle", fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LoggerButton(ActionType.SuccessfulTackle, onLog)
            LoggerButton(ActionType.FailedTackle, onLog, danger = true)
            LoggerButton(ActionType.SuperTackle, onLog, highlight = true)
        }
    }
}

@Composable
private fun LoggerButton(
    actionType: ActionType,
    onLog: (ActionType) -> Unit,
    danger: Boolean = false,
    highlight: Boolean = false
) {
    val color = when {
        danger -> Color(0xFFC73E1D)
        highlight -> Color(0xFF3658A8)
        else -> MaterialTheme.colorScheme.secondary
    }
    ElevatedButton(
        onClick = { onLog(actionType) },
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.elevatedButtonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text("${actionType.shortLabel}  ${actionType.defaultPoints} pt")
    }
}

@Composable
private fun PerformanceCardHost(
    match: MatchEntity,
    stats: PerformanceStats,
    actions: List<ActionEntity>,
    onVideoChange: (String) -> Unit,
    onShareCard: (Bitmap) -> Unit
) {
    var video by remember(match.id) { mutableStateOf(match.videoLink) }
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PerformanceCard(
            match = match,
            stats = stats,
            actions = actions,
            modifier = Modifier.drawWithContent {
                graphicsLayer.record(
                    size = IntSize(size.width.toInt(), size.height.toInt())
                ) {
                    this@drawWithContent.drawContent()
                }
                drawLayer(graphicsLayer)
            }
        )
        SectionCard {
            Text("Best Raid Video", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = video,
                    onValueChange = {
                        video = it
                        onVideoChange(it)
                    },
                    label = { Text("Simulated video link") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        scope.launch {
                            onShareCard(graphicsLayer.toImageBitmap().asAndroidBitmap())
                        }
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Share Card")
                }
            }
        }
    }
}

@Composable
private fun PerformanceCard(
    match: MatchEntity,
    stats: PerformanceStats,
    actions: List<ActionEntity>,
    modifier: Modifier = Modifier
) {
    SectionCard(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
    ) {
        Text("Performance Card", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        Text("vs ${match.opponentTeam} | ${match.matchDate}", color = Color(0xFF51606B))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile("Total Points", stats.totalPoints.toString(), Modifier.weight(1f))
            StatTile("Raid Success", "${stats.raidSuccess}%", Modifier.weight(1f))
            StatTile("Tackle Success", "${stats.tackleSuccess}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile("Raids", "${stats.successfulRaids}/${stats.totalRaids}", Modifier.weight(1f))
            StatTile("Tackles", "${stats.successfulTackles}/${stats.totalTackles}", Modifier.weight(1f))
            StatTile("Weak Zone", stats.weakZone, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        PointGraph(actions = actions)
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFF3E3CA), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color(0xFF51606B))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun PointGraph(actions: List<ActionEntity>) {
    val cumulative = actions.runningFold(0) { total, action -> total + action.points }
    val max = cumulative.maxOrNull()?.coerceAtLeast(1) ?: 1
    Column {
        Text("Point Graph", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Color.White, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            val graphWidth = size.width - 24f
            val graphHeight = size.height - 24f
            val left = 12f
            val top = 12f
            drawLine(Color(0xFFB7AAA0), Offset(left, top), Offset(left, top + graphHeight), 2f)
            drawLine(Color(0xFFB7AAA0), Offset(left, top + graphHeight), Offset(left + graphWidth, top + graphHeight), 2f)
            if (cumulative.size > 1) {
                cumulative.zipWithNext().forEachIndexed { index, (a, b) ->
                    val x1 = left + graphWidth * (index.toFloat() / (cumulative.lastIndex))
                    val x2 = left + graphWidth * ((index + 1).toFloat() / (cumulative.lastIndex))
                    val y1 = top + graphHeight - graphHeight * (a.toFloat() / max)
                    val y2 = top + graphHeight - graphHeight * (b.toFloat() / max)
                    drawLine(
                        color = Color(0xFFD96B27),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchHistory(
    matches: List<MatchEntity>,
    activeId: Long?,
    onOpen: (Long) -> Unit
) {
    SectionCard {
        Text("Match History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (matches.isEmpty()) {
            Text("No matches saved yet.", color = Color(0xFF51606B))
        } else {
            matches.forEach { match ->
                val active = match.id == activeId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(match.id) }
                        .background(if (active) Color(0xFFF3E3CA) else Color.Transparent, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("vs ${match.opponentTeam}", fontWeight = FontWeight.Bold)
                        Text(match.matchDate, color = Color(0xFF51606B), style = MaterialTheme.typography.bodySmall)
                    }
                    if (active) Text("Live", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}
