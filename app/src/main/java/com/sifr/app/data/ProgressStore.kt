package com.sifr.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
    val numberQuiz: ActivityProgress = ActivityProgress(),
    val calc: ActivityProgress = ActivityProgress(),
    val missing: ActivityProgress = ActivityProgress(),
    val order: ActivityProgress = ActivityProgress(),
    val match: ActivityProgress = ActivityProgress(),
    val trace: ActivityProgress = ActivityProgress(),
    val listenChoose: ActivityProgress = ActivityProgress(),
    val listenWrite: ActivityProgress = ActivityProgress(),
    val daily: ActivityProgress = ActivityProgress(),
)

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sifr_progress",
)

class ProgressStore(private val context: Context) {
    fun progress(profile: String): Flow<ProgressSnapshot> = context.progressDataStore.data.map { prefs ->
        ProgressSnapshot(
            revision = activity(prefs, "revision", profile),
            starCount = activity(prefs, "star_count", profile),
            recitation = activity(prefs, "recitation", profile),
            numberQuiz = activity(prefs, "number_quiz", profile),
            calc = activity(prefs, "calc", profile),
            missing = activity(prefs, "missing", profile),
            order = activity(prefs, "order", profile),
            match = activity(prefs, "match", profile),
            trace = activity(prefs, "trace", profile),
            listenChoose = activity(prefs, "listen_choose", profile),
            listenWrite = activity(prefs, "listen_write", profile),
            daily = activity(prefs, "daily", profile),
        )
    }

    suspend fun recordRevision(profile: String, score: Int) {
        record("revision", profile, score)
    }

    suspend fun recordStarCount(profile: String, score: Int) {
        record("star_count", profile, score)
    }

    suspend fun recordRecitation(profile: String, note: Int) {
        record("recitation", profile, note)
    }

    suspend fun recordNumberQuiz(profile: String, score: Int) {
        record("number_quiz", profile, score)
    }

    suspend fun recordCalc(profile: String, score: Int) {
        record("calc", profile, score)
    }

    suspend fun recordMissing(profile: String, score: Int) {
        record("missing", profile, score)
    }

    suspend fun recordOrder(profile: String, score: Int) {
        record("order", profile, score)
    }

    suspend fun recordMatch(profile: String, score: Int) {
        record("match", profile, score)
    }

    suspend fun recordTrace(profile: String, score: Int) {
        record("trace", profile, score)
    }

    suspend fun recordListenChoose(profile: String, score: Int) {
        record("listen_choose", profile, score)
    }

    suspend fun recordListenWrite(profile: String, score: Int) {
        record("listen_write", profile, score)
    }

    suspend fun recordDaily(profile: String, score: Int) {
        record("daily", profile, score)
    }

    private fun activity(prefs: Preferences, name: String, profile: String): ActivityProgress =
        ActivityProgress(
            lastScore = prefs[lastKey(name, profile)] ?: 0,
            bestScore = prefs[bestKey(name, profile)] ?: 0,
            sessions = prefs[sessionsKey(name, profile)] ?: 0,
        )

    private suspend fun record(name: String, profile: String, score: Int) {
        context.progressDataStore.edit { prefs ->
            val last = lastKey(name, profile)
            val best = bestKey(name, profile)
            val sessions = sessionsKey(name, profile)
            prefs[last] = score
            prefs[best] = maxOf(prefs[best] ?: 0, score)
            prefs[sessions] = (prefs[sessions] ?: 0) + 1
        }
    }

    private fun lastKey(name: String, profile: String) =
        intPreferencesKey("${name}_last_$profile")

    private fun bestKey(name: String, profile: String) =
        intPreferencesKey("${name}_best_$profile")

    private fun sessionsKey(name: String, profile: String) =
        intPreferencesKey("${name}_sessions_$profile")

    fun completedModules(profile: String): Flow<Set<Int>> =
        context.progressDataStore.data.map { prefs ->
            parseModules(prefs[modulesKey(profile)])
        }

    suspend fun completeModule(profile: String, moduleId: Int) {
        context.progressDataStore.edit { prefs ->
            val key = modulesKey(profile)
            val current = parseModules(prefs[key])
            prefs[key] = (current + moduleId).sorted().joinToString(",")
        }
    }

    private fun parseModules(value: String?): Set<Int> =
        value
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet()
            .orEmpty()

    private fun modulesKey(profile: String) = stringPreferencesKey("lesson_modules_$profile")
}

object SifrProgress {
    @Volatile
    private var store: ProgressStore? = null

    fun get(context: Context): ProgressStore =
        store ?: synchronized(this) {
            store ?: ProgressStore(context.applicationContext).also { store = it }
        }
}
