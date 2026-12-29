package com.sifr.app.ui.games

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.DigitModel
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

const val TRACE_ROUNDS = 5

enum class TraceResult { PASS, FAIL }

data class TraceUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val digits: List<Int> = emptyList(),
    val currentIndex: Int = 0,
    val result: TraceResult? = null,
    val attempt: Int = 0,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentDigit: Int
        get() = digits[currentIndex]
}

@OptIn(ExperimentalCoroutinesApi::class)
class TraceGameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)
    private val sound = GameSound()
    private var soundEnabled = true
    private var activeProfile = "Lina"
    private var digitModel = DigitModel.EASTERN

    init {
        viewModelScope.launch {
            settingsStore.settings.collect {
                soundEnabled = it.soundEnabled
                activeProfile = it.activeProfile
                digitModel = it.digitModel
            }
        }
    }

    private val _uiState = MutableStateFlow(TraceUiState())
    val uiState: StateFlow<TraceUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.trace } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = TraceUiState(
            started = true,
            level = level,
            digits = buildDigits(level),
        )
    }

    fun check(strokes: List<List<Offset>>) {
        val state = _uiState.value
        if (!state.started || state.finished || state.result != null) return
        val digit = state.currentDigit
        val modelChar = if (digitModel == DigitModel.EASTERN) {
            ArabicNumbers.toEasternDigits(digit)
        } else {
            digit.toString()
        }
        val passed = TraceCheck.check(modelChar, strokes)
        if (passed) {
            sound.play(true, soundEnabled)
            _uiState.value = state.copy(result = TraceResult.PASS, score = state.score + 1)
        } else {
            sound.play(false, soundEnabled)
            _uiState.value = state.copy(result = TraceResult.FAIL)
        }
    }

    fun clear() {
        val state = _uiState.value
        if (!state.started || state.finished) return
        _uiState.value = state.copy(result = null, attempt = state.attempt + 1)
    }

    fun nextDigit() {
        val state = _uiState.value
        if (state.result != TraceResult.PASS || state.finished) return
        if (state.currentIndex == state.digits.lastIndex) {
            _uiState.value = state.copy(finished = true)
            val score = state.score
            viewModelScope.launch { store.recordTrace(activeProfile, score) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                result = null,
                attempt = state.attempt + 1,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = TraceUiState(
            started = true,
            level = state.level,
            digits = buildDigits(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private fun buildDigits(level: GameLevel): List<Int> {
        val pool = when (level) {
            GameLevel.FACILE -> (0..5).toList()
            GameLevel.MOYEN -> (0..9).toList()
            GameLevel.DIFFICILE -> (0..9).toList()
        }
        return pool.shuffled().take(TRACE_ROUNDS)
    }
}
