package com.sifr.app.ui.progress

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ProgressSnapshot
import com.sifr.app.data.SifrProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProgressViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)

    val progress: StateFlow<ProgressSnapshot> = store.progress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressSnapshot())
}
