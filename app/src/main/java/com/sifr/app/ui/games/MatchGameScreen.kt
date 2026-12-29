package com.sifr.app.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchGameScreen(
    onBack: () -> Unit,
    viewModel: MatchGameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()

    if (!uiState.started) {
        LevelPickerScreen(
            title = stringResource(R.string.game_match_title),
            description = stringResource(R.string.game_match_description),
            onBack = onBack,
            onPick = viewModel::start,
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = stringResource(R.string.game_match_title), onBack = onBack) },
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
                val total = uiState.rounds.size
                GameProgressHeader(
                    index = uiState.currentIndex,
                    total = total,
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
                        text = stringResource(R.string.game_match_prompt),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.currentRound.cards.chunked(2).forEach { rowCards ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowCards.forEach { card ->
                                MatchCardView(
                                    card = card,
                                    state = uiState,
                                    onClick = { viewModel.tap(card.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                if (uiState.roundComplete) {
                    AnswerFeedbackCard(
                        correct = true,
                        text = stringResource(R.string.game_match_round_done),
                    )
                    Button(
                        onClick = viewModel::nextRound,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(
                                if (uiState.currentIndex == uiState.rounds.lastIndex) {
                                    R.string.game_see_score
                                } else {
                                    R.string.game_next
                                },
                            ),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchCardView(
    card: MatchCard,
    state: MatchUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val matched = card.pairId in state.matched
    val wrong = card.id in state.wrongIds
    val selected = card.id == state.selectedId
    val containerColor = when {
        matched -> SuccessContainer
        wrong -> MaterialTheme.colorScheme.errorContainer
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        matched -> OnSuccessContainer
        wrong -> MaterialTheme.colorScheme.onErrorContainer
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        onClick = onClick,
        enabled = !matched && !state.roundComplete,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor.copy(alpha = 0.7f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = card.text,
                style = if (card.arabic) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}
