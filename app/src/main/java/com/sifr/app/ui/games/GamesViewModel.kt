package com.sifr.app.ui.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.SifrProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GamesViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)

    val progress: StateFlow<ActivityProgress> = store.progress
        .map { it.starCount }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())
}
