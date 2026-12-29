package com.sifr.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.SifrSettings
import com.sifr.app.data.UsageTracker
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrSettings.get(application)

    private val ticker = flow {
        while (true) {
            emit(Unit)
            delay(1_000)
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(store.settings, ticker) { settings, _ ->
        val usedMillis = settings.todayUsageMillis + UsageTracker.elapsedMillis()
        HomeUiState(
            learnerName = settings.activeProfile,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            completedMinutes = (usedMillis / 60_000L).toInt(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
