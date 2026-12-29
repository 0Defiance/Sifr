package com.sifr.app.ui.games

import android.app.Application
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
import kotlin.random.Random

const val NUMBER_QUIZ_ROUNDS = 5

private val NUMBER_QUIZ_MEDIUM_VALUES = (0..20) + listOf(30, 40, 50, 60, 70, 80, 90, 100)

data class NumberQuizQuestion(
    val value: Int,
    val arabic: String,
    val transliteration: String,
    val options: List<Int>,
)

data class NumberQuizUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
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
    private val sound = GameSound()
    private var soundEnabled = true
    private var activeProfile = "Lina"

    init {
        viewModelScope.launch {
            settingsStore.settings.collect {
                soundEnabled = it.soundEnabled
                activeProfile = it.activeProfile
            }
        }
    }

    private val _uiState = MutableStateFlow(NumberQuizUiState())
    val uiState: StateFlow<NumberQuizUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.numberQuiz } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = NumberQuizUiState(
            started = true,
            level = level,
            questions = buildQuestions(level),
        )
    }

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (!state.started || state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.value
        _uiState.value = state.copy(
            selectedValue = value,
            score = if (correct) state.score + 1 else state.score,
        )
        sound.play(correct, soundEnabled)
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
        val state = _uiState.value
        _uiState.value = NumberQuizUiState(
            started = true,
            level = state.level,
            questions = buildQuestions(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private companion object {
        fun buildQuestions(level: GameLevel): List<NumberQuizQuestion> {
            val values = when (level) {
                GameLevel.FACILE -> (0..10).shuffled().take(NUMBER_QUIZ_ROUNDS)
                GameLevel.MOYEN -> NUMBER_QUIZ_MEDIUM_VALUES.shuffled().take(NUMBER_QUIZ_ROUNDS)
                GameLevel.DIFFICILE -> buildList {
                    while (size < NUMBER_QUIZ_ROUNDS) {
                        val value = Random.nextInt(21, 1000)
                        if (value !in this) add(value)
                    }
                }
            }
            return values.map { value ->
                val name = ArabicNumbers.name(value, ArabicGender.MASCULINE)
                NumberQuizQuestion(
                    value = value,
                    arabic = name.arabic,
                    transliteration = name.transliteration,
                    options = buildOptions(value),
                )
            }
        }

        fun buildOptions(value: Int): List<Int> {
            val candidates = mutableSetOf<Int>()
            var offset = 1
            while (candidates.size < 3 && offset <= 20) {
                listOf(value - offset, value + offset)
                    .filter { it >= 0 && it != value }
                    .forEach { candidates.add(it) }
                offset++
            }
            return (candidates.take(3) + value).shuffled()
        }
    }
}
