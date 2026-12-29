package com.sifr.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

const val DEFAULT_DAILY_GOAL_MINUTES = 10
const val DEFAULT_SPEECH_RATE = 0.85f

private val DEFAULT_PROFILES = listOf("Lina")

enum class DigitModel { EASTERN, WESTERN }

data class AppSettings(
    val showTransliteration: Boolean = true,
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val profiles: List<String> = DEFAULT_PROFILES,
    val activeProfile: String = DEFAULT_PROFILES.first(),
    val digitModel: DigitModel = DigitModel.EASTERN,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val todayUsageMillis: Long = 0L,
    val textScale: Float = 1f,
    val speechRate: Float = DEFAULT_SPEECH_RATE,
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sifr_settings",
)

private fun todayKey(): String = LocalDate.now().toString()

class SettingsStore(private val context: Context) {
    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val profiles = parseProfiles(prefs[PROFILES])
        val active = prefs[ACTIVE_PROFILE]?.takeIf { it in profiles } ?: profiles.first()
        AppSettings(
            showTransliteration = prefs[SHOW_TRANSLITERATION] ?: true,
            dailyGoalMinutes = prefs[DAILY_GOAL] ?: DEFAULT_DAILY_GOAL_MINUTES,
            profiles = profiles,
            activeProfile = active,
            digitModel = prefs[DIGIT_MODEL]?.let { stored ->
                DigitModel.entries.firstOrNull { it.name == stored }
            } ?: DigitModel.EASTERN,
            soundEnabled = prefs[SOUND_ENABLED] ?: true,
            voiceEnabled = prefs[VOICE_ENABLED] ?: true,
            todayUsageMillis = if (prefs[USAGE_DAY] == todayKey()) {
                prefs[USAGE_MILLIS] ?: 0L
            } else {
                0L
            },
            textScale = (prefs[TEXT_SCALE] ?: 1f).coerceIn(1f, 1.3f),
            speechRate = (prefs[SPEECH_RATE] ?: DEFAULT_SPEECH_RATE).coerceIn(0.5f, 1.3f),
        )
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[SHOW_TRANSLITERATION] = show
        }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[DAILY_GOAL] = minutes
        }
    }

    suspend fun setDigitModel(model: DigitModel) {
        context.settingsDataStore.edit { prefs ->
            prefs[DIGIT_MODEL] = model.name
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[VOICE_ENABLED] = enabled
        }
    }

    suspend fun setTextScale(scale: Float) {
        context.settingsDataStore.edit { prefs ->
            prefs[TEXT_SCALE] = scale.coerceIn(1f, 1.3f)
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.settingsDataStore.edit { prefs ->
            prefs[SPEECH_RATE] = rate.coerceIn(0.5f, 1.3f)
        }
    }

    suspend fun addUsageMillis(millis: Long) {
        if (millis <= 0L) return
        val today = todayKey()
        context.settingsDataStore.edit { prefs ->
            val current = if (prefs[USAGE_DAY] == today) prefs[USAGE_MILLIS] ?: 0L else 0L
            prefs[USAGE_DAY] = today
            prefs[USAGE_MILLIS] = current + millis
        }
    }

    suspend fun addProfile(rawName: String) {
        val name = rawName.trim().replace("\n", " ").take(20)
        if (name.isBlank()) return
        context.settingsDataStore.edit { prefs ->
            val current = parseProfiles(prefs[PROFILES])
            val existing = current.firstOrNull { it.equals(name, ignoreCase = true) }
            if (existing != null) {
                prefs[ACTIVE_PROFILE] = existing
            } else {
                prefs[PROFILES] = (current + name).joinToString("\n")
                prefs[ACTIVE_PROFILE] = name
            }
        }
    }

    suspend fun selectProfile(name: String) {
        context.settingsDataStore.edit { prefs ->
            val current = parseProfiles(prefs[PROFILES])
            if (name in current) {
                prefs[ACTIVE_PROFILE] = name
            }
        }
    }

    suspend fun deleteProfile(name: String) {
        context.settingsDataStore.edit { prefs ->
            val current = parseProfiles(prefs[PROFILES])
            if (current.size <= 1) return@edit
            val remaining = current.filter { it != name }
            prefs[PROFILES] = remaining.joinToString("\n")
            val active = prefs[ACTIVE_PROFILE]
            if (active == null || active == name || active !in remaining) {
                prefs[ACTIVE_PROFILE] = remaining.first()
            }
        }
    }

    private fun parseProfiles(value: String?): List<String> {
        val list = value
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        return list.ifEmpty { DEFAULT_PROFILES }
    }

    private companion object {
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        val PROFILES = stringPreferencesKey("profiles")
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val DIGIT_MODEL = stringPreferencesKey("digit_model")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val USAGE_DAY = stringPreferencesKey("usage_day")
        val USAGE_MILLIS = longPreferencesKey("usage_millis")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
    }
}

object SifrSettings {
    @Volatile
    private var store: SettingsStore? = null

    fun get(context: Context): SettingsStore =
        store ?: synchronized(this) {
            store ?: SettingsStore(context.applicationContext).also { store = it }
        }
}
