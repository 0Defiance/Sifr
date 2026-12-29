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

const val MATCH_ROUNDS = 5

enum class MatchForm { EASTERN, WESTERN, ARABIC, TRANSLITERATION }

data class MatchCard(
    val id: Int,
    val pairId: Int,
    val text: String,
    val arabic: Boolean,
)

data class MatchRound(
    val cards: List<MatchCard>,
)

data class MatchUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val rounds: List<MatchRound> = emptyList(),
    val currentIndex: Int = 0,
    val matched: Set<Int> = emptySet(),
    val selectedId: Int? = null,
    val wrongIds: Set<Int> = emptySet(),
    val roundHasError: Boolean = false,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentRound: MatchRound
        get() = rounds[currentIndex]

    val roundComplete: Boolean
        get() = currentRound.cards.isNotEmpty() && currentRound.cards.all { it.pairId in matched }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MatchGameViewModel(application: Application) : AndroidViewModel(application) {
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

    private val _uiState = MutableStateFlow(MatchUiState())
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.match } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = MatchUiState(
            started = true,
            level = level,
            rounds = buildRounds(level),
        )
    }

    fun tap(cardId: Int) {
        val state = _uiState.value
        if (!state.started || state.finished || state.roundComplete) return
        val card = state.currentRound.cards.firstOrNull { it.id == cardId } ?: return
        if (card.pairId in state.matched) return
        val selected = state.selectedId
        when {
            selected == cardId -> _uiState.value = state.copy(selectedId = null, wrongIds = emptySet())
            selected == null -> _uiState.value = state.copy(selectedId = cardId, wrongIds = emptySet())
            else -> {
                val first = state.currentRound.cards.firstOrNull { it.id == selected }
                if (first != null && first.pairId == card.pairId) {
                    _uiState.value = state.copy(
                        matched = state.matched + card.pairId,
                        selectedId = null,
                        wrongIds = emptySet(),
                    )
                    sound.play(true, soundEnabled)
                } else {
                    _uiState.value = state.copy(
                        selectedId = cardId,
                        wrongIds = setOf(selected, cardId),
                        roundHasError = true,
                    )
                    sound.play(false, soundEnabled)
                }
            }
        }
    }

    fun nextRound() {
        val state = _uiState.value
        if (!state.roundComplete || state.finished) return
        val gained = if (state.roundHasError) 0 else 1
        val newScore = state.score + gained
        if (state.currentIndex == state.rounds.lastIndex) {
            _uiState.value = state.copy(score = newScore, finished = true)
            viewModelScope.launch { store.recordMatch(activeProfile, newScore) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                matched = emptySet(),
                selectedId = null,
                wrongIds = emptySet(),
                roundHasError = false,
                score = newScore,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = MatchUiState(
            started = true,
            level = state.level,
            rounds = buildRounds(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private fun buildRounds(level: GameLevel): List<MatchRound> {
        val pairs = when (level) {
            GameLevel.FACILE -> 3
            GameLevel.MOYEN -> 4
            GameLevel.DIFFICILE -> 4
        }
        val range = when (level) {
            GameLevel.FACILE -> 0..9
            GameLevel.MOYEN -> 0..20
            GameLevel.DIFFICILE -> 0..100
        }
        return List(MATCH_ROUNDS) { buildRound(pairs, range) }
    }

    private fun buildRound(pairCount: Int, range: IntRange): MatchRound {
        val values = mutableSetOf<Int>()
        while (values.size < pairCount) values.add(range.random())
        var id = 0
        val cards = mutableListOf<MatchCard>()
        values.forEachIndexed { pairId, value ->
            val forms = MatchForm.entries.shuffled().take(2)
            forms.forEach { form ->
                val name = ArabicNumbers.name(value, ArabicGender.MASCULINE)
                val (text, arabic) = when (form) {
                    MatchForm.EASTERN -> ArabicNumbers.toEasternDigits(value) to false
                    MatchForm.WESTERN -> value.toString() to false
                    MatchForm.ARABIC -> name.arabic to true
                    MatchForm.TRANSLITERATION -> name.transliteration to false
                }
                cards.add(MatchCard(id = id++, pairId = pairId, text = text, arabic = arabic))
            }
        }
        return MatchRound(cards = cards.shuffled())
    }
}
