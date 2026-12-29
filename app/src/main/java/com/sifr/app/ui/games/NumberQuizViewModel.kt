package com.sifr.app.ui.games

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.ArabicGender
import com.sifr.app.data.ArabicNumbers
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

const val NUMBER_QUIZ_ROUNDS = 5

private val NUMBER_QUIZ_VALUES = (0..20) + listOf(30, 40, 50, 60, 70, 80, 90, 100)

data class NumberQuizQuestion(
    val value: Int,
    val arabic: String,
    val transliteration: String,
    val options: List<Int>,
)

data class NumberQuizUiState(
    val questions: List<NumberQuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedValue: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: NumberQuizQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = selectedValue != null
}

@OptIn(ExperimentalCoroutinesApi::class)
class NumberQuizViewModel(application: Application) : AndroidViewModel(application) {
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

    private val _uiState = MutableStateFlow(NumberQuizUiState(questions = buildQuestions()))
    val uiState: StateFlow<NumberQuizUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.numberQuiz } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.value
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
            viewModelScope.launch { store.recordNumberQuiz(activeProfile, score) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedValue = null,
            )
        }
    }

    fun restart() {
        _uiState.value = NumberQuizUiState(questions = buildQuestions())
    }

    private companion object {
        fun buildQuestions(): List<NumberQuizQuestion> =
            NUMBER_QUIZ_VALUES.shuffled().take(NUMBER_QUIZ_ROUNDS).map { value ->
                val distractors = NUMBER_QUIZ_VALUES
                    .filter { it != value }
                    .shuffled()
                    .take(3)
                val name = ArabicNumbers.name(value, ArabicGender.MASCULINE)
                NumberQuizQuestion(
                    value = value,
                    arabic = name.arabic,
                    transliteration = name.transliteration,
                    options = (distractors + value).shuffled(),
                )
            }
    }
}
