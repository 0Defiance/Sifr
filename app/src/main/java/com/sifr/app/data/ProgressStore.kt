package com.sifr.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class ActivityProgress(
    val lastScore: Int = 0,
    val bestScore: Int = 0,
    val sessions: Int = 0,
)

data class ProgressSnapshot(
    val revision: ActivityProgress = ActivityProgress(),
    val starCount: ActivityProgress = ActivityProgress(),
    val recitation: ActivityProgress = ActivityProgress(),
)

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sifr_progress",
)

class ProgressStore(private val context: Context) {
    val progress: Flow<ProgressSnapshot> = context.progressDataStore.data.map { prefs ->
        ProgressSnapshot(
            revision = ActivityProgress(
                lastScore = prefs[REVISION_LAST] ?: 0,
                bestScore = prefs[REVISION_BEST] ?: 0,
                sessions = prefs[REVISION_SESSIONS] ?: 0,
            ),
            starCount = ActivityProgress(
                lastScore = prefs[STAR_COUNT_LAST] ?: 0,
                bestScore = prefs[STAR_COUNT_BEST] ?: 0,
                sessions = prefs[STAR_COUNT_SESSIONS] ?: 0,
            ),
            recitation = ActivityProgress(
                lastScore = prefs[RECITATION_LAST] ?: 0,
                bestScore = prefs[RECITATION_BEST] ?: 0,
                sessions = prefs[RECITATION_SESSIONS] ?: 0,
            ),
        )
    }

    suspend fun recordRevision(score: Int) {
        record(REVISION_LAST, REVISION_BEST, REVISION_SESSIONS, score)
    }

    suspend fun recordStarCount(score: Int) {
        record(STAR_COUNT_LAST, STAR_COUNT_BEST, STAR_COUNT_SESSIONS, score)
    }

    suspend fun recordRecitation(note: Int) {
        record(RECITATION_LAST, RECITATION_BEST, RECITATION_SESSIONS, note)
    }

    private suspend fun record(
        lastKey: Preferences.Key<Int>,
        bestKey: Preferences.Key<Int>,
        sessionsKey: Preferences.Key<Int>,
        score: Int,
    ) {
        context.progressDataStore.edit { prefs ->
            prefs[lastKey] = score
            prefs[bestKey] = maxOf(prefs[bestKey] ?: 0, score)
            prefs[sessionsKey] = (prefs[sessionsKey] ?: 0) + 1
        }
    }

    private companion object {
        val REVISION_LAST = intPreferencesKey("revision_last_score")
        val REVISION_BEST = intPreferencesKey("revision_best_score")
        val REVISION_SESSIONS = intPreferencesKey("revision_sessions")
        val STAR_COUNT_LAST = intPreferencesKey("star_count_last_score")
        val STAR_COUNT_BEST = intPreferencesKey("star_count_best_score")
        val STAR_COUNT_SESSIONS = intPreferencesKey("star_count_sessions")
        val RECITATION_LAST = intPreferencesKey("recitation_last_note")
        val RECITATION_BEST = intPreferencesKey("recitation_best_note")
        val RECITATION_SESSIONS = intPreferencesKey("recitation_sessions")
    }
}

object SifrProgress {
    @Volatile
    private var store: ProgressStore? = null

    fun get(context: Context): ProgressStore =
        store ?: synchronized(this) {
            store ?: ProgressStore(context.applicationContext).also { store = it }
        }
}
