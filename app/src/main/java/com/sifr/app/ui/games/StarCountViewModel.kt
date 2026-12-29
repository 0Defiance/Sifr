package com.sifr.app.ui.games

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.SifrProgress
import com.sifr.app.data.SifrSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

const val STAR_COUNT_ROUNDS = 5

data class StarCountQuestion(
    val count: Int,
    val options: List<Int>,
)

data class StarCountUiState(
    val questions: List<StarCountQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedValue: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: StarCountQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = selectedValue != null
}

@OptIn(ExperimentalCoroutinesApi::class)
class StarCountViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)
    private var soundEnabled = true
    private var activeProfile = "Lina"
    private var toneGenerator: ToneGenerator? = null

    init {
        viewModelScope.launch {
            settingsStore.settings.collect {
                soundEnabled = it.soundEnabled
                activeProfile = it.activeProfile
            }
        }
    }

    private val _uiState = MutableStateFlow(StarCountUiState(questions = buildQuestions()))
    val uiState: StateFlow<StarCountUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.starCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.count
        _uiState.value = state.copy(
            selectedValue = value,
            score = if (correct) state.score + 1 else state.score,
        )
        playFeedback(correct)
    }

    private fun playFeedback(correct: Boolean) {
        if (!soundEnabled) return
        try {
            val generator = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 70)
                .also { toneGenerator = it }
            generator.startTone(
                if (correct) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK,
                150,
            )
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        }
        toneGenerator = null
        super.onCleared()
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (!state.isAnswered || state.finished) return
        if (state.currentIndex == state.questions.lastIndex) {
            _uiState.value = state.copy(finished = true)
            val score = state.score
            viewModelScope.launch { store.recordStarCount(activeProfile, score) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedValue = null,
            )
        }
    }

    fun restart() {
        _uiState.value = StarCountUiState(questions = buildQuestions())
    }

    private companion object {
        const val MIN_STARS = 1
        const val MAX_STARS = 9

        fun buildQuestions(): List<StarCountQuestion> =
            List(STAR_COUNT_ROUNDS) {
                val count = Random.nextInt(MIN_STARS, MAX_STARS + 1)
                val distractors = (0..MAX_STARS)
                    .filter { it != count }
                    .shuffled()
                    .take(3)
                StarCountQuestion(
                    count = count,
                    options = (distractors + count).shuffled(),
                )
            }
    }
}
