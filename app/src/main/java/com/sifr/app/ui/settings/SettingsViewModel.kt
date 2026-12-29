package com.sifr.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.AppSettings
import com.sifr.app.data.DigitModel
import com.sifr.app.data.SifrSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrSettings.get(application)

    val settings: StateFlow<AppSettings> = store.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch { store.setShowTransliteration(show) }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch { store.setTextScale(scale) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { store.setSpeechRate(rate) }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { store.setDailyGoalMinutes(minutes) }
    }

    fun setDigitModel(model: DigitModel) {
        viewModelScope.launch { store.setDigitModel(model) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { store.setSoundEnabled(enabled) }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch { store.setVoiceEnabled(enabled) }
    }

    fun addProfile(name: String) {
        viewModelScope.launch { store.addProfile(name) }
    }

    fun selectProfile(name: String) {
        viewModelScope.launch { store.selectProfile(name) }
    }

    fun deleteProfile(name: String) {
        viewModelScope.launch { store.deleteProfile(name) }
    }
}
