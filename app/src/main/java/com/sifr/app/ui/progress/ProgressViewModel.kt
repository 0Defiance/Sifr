package com.sifr.app.ui.progress

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ProgressSnapshot
import com.sifr.app.data.SifrProgress
import com.sifr.app.data.SifrSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)

    val progress: StateFlow<ProgressSnapshot> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressSnapshot())
}
