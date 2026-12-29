package com.sifr.app.ui.games

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sifr.app.R
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.DigitModel
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer
import kotlin.math.abs

enum class GameLevel { FACILE, MOYEN, DIFFICILE }

/** Écrit un nombre dans le modèle de chiffres choisi (avec le signe moins si besoin). */
fun formatDigits(value: Int, digitModel: DigitModel): String {
    if (digitModel == DigitModel.WESTERN) return if (value < 0) "−${-value}" else value.toString()
    val eastern = ArabicNumbers.toEasternDigits(abs(value))
    return if (value < 0) "−$eastern" else eastern
}

fun GameLevel.labelRes(): Int = when (this) {
    GameLevel.FACILE -> R.string.level_easy
    GameLevel.MOYEN -> R.string.level_medium
    GameLevel.DIFFICILE -> R.string.level_hard
}

/** Joue un son court quand la réponse est juste ou fausse. */
class GameSound {
    private var generator: ToneGenerator? = null

    fun play(correct: Boolean, enabled: Boolean) {
        if (!enabled) return
        try {
            val g = generator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 70).also { generator = it }
            g.startTone(
                if (correct) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK,
                150,
            )
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            generator?.release()
        } catch (_: Exception) {
        }
        generator = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = title,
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelPickerScreen(
    title: String,
    description: String,
    onBack: () -> Unit,
    onPick: (GameLevel) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { GameTopBar(title = title, onBack = onBack) },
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = title, style = MaterialTheme.typography.headlineMedium)
                    Text(text = description, style = MaterialTheme.typography.bodyLarge)
                }
            }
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.game_level_prompt),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    GameLevel.entries.forEach { level ->
                        Button(
                            onClick = { onPick(level) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(level.labelRes()))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameProgressHeader(index: Int, total: Int, score: Int, bestScore: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.game_question_format, index + 1, total),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.game_score_format, score, total),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    LinearProgressIndicator(
        progress = { (index + 1).toFloat() / total },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
    )
    Text(
        text = stringResource(R.string.progress_best_score_format, bestScore, total),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun GamePromptCard(content: @Composable ColumnScope.() -> Unit) {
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun NextQuestionButton(isLast: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(
                if (isLast) R.string.game_see_score else R.string.game_next,
            ),
        )
    }
}

@Composable
fun AnswerFeedbackCard(correct: Boolean, text: String) {
    val containerColor = if (correct) SuccessContainer else MaterialTheme.colorScheme.errorContainer
    val contentColor = if (correct) OnSuccessContainer else MaterialTheme.colorScheme.onErrorContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (correct) Icons.Filled.CheckCircle else Icons.Filled.Close,
                contentDescription = null,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
fun GameResultCard(
    score: Int,
    bestScore: Int,
    sessions: Int,
    total: Int,
    onRestart: () -> Unit,
) {
    val messageRes = when {
        score == total -> R.string.game_score_perfect
        score * 10 >= total * 7 -> R.string.game_score_good
        else -> R.string.game_score_retry
    }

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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.game_score_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.game_score_format, score, total),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.progress_best_score_format, bestScore, total),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.progress_sessions_format, sessions),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(text = stringResource(R.string.game_restart))
            }
        }
    }
}
