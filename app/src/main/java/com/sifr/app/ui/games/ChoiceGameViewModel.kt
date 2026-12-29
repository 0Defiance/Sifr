package com.sifr.app.ui.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.ArithmeticSign
import com.sifr.app.data.ArithmeticWords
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

const val CHOICE_ROUNDS = 5

enum class ChoiceGameMode { CALC, MISSING }

data class ChoiceQuestion(
    val prompt: String,
    val answer: Int,
    val options: List<Int>,
    /** Mot arabe du signe (plus, moins, fois, divisé par), vide pour les suites. */
    val signWord: String = "",
    val signTransliteration: String = "",
    /** Opération lue en arabe : elle sert à la voix. */
    val arabic: String = "",
    val transliteration: String = "",
    /** Signe de l'operation, pour jouer le son enregistre. */
    val sign: ArithmeticSign? = null,
)

data class ChoiceGameUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val questions: List<ChoiceQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedValue: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: ChoiceQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = selectedValue != null
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChoiceGameViewModel(
    application: Application,
    private val mode: ChoiceGameMode,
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

    private val _uiState = MutableStateFlow(ChoiceGameUiState())
    val uiState: StateFlow<ChoiceGameUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile ->
            store.progress(profile).map { snapshot ->
                if (mode == ChoiceGameMode.CALC) snapshot.calc else snapshot.missing
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = ChoiceGameUiState(
            started = true,
            level = level,
            questions = buildQuestions(level),
        )
    }

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (!state.started || state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.answer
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
            viewModelScope.launch {
                if (mode == ChoiceGameMode.CALC) {
                    store.recordCalc(activeProfile, score)
                } else {
                    store.recordMissing(activeProfile, score)
                }
            }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedValue = null,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = ChoiceGameUiState(
            started = true,
            level = state.level,
            questions = buildQuestions(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private fun buildQuestions(level: GameLevel): List<ChoiceQuestion> =
        List(CHOICE_ROUNDS) {
            if (mode == ChoiceGameMode.CALC) buildCalcQuestion(level) else buildMissingQuestion(level)
        }

    private fun buildCalcQuestion(level: GameLevel): ChoiceQuestion {
        val max = when (level) {
            GameLevel.FACILE -> 10
            GameLevel.MOYEN -> 20
            GameLevel.DIFFICILE -> 100
        }
        val multiplierMax = when (level) {
            GameLevel.FACILE -> 0
            GameLevel.MOYEN -> 5
            GameLevel.DIFFICILE -> 10
        }
        val kinds = if (multiplierMax > 0) 4 else 2
        val kind = Random.nextInt(kinds)
        val (a, sign, b, answer) = when (kind) {
            0 -> {
                val first = Random.nextInt(1, max)
                val second = Random.nextInt(1, max - first + 1)
                CalcOp(first, ArithmeticSign.PLUS, second, first + second)
            }
            1 -> {
                val first = Random.nextInt(3, max + 1)
                val second = Random.nextInt(1, first)
                CalcOp(first, ArithmeticSign.MINUS, second, first - second)
            }
            2 -> {
                val first = Random.nextInt(2, multiplierMax + 1)
                val second = Random.nextInt(2, 11)
                CalcOp(first, ArithmeticSign.TIMES, second, first * second)
            }
            else -> {
                val second = Random.nextInt(2, multiplierMax + 1)
                val quotient = Random.nextInt(2, 11)
                CalcOp(second * quotient, ArithmeticSign.DIVIDE, second, quotient)
            }
        }
        val range = when (level) {
            GameLevel.FACILE -> 0..20
            GameLevel.MOYEN -> 0..40
            GameLevel.DIFFICILE -> 0..120
        }
        val spoken = ArithmeticWords.read(a, sign, b)
        return ChoiceQuestion(
            prompt = "$a ${sign.symbol} $b = ?",
            answer = answer,
            options = buildOptions(answer, range),
            sign = sign,
            signWord = sign.arabic,
            signTransliteration = sign.transliteration,
            arabic = spoken.arabic,
            transliteration = spoken.transliteration,
        )
    }

    private data class CalcOp(
        val a: Int,
        val sign: ArithmeticSign,
        val b: Int,
        val answer: Int,
    )

    private fun buildMissingQuestion(level: GameLevel): ChoiceQuestion {
        val maxStart = when (level) {
            GameLevel.FACILE -> 5
            GameLevel.MOYEN -> 10
            GameLevel.DIFFICILE -> 40
        }
        val maxStep = when (level) {
            GameLevel.FACILE -> 2
            GameLevel.MOYEN -> 5
            GameLevel.DIFFICILE -> 12
        }
        val start = Random.nextInt(1, maxStart + 1)
        val step = Random.nextInt(1, maxStep + 1)
        val values = MutableList(4) { index -> start + index * step }
        val missingIndex = Random.nextInt(1, 4)
        val answer = values[missingIndex]
        values[missingIndex] = -1
        val prompt = values.joinToString(", ") { if (it < 0) "?" else it.toString() }
        val range = when (level) {
            GameLevel.FACILE -> 0..20
            GameLevel.MOYEN -> 0..60
            GameLevel.DIFFICILE -> 0..200
        }
        return ChoiceQuestion(prompt = prompt, answer = answer, options = buildOptions(answer, range))
    }

    private fun buildOptions(answer: Int, range: IntRange): List<Int> {
        val candidates = mutableSetOf(answer)
        var attempt = 0
        while (candidates.size < 4 && attempt < 50) {
            val offset = Random.nextInt(-5, 6).takeIf { it != 0 }
                ?: (if (Random.nextBoolean()) 1 else -1)
            val candidate = answer + offset
            if (candidate in range && candidate >= 0) candidates.add(candidate)
            attempt++
        }
        var extra = answer + 1
        while (candidates.size < 4) {
            if (extra in range) candidates.add(extra)
            extra++
        }
        return candidates.shuffled()
    }
}
