package com.sifr.app.ui.games

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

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

class StarCountViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(StarCountUiState(questions = buildQuestions()))
    val uiState: StateFlow<StarCountUiState> = _uiState.asStateFlow()

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.count
        _uiState.value = state.copy(
            selectedValue = value,
            score = if (correct) state.score + 1 else state.score,
        )
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (!state.isAnswered || state.finished) return
        if (state.currentIndex == state.questions.lastIndex) {
            _uiState.value = state.copy(finished = true)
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
        const val ROUND_COUNT = 5
        const val MIN_STARS = 1
        const val MAX_STARS = 9

        fun buildQuestions(): List<StarCountQuestion> =
            List(ROUND_COUNT) {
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
