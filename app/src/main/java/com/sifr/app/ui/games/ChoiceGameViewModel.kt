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

const val CHOICE_ROUNDS = 5

enum class ChoiceGameMode { CALC, MISSING }

data class ChoiceQuestion(
    val prompt: String,
    val answer: Int,
    val options: List<Int>,
)

data class ChoiceGameUiState(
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

    private val _uiState = MutableStateFlow(ChoiceGameUiState(questions = buildQuestions()))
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

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.answer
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
        _uiState.value = ChoiceGameUiState(questions = buildQuestions())
    }

    private fun buildQuestions(): List<ChoiceQuestion> =
        List(CHOICE_ROUNDS) {
            if (mode == ChoiceGameMode.CALC) buildCalcQuestion() else buildMissingQuestion()
        }

    private fun buildCalcQuestion(): ChoiceQuestion {
        val kind = Random.nextInt(3)
        val (prompt, answer) = when (kind) {
            0 -> {
                val a = Random.nextInt(1, 15)
                val b = Random.nextInt(1, 16 - a)
                "$a + $b = ?" to a + b
            }
            1 -> {
                val a = Random.nextInt(3, 21)
                val b = Random.nextInt(1, a)
                "$a − $b = ?" to a - b
            }
            else -> {
                val a = Random.nextInt(2, 10)
                val b = Random.nextInt(2, 10)
                "$a × $b = ?" to a * b
            }
        }
        val options = buildOptions(answer, 0..99)
        return ChoiceQuestion(prompt = prompt, answer = answer, options = options)
    }

    private fun buildMissingQuestion(): ChoiceQuestion {
        val start = Random.nextInt(1, 11)
        val step = Random.nextInt(1, 6)
        val values = MutableList(4) { index -> start + index * step }
        val missingIndex = Random.nextInt(1, 4)
        val answer = values[missingIndex]
        values[missingIndex] = -1
        val prompt = values.joinToString(", ") { if (it < 0) "?" else it.toString() }
        val options = buildOptions(answer, 0..60)
        return ChoiceQuestion(prompt = prompt, answer = answer, options = options)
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
