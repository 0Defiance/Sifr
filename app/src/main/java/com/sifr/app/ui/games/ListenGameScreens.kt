package com.sifr.app.ui.games

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.DigitModel
import com.sifr.app.data.SifrAudio
import com.sifr.app.ui.audio.SifrSpeaker
import com.sifr.app.ui.audio.SpeakerState
import com.sifr.app.ui.audio.rememberSifrSpeaker
import com.sifr.app.ui.settings.SettingsViewModel
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer

private val WRITE_KEYS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "back", "0")

private fun formatBoth(value: Int, digitModel: DigitModel): String {
    val western = value.toString()
    val eastern = ArabicNumbers.toEasternDigits(value)
    return if (digitModel == DigitModel.EASTERN) "$eastern ($western)" else "$western ($eastern)"
}

@Composable
private fun rememberListenViewModel(mode: ListenMode): ListenGameViewModel {
    val context = LocalContext.current
    return viewModel(
        key = "listen_${mode.name}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ListenGameViewModel(context.applicationContext as Application, mode) as T
        },
    )
}

/** Lit le nombre de la question dès qu'elle apparaît, quand la voix est prête. */
@Composable
private fun ListenAutoPlay(uiState: ListenUiState, speaker: SifrSpeaker) {
    var lastAutoPlayed by remember(uiState.questions) { mutableStateOf(-1) }
    LaunchedEffect(uiState.started, uiState.currentIndex, uiState.finished, speaker.state) {
        if (!uiState.started || uiState.finished || uiState.isAnswered) return@LaunchedEffect
        val question = uiState.currentQuestion
        val clip = SifrAudio.digit(question.value)
        if (clip == null && speaker.state != SpeakerState.Ready) return@LaunchedEffect
        if (lastAutoPlayed == uiState.currentIndex) return@LaunchedEffect
        lastAutoPlayed = uiState.currentIndex
        speaker.playOrSpeak(clip, question.arabic)
    }
}

@Composable
private fun ListenPromptCard(promptRes: Int, onRepeat: () -> Unit) {
    GamePromptCard {
        Text(
            text = stringResource(promptRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onRepeat) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.game_listen_repeat))
        }
    }
}

@Composable
private fun ListenFeedback(
    uiState: ListenUiState,
    question: ListenQuestion,
    digitModel: DigitModel,
    onNext: () -> Unit,
) {
    val correct = uiState.answerCorrect == true
    AnswerFeedbackCard(
        correct = correct,
        text = stringResource(
            if (correct) R.string.game_listen_correct else R.string.game_listen_wrong,
            formatBoth(question.value, digitModel),
        ),
    )
    NextQuestionButton(
        isLast = uiState.currentIndex == uiState.questions.lastIndex,
        onClick = onNext,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListenChooseScreen(
    onBack: () -> Unit,
    viewModel: ListenGameViewModel = rememberListenViewModel(ListenMode.CHOOSE),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val speaker = rememberSifrSpeaker(settings.voiceEnabled, settings.speechRate)

    ListenAutoPlay(uiState = uiState, speaker = speaker)

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_listen_choose_title),
            description = stringResource(R.string.game_listen_choose_description),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_listen_choose_title), onBack = onBack) },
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
                ListenPromptCard(
                    promptRes = R.string.game_listen_choose_prompt,
                    onRepeat = { speaker.playOrSpeak(SifrAudio.digit(question.value), question.arabic) },
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.chunked(2).forEach { rowOptions ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowOptions.forEach { option ->
                                ListenOptionCard(
                                    option = option,
                                    question = question,
                                    state = uiState,
                                    digitModel = settings.digitModel,
                                    onSelect = viewModel::selectAnswer,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                if (uiState.isAnswered) {
                    ListenFeedback(
                        uiState = uiState,
                        question = question,
                        digitModel = settings.digitModel,
                        onNext = viewModel::nextQuestion,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListenOptionCard(
    option: Int,
    question: ListenQuestion,
    state: ListenUiState,
    digitModel: DigitModel,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCorrectOption = option == question.value
    val isSelected = option == state.selectedValue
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
    val otherModel = if (digitModel == DigitModel.EASTERN) DigitModel.WESTERN else DigitModel.EASTERN

    Card(
        onClick = { onSelect(option) },
        enabled = !state.isAnswered,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = formatDigits(option, digitModel),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = formatDigits(option, otherModel),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListenWriteScreen(
    onBack: () -> Unit,
    viewModel: ListenGameViewModel = rememberListenViewModel(ListenMode.WRITE),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val speaker = rememberSifrSpeaker(settings.voiceEnabled, settings.speechRate)

    ListenAutoPlay(uiState = uiState, speaker = speaker)

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_listen_write_title),
            description = stringResource(R.string.game_listen_write_description),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_listen_write_title), onBack = onBack) },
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
                ListenPromptCard(
                    promptRes = R.string.game_listen_write_prompt,
                    onRepeat = { speaker.playOrSpeak(SifrAudio.digit(question.value), question.arabic) },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (index in 0 until uiState.expectedDigits) {
                        if (index > 0) Spacer(modifier = Modifier.width(10.dp))
                        AnswerSlot(
                            digit = uiState.input.getOrNull(index)?.toString(),
                            digitModel = settings.digitModel,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WRITE_KEYS.chunked(3).forEach { rowKeys ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowKeys.forEach { key ->
                                if (key == "back") {
                                    OutlinedButton(
                                        onClick = viewModel::backspace,
                                        enabled = !uiState.isAnswered,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp),
                                    ) {
                                        Text(text = "⌫", style = MaterialTheme.typography.titleLarge)
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.appendDigit(key) },
                                        enabled = !uiState.isAnswered,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp),
                                    ) {
                                        Text(
                                            text = formatDigits(key.toInt(), settings.digitModel),
                                            style = MaterialTheme.typography.titleLarge,
                                        )
                                    }
                                }
                            }
                            if (rowKeys.size < 3) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (uiState.isAnswered) {
                    ListenFeedback(
                        uiState = uiState,
                        question = question,
                        digitModel = settings.digitModel,
                        onNext = viewModel::nextQuestion,
                    )
                } else {
                    Button(
                        onClick = viewModel::validate,
                        enabled = uiState.canValidate,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.game_listen_write_validate))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerSlot(
    digit: String?,
    digitModel: DigitModel,
) {
    Card(
        modifier = Modifier
            .width(56.dp)
            .height(64.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = digit?.let { formatDigits(it.toInt(), digitModel) }.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
