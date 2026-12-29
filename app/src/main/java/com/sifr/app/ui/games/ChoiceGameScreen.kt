package com.sifr.app.ui.games

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.sifr.app.data.SifrAudio
import com.sifr.app.ui.audio.rememberSifrSpeaker
import com.sifr.app.ui.settings.SettingsViewModel
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceGameScreen(
    mode: ChoiceGameMode,
    onBack: () -> Unit,
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val viewModel: ChoiceGameViewModel = viewModel(
        key = "choice_${mode.name}",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ChoiceGameViewModel(context.applicationContext as Application, mode) as T
        },
    )
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val speaker = rememberSifrSpeaker(settings.voiceEnabled, settings.speechRate)
    val titleRes = if (mode == ChoiceGameMode.CALC) {
        R.string.game_calc_title
    } else {
        R.string.game_missing_title
    }
    val promptRes = if (mode == ChoiceGameMode.CALC) {
        R.string.game_calc_prompt
    } else {
        R.string.game_missing_prompt
    }

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(titleRes),
            description = stringResource(promptRes),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(titleRes), onBack = onBack) },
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
                        text = stringResource(promptRes),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    if (question.signWord.isNotEmpty()) {
                        Text(
                            text = "${question.signWord}  ·  ${question.signTransliteration}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = question.transliteration,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (speaker.canPlay(question.sign?.let { SifrAudio.sign(it) })) {
                            OutlinedButton(
                                onClick = { speaker.playOrSpeak(question.sign?.let { SifrAudio.sign(it) }, question.arabic) },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = stringResource(R.string.game_calc_listen))
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.chunked(2).forEach { rowOptions ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowOptions.forEach { option ->
                                ChoiceOptionCard(
                                    option = option,
                                    question = question,
                                    state = uiState,
                                    onSelect = viewModel::selectAnswer,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                if (uiState.isAnswered) {
                    val correct = uiState.selectedValue == question.answer
                    AnswerFeedbackCard(
                        correct = correct,
                        text = stringResource(
                            if (correct) R.string.game_choice_correct else R.string.game_choice_wrong,
                            question.answer,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceOptionCard(
    option: Int,
    question: ChoiceQuestion,
    state: ChoiceGameUiState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCorrectOption = option == question.answer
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
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = option.toString(),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}
