package com.sifr.app.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R

const val STAR_COUNT_GAME_ROUTE = "jeu_compter"
const val NUMBER_QUIZ_GAME_ROUTE = "jeu_reconnaitre"
const val CALC_GAME_ROUTE = "jeu_calcul"
const val MISSING_GAME_ROUTE = "jeu_manque"
const val ORDER_GAME_ROUTE = "jeu_ranger"
const val MATCH_GAME_ROUTE = "jeu_associer"
const val TRACE_GAME_ROUTE = "jeu_tracer"
const val LISTEN_CHOOSE_GAME_ROUTE = "jeu_ecouter_choisir"
const val LISTEN_WRITE_GAME_ROUTE = "jeu_ecouter_ecrire"
const val DAILY_GAME_ROUTE = "jeu_quotidien"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    onBack: () -> Unit,
    onStarCountClick: () -> Unit,
    onNumberQuizClick: () -> Unit,
    onCalcClick: () -> Unit,
    onMissingClick: () -> Unit,
    onOrderClick: () -> Unit,
    onMatchClick: () -> Unit,
    onTraceClick: () -> Unit,
    onListenChooseClick: () -> Unit,
    onListenWriteClick: () -> Unit,
    onDailyClick: () -> Unit,
    viewModel: GamesViewModel = viewModel(),
) {
    val progress by viewModel.progress.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.section_games),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .padding(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.game_star_count_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Text(
                        text = stringResource(R.string.game_star_count_description),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (progress.sessions > 0) {
                        Text(
                            text = stringResource(
                                R.string.progress_best_score_format,
                                progress.bestScore,
                                STAR_COUNT_ROUNDS,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Button(
                        onClick = onStarCountClick,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.game_play))
                    }
                }
            }
            GameCard(
                title = stringResource(R.string.game_number_quiz_title),
                description = stringResource(R.string.game_number_quiz_description),
                onPlay = onNumberQuizClick,
            )
            GameCard(
                title = stringResource(R.string.game_calc_title),
                description = stringResource(R.string.game_calc_description),
                onPlay = onCalcClick,
            )
            GameCard(
                title = stringResource(R.string.game_missing_title),
                description = stringResource(R.string.game_missing_description),
                onPlay = onMissingClick,
            )
            GameCard(
                title = stringResource(R.string.game_order_title),
                description = stringResource(R.string.game_order_description),
                onPlay = onOrderClick,
            )
            GameCard(
                title = stringResource(R.string.game_match_title),
                description = stringResource(R.string.game_match_description),
                onPlay = onMatchClick,
            )
            GameCard(
                title = stringResource(R.string.game_trace_title),
                description = stringResource(R.string.game_trace_description),
                onPlay = onTraceClick,
            )
            GameCard(
                title = stringResource(R.string.game_listen_choose_title),
                description = stringResource(R.string.game_listen_choose_description),
                onPlay = onListenChooseClick,
            )
            GameCard(
                title = stringResource(R.string.game_listen_write_title),
                description = stringResource(R.string.game_listen_write_description),
                onPlay = onListenWriteClick,
            )
            GameCard(
                title = stringResource(R.string.game_daily_title),
                description = stringResource(R.string.game_daily_description),
                onPlay = onDailyClick,
            )
        }
    }
}

@Composable
private fun GameCard(
    title: String,
    description: String,
    onPlay: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.game_play))
            }
        }
    }
}
