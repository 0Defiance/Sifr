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

const val ORDER_ROUNDS = 5

data class OrderRound(
    val numbers: List<Int>,
)

data class OrderNumbersUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val rounds: List<OrderRound> = emptyList(),
    val currentIndex: Int = 0,
    val picked: List<Int> = emptyList(),
    val roundHasError: Boolean = false,
    val wrongTap: Boolean = false,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentRound: OrderRound
        get() = rounds[currentIndex]

    val roundComplete: Boolean
        get() = picked.size == currentRound.numbers.size
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrderNumbersViewModel(application: Application) : AndroidViewModel(application) {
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

    private val _uiState = MutableStateFlow(OrderNumbersUiState())
    val uiState: StateFlow<OrderNumbersUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.order } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = OrderNumbersUiState(
            started = true,
            level = level,
            rounds = buildRounds(level),
        )
    }

    fun tap(value: Int) {
        val state = _uiState.value
        if (!state.started || state.finished || state.roundComplete) return
        val sorted = state.currentRound.numbers.sorted()
        val expected = sorted[state.picked.size]
        if (value == expected) {
            val nextPicked = state.picked + value
            _uiState.value = state.copy(picked = nextPicked, wrongTap = false)
            if (nextPicked.size == sorted.size) {
                sound.play(true, soundEnabled)
            }
        } else {
            _uiState.value = state.copy(wrongTap = true, roundHasError = true)
            sound.play(false, soundEnabled)
        }
    }

    fun nextRound() {
        val state = _uiState.value
        if (!state.roundComplete || state.finished) return
        val gained = if (state.roundHasError) 0 else 1
        val newScore = state.score + gained
        if (state.currentIndex == state.rounds.lastIndex) {
            _uiState.value = state.copy(score = newScore, finished = true)
            viewModelScope.launch { store.recordOrder(activeProfile, newScore) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                picked = emptyList(),
                roundHasError = false,
                wrongTap = false,
                score = newScore,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = OrderNumbersUiState(
            started = true,
            level = state.level,
            rounds = buildRounds(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private companion object {
        fun buildRounds(level: GameLevel): List<OrderRound> {
            val range = when (level) {
                GameLevel.FACILE -> 1..10
                GameLevel.MOYEN -> 1..50
                GameLevel.DIFFICILE -> 1..999
            }
            return List(ORDER_ROUNDS) {
                val numbers = mutableSetOf<Int>()
                while (numbers.size < 4) {
                    numbers.add(range.random())
                }
                OrderRound(numbers = numbers.shuffled())
            }
        }
    }
}
