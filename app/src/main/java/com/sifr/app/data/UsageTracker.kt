package com.sifr.app.data

import android.os.SystemClock

/** Mesure le temps passé dans l'application pendant la session en cours. */
object UsageTracker {
    @Volatile
    private var startRealtime = 0L

    fun start() {
        if (startRealtime == 0L) {
            startRealtime = SystemClock.elapsedRealtime()
        }
    }

    /** Arrête la mesure et renvoie la durée écoulée en millisecondes. */
    fun stop(): Long {
        val elapsed = elapsedMillis()
        startRealtime = 0L
        return elapsed
    }

    fun elapsedMillis(): Long {
        val start = startRealtime
        return if (start == 0L) 0L else (SystemClock.elapsedRealtime() - start).coerceAtLeast(0L)
    }
}
