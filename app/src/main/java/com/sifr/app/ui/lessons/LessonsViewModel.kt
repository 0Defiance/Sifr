package com.sifr.app.ui.lessons

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.AppSettings
import com.sifr.app.data.SifrProgress
import com.sifr.app.data.SifrSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class LessonsViewModel(application: Application) : AndroidViewModel(application) {
    private val progressStore = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)

    val settings: StateFlow<AppSettings> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val completedModules: StateFlow<Set<Int>> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> progressStore.completedModules(profile) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun completeModule(moduleId: Int) {
        val profile = settings.value.activeProfile
        viewModelScope.launch { progressStore.completeModule(profile, moduleId) }
    }
}
