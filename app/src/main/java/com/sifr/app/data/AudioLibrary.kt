package com.sifr.app.data

import androidx.annotation.RawRes
import com.sifr.app.R

/**
 * Sons enregistrés hors ligne, stockés dans res/raw.
 * Les noms suivent CONTENU_ARABE.md : ar_num_<n> pour les chiffres et ar_ins_<id> pour les consignes.
 *
 * Les chiffres 0 à 9 viennent du jeu de données public mohnasgbr/spoken-arabic-digits
 * (Apache 2.0, locuteurs arabes natifs). Voir AUDIO_CREDITS.md.
 * Aucune consigne enregistrée validée n'est présente : instruction() renvoie null,
 * et l'application se replie sur la voix arabe du téléphone (TTS).
 */
object SifrAudio {
    @RawRes
    fun digit(value: Int): Int? = when (value) {
        0 -> R.raw.ar_num_0
        1 -> R.raw.ar_num_1
        2 -> R.raw.ar_num_2
        3 -> R.raw.ar_num_3
        4 -> R.raw.ar_num_4
        5 -> R.raw.ar_num_5
        6 -> R.raw.ar_num_6
        7 -> R.raw.ar_num_7
        8 -> R.raw.ar_num_8
        9 -> R.raw.ar_num_9
        else -> null
    }

    @RawRes
    fun instruction(id: String): Int? = null
}
