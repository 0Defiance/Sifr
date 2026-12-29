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

const val LISTEN_ROUNDS = 5

enum class ListenMode { CHOOSE, WRITE }

data class ListenQuestion(
    val value: Int,
    val arabic: String,
    val transliteration: String,
    val options: List<Int>,
)

data class ListenUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val questions: List<ListenQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedValue: Int? = null,
    val input: String = "",
    val answerCorrect: Boolean? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: ListenQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = answerCorrect != null

    val expectedDigits: Int
        get() = currentQuestion.value.toString().length

    val canValidate: Boolean
        get() = input.isNotEmpty() && input.length == expectedDigits
}

@OptIn(ExperimentalCoroutinesApi::class)
class ListenGameViewModel(
    application: Application,
    private val mode: ListenMode,
) : AndroidViewModel(application) {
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

    private val _uiState = MutableStateFlow(ListenUiState())
    val uiState: StateFlow<ListenUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile ->
            store.progress(profile).map { snapshot ->
                if (mode == ListenMode.CHOOSE) snapshot.listenChoose else snapshot.listenWrite
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = ListenUiState(
            started = true,
            level = level,
            questions = buildQuestions(level),
        )
    }

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (mode != ListenMode.CHOOSE || !state.started || state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.value
        _uiState.value = state.copy(
            selectedValue = value,
            answerCorrect = correct,
            score = if (correct) state.score + 1 else state.score,
        )
        sound.play(correct, soundEnabled)
    }

    fun appendDigit(digit: String) {
        val state = _uiState.value
        if (mode != ListenMode.WRITE || !state.started || state.isAnswered || state.finished) return
        if (state.input.length >= state.expectedDigits) return
        _uiState.value = state.copy(input = state.input + digit)
    }

    fun backspace() {
        val state = _uiState.value
        if (mode != ListenMode.WRITE || !state.started || state.isAnswered || state.finished) return
        if (state.input.isEmpty()) return
        _uiState.value = state.copy(input = state.input.dropLast(1))
    }

    fun validate() {
        val state = _uiState.value
        if (mode != ListenMode.WRITE || !state.started || state.isAnswered || state.finished) return
        if (!state.canValidate) return
        val correct = state.input.toIntOrNull() == state.currentQuestion.value
        _uiState.value = state.copy(
            answerCorrect = correct,
            score = if (correct) state.score + 1 else state.score,
        )
        sound.play(correct, soundEnabled)
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (!state.started || !state.isAnswered || state.finished) return
        if (state.currentIndex == state.questions.lastIndex) {
            _uiState.value = state.copy(finished = true)
            val score = state.score
            viewModelScope.launch {
                if (mode == ListenMode.CHOOSE) {
                    store.recordListenChoose(activeProfile, score)
                } else {
                    store.recordListenWrite(activeProfile, score)
                }
            }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedValue = null,
                input = "",
                answerCorrect = null,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = ListenUiState(
            started = true,
            level = state.level,
            questions = buildQuestions(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private fun buildQuestions(level: GameLevel): List<ListenQuestion> {
        val range = when (level) {
            GameLevel.FACILE -> 0..9
            GameLevel.MOYEN -> 0..20
            GameLevel.DIFFICILE -> 0..99
        }
        val values = mutableSetOf<Int>()
        while (values.size < LISTEN_ROUNDS) values.add(Random.nextInt(range.first, range.last + 1))
        return values.map { value ->
            val name = ArabicNumbers.name(value, ArabicGender.MASCULINE)
            val options = buildOptions(value, if (mode == ListenMode.CHOOSE) range else 0..99)
            ListenQuestion(
                value = value,
                arabic = name.arabic,
                transliteration = name.transliteration,
                options = options,
            )
        }
    }

    private fun buildOptions(answer: Int, range: IntRange): List<Int> {
        val options = mutableSetOf(answer)
        var attempt = 0
        while (options.size < 4 && attempt < 100) {
            attempt++
            val spread = if (range.last > 20) 12 else 5
            val candidate = answer + Random.nextInt(-spread, spread + 1)
            if (candidate in range && candidate != answer) options.add(candidate)
        }
        var extra = range.first
        while (options.size < 4) {
            options.add(extra)
            extra++
        }
        return options.shuffled()
    }
}
