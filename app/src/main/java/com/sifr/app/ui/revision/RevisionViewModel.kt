package com.sifr.app.ui.revision

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.SifrProgress
import com.sifr.app.data.SifrSettings
import com.sifr.app.ui.lessons.DigitLesson
import com.sifr.app.ui.lessons.digitLessons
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

@OptIn(ExperimentalCoroutinesApi::class)
class RevisionViewModel(application: Application) : AndroidViewModel(application) {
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

    private val _uiState = MutableStateFlow(RevisionUiState(questions = buildQuestions()))
    val uiState: StateFlow<RevisionUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.revision } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun selectAnswer(value: Int) {
        val state = _uiState.value
        if (state.isAnswered || state.finished) return
        val correct = value == state.currentQuestion.digit.value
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
            viewModelScope.launch { store.recordRevision(activeProfile, score) }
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
