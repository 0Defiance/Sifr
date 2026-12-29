package com.sifr.app.ui.revision

import androidx.lifecycle.ViewModel
import com.sifr.app.ui.lessons.DigitLesson
import com.sifr.app.ui.lessons.digitLessons
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class RevisionQuestion(
    val digit: DigitLesson,
    val showEastern: Boolean,
    val options: List<DigitLesson>,
)

data class RevisionUiState(
    val questions: List<RevisionQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedValue: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: RevisionQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = selectedValue != null
}

class RevisionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RevisionUiState(questions = buildQuestions()))
    val uiState: StateFlow<RevisionUiState> = _uiState.asStateFlow()

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.digit.value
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
        _uiState.value = RevisionUiState(questions = buildQuestions())
    }

    private companion object {
        fun buildQuestions(): List<RevisionQuestion> =
            digitLessons.shuffled().map { digit ->
                val distractors = digitLessons
                    .filter { it.value != digit.value }
                    .shuffled()
                    .take(3)
                RevisionQuestion(
                    digit = digit,
                    showEastern = Random.nextBoolean(),
                    options = (distractors + digit).shuffled(),
                )
            }
    }
}
