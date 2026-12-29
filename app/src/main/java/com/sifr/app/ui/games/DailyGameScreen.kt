package com.sifr.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.DigitModel
import com.sifr.app.ui.audio.rememberSifrSpeaker
import com.sifr.app.ui.settings.SettingsViewModel
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer
import kotlin.math.cos
import kotlin.math.sin

private val COIN_FILL = Color(0xFFF2C14E)
private val COIN_EDGE = Color(0xFFB8860B)
private val COIN_TEXT = Color(0xFF3E2C00)

private fun optionLabel(option: DailyOption, digitModel: DigitModel): String = when {
    option.number == null -> option.text
    option.unit == "°" -> formatDigits(option.number, digitModel) + "°"
    else -> formatDigits(option.number, digitModel) + " " + option.unit
}

private fun promptRes(kind: DailyKind): Int = when (kind) {
    DailyKind.CLOCK -> R.string.game_daily_prompt_clock
    DailyKind.DATE -> R.string.game_daily_prompt_date
    DailyKind.MONEY -> R.string.game_daily_prompt_money
    DailyKind.TEMPERATURE -> R.string.game_daily_prompt_temperature
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyGameScreen(
    onBack: () -> Unit,
    viewModel: DailyGameViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val speaker = rememberSifrSpeaker(settings.voiceEnabled, settings.speechRate)

    LaunchedEffect(uiState.currentIndex, uiState.isAnswered, uiState.finished) {
        if (!uiState.started || uiState.finished || !uiState.isAnswered) return@LaunchedEffect
        val question = uiState.currentQuestion
        val option = question.options.getOrNull(question.answerIndex)
        if (option != null) speaker.playOrSpeak(null, option.spoken)
    }

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_daily_title),
            description = stringResource(R.string.game_daily_description),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_daily_title), onBack = onBack) },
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
                    total = uiState.questions.size,
                    onRestart = viewModel::restart,
                )
            } else {
                val question = uiState.currentQuestion
                GameProgressHeader(
                    index = uiState.currentIndex,
                    total = uiState.questions.size,
                    score = uiState.score,
                    bestScore = progress.bestScore,
                )
                GamePromptCard {
                    Text(
                        text = stringResource(promptRes(question.kind)),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    when (question.kind) {
                        DailyKind.CLOCK -> AnalogClock(hour = question.hour, minute = question.minute)
                        DailyKind.DATE -> Text(
                            text = formatDigits(question.day, settings.digitModel) +
                                " / " + formatDigits(question.month, settings.digitModel),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                        )
                        DailyKind.MONEY -> CoinRow(coins = question.coins, digitModel = settings.digitModel)
                        DailyKind.TEMPERATURE -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = question.arabic,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            if (settings.showTransliteration) {
                                Text(
                                    text = question.transliteration,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowOptions.forEachIndexed { columnIndex, option ->
                                DailyOptionCard(
                                    option = option,
                                    index = rowIndex * 2 + columnIndex,
                                    question = question,
                                    state = uiState,
                                    digitModel = settings.digitModel,
                                    onSelect = viewModel::selectAnswer,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowOptions.size < 2) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (uiState.isAnswered) {
                    val answerLabel = optionLabel(
                        question.options[question.answerIndex],
                        settings.digitModel,
                    )
                    AnswerFeedbackCard(
                        correct = uiState.isCorrect,
                        text = stringResource(
                            if (uiState.isCorrect) R.string.game_daily_correct else R.string.game_daily_wrong,
                            answerLabel,
                        ),
                    )
                    NextQuestionButton(
                        isLast = uiState.currentIndex == uiState.questions.lastIndex,
                        onClick = viewModel::nextQuestion,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalogClock(hour: Int, minute: Int) {
    val faceColor = MaterialTheme.colorScheme.surface
    val inkColor = MaterialTheme.colorScheme.onSurface
    val handColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(200.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        fun point(degrees: Double, distance: Float) = Offset(
            center.x + cos(Math.toRadians(degrees - 90)).toFloat() * distance,
            center.y + sin(Math.toRadians(degrees - 90)).toFloat() * distance,
        )
        drawCircle(color = faceColor, radius = radius, center = center)
        drawCircle(
            color = inkColor,
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.05f),
        )
        for (tick in 0 until 12) {
            drawLine(
                color = inkColor,
                start = point(tick * 30.0, radius * 0.86f),
                end = point(tick * 30.0, radius * 0.95f),
                strokeWidth = radius * 0.04f,
                cap = StrokeCap.Round,
            )
        }
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = inkColor.toArgb()
                textSize = radius * 0.2f
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            for (number in 1..12) {
                val position = point(number * 30.0, radius * 0.68f)
                drawText(number.toString(), position.x, position.y - (paint.descent() + paint.ascent()) / 2f, paint)
            }
        }
        drawLine(
            color = handColor,
            start = center,
            end = point((hour % 12) * 30 + minute * 0.5, radius * 0.48f),
            strokeWidth = radius * 0.09f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = handColor,
            start = center,
            end = point(minute * 6.0, radius * 0.72f),
            strokeWidth = radius * 0.055f,
            cap = StrokeCap.Round,
        )
        drawCircle(color = handColor, radius = radius * 0.07f, center = center)
    }
}

@Composable
private fun CoinRow(coins: List<Int>, digitModel: DigitModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        coins.forEach { coin ->
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = COIN_FILL, radius = size.minDimension / 2f)
                    drawCircle(
                        color = COIN_EDGE,
                        radius = size.minDimension / 2f,
                        style = Stroke(width = size.minDimension * 0.07f),
                    )
                }
                Text(
                    text = formatDigits(coin, digitModel),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = COIN_TEXT,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyOptionCard(
    option: DailyOption,
    index: Int,
    question: DailyQuestion,
    state: DailyUiState,
    digitModel: DigitModel,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCorrectOption = index == question.answerIndex
    val isSelected = index == state.selectedIndex
    val containerColor = when {
        !state.isAnswered -> MaterialTheme.colorScheme.surface
        isCorrectOption -> SuccessContainer
        isSelected -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        !state.isAnswered -> MaterialTheme.colorScheme.onSurface
        isCorrectOption -> OnSuccessContainer
        isSelected -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    }

    Card(
        onClick = { onSelect(index) },
        enabled = !state.isAnswered,
        modifier = modifier.heightIn(min = 76.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = optionLabel(option, digitModel),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}
