package com.sifr.app.ui.recitation

import android.app.Application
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

const val RECITATION_SESSION_SIZE = 5

data class RecitationUiState(
    val digits: List<DigitLesson> = emptyList(),
    val currentIndex: Int = 0,
    val repeatedCount: Int = 0,
    val finished: Boolean = false,
) {
    val currentDigit: DigitLesson
        get() = digits[currentIndex]
}

@OptIn(ExperimentalCoroutinesApi::class)
class RecitationViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)
    private var activeProfile = "Lina"

    init {
        viewModelScope.launch {
            settingsStore.settings.collect { activeProfile = it.activeProfile }
        }
    }

    private val _uiState = MutableStateFlow(RecitationUiState(digits = buildSession()))
    val uiState: StateFlow<RecitationUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.recitation } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun onRepeated() {
        val state = _uiState.value
        if (state.finished) return
        val nextCount = state.repeatedCount + 1
        if (state.currentIndex == state.digits.lastIndex) {
            _uiState.value = state.copy(repeatedCount = nextCount, finished = true)
            viewModelScope.launch { store.recordRecitation(activeProfile, nextCount) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                repeatedCount = nextCount,
            )
        }
    }

    fun restart() {
        _uiState.value = RecitationUiState(digits = buildSession())
    }

    private companion object {
        fun buildSession(): List<DigitLesson> = digitLessons.shuffled().take(RECITATION_SESSION_SIZE)
    }
}
