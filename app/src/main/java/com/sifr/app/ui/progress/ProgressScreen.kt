package com.sifr.app.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.ui.games.CHOICE_ROUNDS
import com.sifr.app.ui.games.DAILY_ROUNDS
import com.sifr.app.ui.games.LISTEN_ROUNDS
import com.sifr.app.ui.games.MATCH_ROUNDS
import com.sifr.app.ui.games.NUMBER_QUIZ_ROUNDS
import com.sifr.app.ui.games.ORDER_ROUNDS
import com.sifr.app.ui.games.STAR_COUNT_ROUNDS
import com.sifr.app.ui.games.TRACE_ROUNDS
import com.sifr.app.ui.lessons.digitLessons
import com.sifr.app.ui.recitation.RECITATION_SESSION_SIZE

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    onBack: () -> Unit,
    viewModel: ProgressViewModel = viewModel(),
) {
    val progress by viewModel.progress.collectAsState()
    val revisionTotal = digitLessons.size
    val recitationTotal = RECITATION_SESSION_SIZE
    val gameTotal = STAR_COUNT_ROUNDS

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.section_progress),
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
            Text(
                text = stringResource(R.string.progress_intro),
                style = MaterialTheme.typography.bodyLarge,
            )
            ProgressCard(
                title = stringResource(R.string.section_revision),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.revision.bestScore,
                    revisionTotal,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.revision.lastScore,
                    revisionTotal,
                ),
                sessionsText = stringResource(
                    R.string.progress_quiz_sessions_format,
                    progress.revision.sessions,
                ),
                fraction = progress.revision.bestScore.toFloat() / revisionTotal,
                hasSession = progress.revision.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.section_recitation),
                bestText = stringResource(
                    R.string.progress_best_note_format,
                    progress.recitation.bestScore,
                    recitationTotal,
                ),
                lastText = stringResource(
                    R.string.progress_last_note_format,
                    progress.recitation.lastScore,
                    recitationTotal,
                ),
                sessionsText = stringResource(
                    R.string.progress_recitation_sessions_format,
                    progress.recitation.sessions,
                ),
                fraction = progress.recitation.bestScore.toFloat() / recitationTotal,
                hasSession = progress.recitation.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_star_count_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.starCount.bestScore,
                    gameTotal,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.starCount.lastScore,
                    gameTotal,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.starCount.sessions,
                ),
                fraction = progress.starCount.bestScore.toFloat() / gameTotal,
                hasSession = progress.starCount.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_number_quiz_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.numberQuiz.bestScore,
                    NUMBER_QUIZ_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.numberQuiz.lastScore,
                    NUMBER_QUIZ_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.numberQuiz.sessions,
                ),
                fraction = progress.numberQuiz.bestScore.toFloat() / NUMBER_QUIZ_ROUNDS,
                hasSession = progress.numberQuiz.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_calc_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.calc.bestScore,
                    CHOICE_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.calc.lastScore,
                    CHOICE_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.calc.sessions,
                ),
                fraction = progress.calc.bestScore.toFloat() / CHOICE_ROUNDS,
                hasSession = progress.calc.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_missing_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.missing.bestScore,
                    CHOICE_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.missing.lastScore,
                    CHOICE_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.missing.sessions,
                ),
                fraction = progress.missing.bestScore.toFloat() / CHOICE_ROUNDS,
                hasSession = progress.missing.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_order_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.order.bestScore,
                    ORDER_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.order.lastScore,
                    ORDER_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.order.sessions,
                ),
                fraction = progress.order.bestScore.toFloat() / ORDER_ROUNDS,
                hasSession = progress.order.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_match_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.match.bestScore,
                    MATCH_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.match.lastScore,
                    MATCH_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.match.sessions,
                ),
                fraction = progress.match.bestScore.toFloat() / MATCH_ROUNDS,
                hasSession = progress.match.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_trace_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.trace.bestScore,
                    TRACE_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.trace.lastScore,
                    TRACE_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.trace.sessions,
                ),
                fraction = progress.trace.bestScore.toFloat() / TRACE_ROUNDS,
                hasSession = progress.trace.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_listen_choose_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.listenChoose.bestScore,
                    LISTEN_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.listenChoose.lastScore,
                    LISTEN_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.listenChoose.sessions,
                ),
                fraction = progress.listenChoose.bestScore.toFloat() / LISTEN_ROUNDS,
                hasSession = progress.listenChoose.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_listen_write_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.listenWrite.bestScore,
                    LISTEN_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.listenWrite.lastScore,
                    LISTEN_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.listenWrite.sessions,
                ),
                fraction = progress.listenWrite.bestScore.toFloat() / LISTEN_ROUNDS,
                hasSession = progress.listenWrite.sessions > 0,
            )
            ProgressCard(
                title = stringResource(R.string.game_daily_title),
                bestText = stringResource(
                    R.string.progress_best_score_format,
                    progress.daily.bestScore,
                    DAILY_ROUNDS,
                ),
                lastText = stringResource(
                    R.string.progress_last_score_format,
                    progress.daily.lastScore,
                    DAILY_ROUNDS,
                ),
                sessionsText = stringResource(
                    R.string.progress_sessions_format,
                    progress.daily.sessions,
                ),
                fraction = progress.daily.bestScore.toFloat() / DAILY_ROUNDS,
                hasSession = progress.daily.sessions > 0,
            )
        }
    }
}

@Composable
private fun ProgressCard(
    title: String,
    bestText: String,
    lastText: String,
    sessionsText: String,
    fraction: Float,
    hasSession: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            if (!hasSession) {
                Text(
                    text = stringResource(R.string.progress_no_session),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = bestText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                LinearProgressIndicator(
                    progress = { fraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                )
                Text(
                    text = lastText,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = sessionsText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
