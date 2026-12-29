package com.sifr.app.ui.games

import android.app.Application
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
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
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

    private val _uiState = MutableStateFlow(StarCountUiState())
    val uiState: StateFlow<StarCountUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.starCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = StarCountUiState(
            started = true,
            level = level,
            questions = buildQuestions(level),
        )
    }

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (!state.started || state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.count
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
            viewModelScope.launch { store.recordStarCount(activeProfile, score) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedValue = null,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = StarCountUiState(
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
        fun buildQuestions(level: GameLevel): List<StarCountQuestion> =
            List(STAR_COUNT_ROUNDS) {
                when (level) {
                    GameLevel.FACILE -> {
                        val count = Random.nextInt(1, 6)
                        question(count, (0..5).filter { it != count })
                    }
                    GameLevel.MOYEN -> {
                        val count = Random.nextInt(1, 10)
                        question(count, (0..9).filter { it != count })
                    }
                    GameLevel.DIFFICILE -> {
                        val count = Random.nextInt(10, 21)
                        question(count, ((count - 3)..(count + 3)).filter { it >= 0 && it != count })
                    }
                }
            }

        fun question(count: Int, distractors: List<Int>): StarCountQuestion =
            StarCountQuestion(
                count = count,
                options = (distractors.shuffled().take(3) + count).shuffled(),
            )
    }
}
