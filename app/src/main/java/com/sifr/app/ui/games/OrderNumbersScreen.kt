package com.sifr.app.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderNumbersScreen(
    onBack: () -> Unit,
    viewModel: OrderNumbersViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_order_title),
            description = stringResource(R.string.game_order_prompt),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_order_title), onBack = onBack) },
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
                    total = uiState.rounds.size,
                    onRestart = viewModel::restart,
                )
            } else {
                GameProgressHeader(
                    index = uiState.currentIndex,
                    total = uiState.rounds.size,
                    score = uiState.score,
                    bestScore = progress.bestScore,
                )
                GamePromptCard {
                    Text(
                        text = stringResource(R.string.game_order_prompt),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (uiState.picked.isEmpty()) {
                            "—"
                        } else {
                            uiState.picked.joinToString(" → ")
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.currentRound.numbers.chunked(2).forEach { rowNumbers ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowNumbers.forEach { number ->
                                val picked = number in uiState.picked
                                Button(
                                    onClick = { viewModel.tap(number) },
                                    enabled = !picked && !uiState.roundComplete,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp),
                                ) {
                                    Text(
                                        text = number.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                    )
                                }
                            }
                        }
                    }
                }
                if (uiState.wrongTap) {
                    AnswerFeedbackCard(
                        correct = false,
                        text = stringResource(R.string.game_order_wrong),
                    )
                }
                if (uiState.roundComplete) {
                    AnswerFeedbackCard(
                        correct = true,
                        text = stringResource(R.string.game_order_round_done),
                    )
                    NextQuestionButton(
                        isLast = uiState.currentIndex == uiState.rounds.lastIndex,
                        onClick = viewModel::nextRound,
                    )
                }
            }
        }
    }
}
