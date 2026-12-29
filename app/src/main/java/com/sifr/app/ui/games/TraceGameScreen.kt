package com.sifr.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.DigitModel
import com.sifr.app.ui.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraceGameScreen(
    onBack: () -> Unit,
    viewModel: TraceGameViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    var strokes by remember { mutableStateOf(listOf<List<Offset>>()) }
    var current by remember { mutableStateOf(listOf<Offset>()) }

    LaunchedEffect(uiState.attempt) {
        strokes = emptyList()
        current = emptyList()
    }

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_trace_title),
            description = stringResource(R.string.game_trace_description),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_trace_title), onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.finished) {
                GameResultCard(
                    score = uiState.score,
                    bestScore = progress.bestScore,
                    sessions = progress.sessions,
                    total = uiState.digits.size,
                    onRestart = viewModel::restart,
                )
            } else {
                val digit = uiState.currentDigit
                val digitText = if (settings.digitModel == DigitModel.EASTERN) {
                    ArabicNumbers.toEasternDigits(digit)
                } else {
                    digit.toString()
                }
                GameProgressHeader(
                    index = uiState.currentIndex,
                    total = uiState.digits.size,
                    score = uiState.score,
                    bestScore = progress.bestScore,
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.game_trace_prompt, digitText),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    )
                }
                TraceBoard(
                    digitText = digitText,
                    level = uiState.level,
                    attempt = uiState.attempt,
                    strokes = strokes,
                    current = current,
                    onStrokesChange = { strokes = it },
                    onCurrentChange = { current = it },
                )
                when (uiState.result) {
                    TraceResult.PASS -> {
                        AnswerFeedbackCard(
                            correct = true,
                            text = stringResource(R.string.game_trace_correct, digitText),
                        )
                        Button(
                            onClick = viewModel::nextDigit,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.currentIndex == uiState.digits.lastIndex) {
                                        R.string.game_see_score
                                    } else {
                                        R.string.game_next
                                    },
                                ),
                            )
                        }
                    }
                    TraceResult.FAIL -> {
                        AnswerFeedbackCard(
                            correct = false,
                            text = stringResource(R.string.game_trace_wrong),
                        )
                        Button(
                            onClick = viewModel::clear,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.game_trace_clear))
                        }
                    }
                    null -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = viewModel::clear,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = stringResource(R.string.game_trace_clear))
                            }
                            Button(
                                onClick = { viewModel.check(strokes) },
                                enabled = strokes.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = stringResource(R.string.game_trace_check))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TraceBoard(
    digitText: String,
    level: GameLevel,
    attempt: Int,
    strokes: List<List<Offset>>,
    current: List<Offset>,
    onStrokesChange: (List<List<Offset>>) -> Unit,
    onCurrentChange: (List<Offset>) -> Unit,
) {
    val modelAlpha = when (level) {
        GameLevel.FACILE -> 1f
        GameLevel.MOYEN -> 0.35f
        GameLevel.DIFFICILE -> 0.15f
    }
    val ink = MaterialTheme.colorScheme.primary
    val board = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = board),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {}
        Text(
            text = digitText,
            fontSize = 200.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = modelAlpha),
            textAlign = TextAlign.Center,
        )
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(attempt) {
                    detectDragGestures(
                        onDragStart = { position ->
                            onStrokesChange(emptyList())
                            onCurrentChange(
                                listOf(
                                    Offset(
                                        position.x / size.width.coerceAtLeast(1),
                                        position.y / size.height.coerceAtLeast(1),
                                    ),
                                ),
                            )
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val position = change.position
                            val point = Offset(
                                position.x / size.width.coerceAtLeast(1),
                                position.y / size.height.coerceAtLeast(1),
                            )
                            onCurrentChange(current + point)
                        },
                        onDragEnd = {
                            if (current.isNotEmpty()) onStrokesChange(strokes + listOf(current))
                            onCurrentChange(emptyList())
                        },
                        onDragCancel = {
                            if (current.isNotEmpty()) onStrokesChange(strokes + listOf(current))
                            onCurrentChange(emptyList())
                        },
                    )
                },
        ) {
            val width = 16.dp.toPx()
            val allStrokes = strokes + listOfNotNull(current.takeIf { it.isNotEmpty() })
            allStrokes.forEach { points ->
                if (points.size == 1) {
                    drawCircle(
                        color = ink,
                        radius = width / 2f,
                        center = Offset(points[0].x * size.width, points[0].y * size.height),
                    )
                } else {
                    val path = Path()
                    points.forEachIndexed { index, point ->
                        val x = point.x * size.width
                        val y = point.y * size.height
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = ink,
                        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}
