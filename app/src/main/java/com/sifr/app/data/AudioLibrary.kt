package com.sifr.app.data

import androidx.annotation.RawRes
import com.sifr.app.R

/**
 * Sons enregistres hors ligne, stockes dans res/raw.
 * Les noms suivent CONTENU_ARABE.md : ar_num_<n> pour les chiffres, ar_vocab_<id> pour les mots.
 *
 * Les chiffres 0 a 9 viennent du jeu de donnees public mohnasgbr/spoken-arabic-digits
 * (Apache 2.0, locuteurs arabes natifs).
 * Les mots fi (18) et ala (19) viennent de Lingua Libre / Wikimedia Commons (CC0).
 * Les autres mots n'ont pas encore d'enregistrement libre : sign() renvoie null
 * et l'application se replie sur la voix arabe du telephone (TTS).
 * Voir AUDIO_CREDITS.md.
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

    /** Son enregistre du mot d'un signe, ou null si absent. */
    @RawRes
    fun sign(sign: ArithmeticSign): Int? = when (sign) {
        ArithmeticSign.TIMES -> R.raw.ar_vocab_18
        ArithmeticSign.DIVIDE -> R.raw.ar_vocab_19
        else -> null
    }

    /** Son enregistre par identifiant de note (ex. "ar_vocab_18"). */
    @RawRes
    fun vocab(id: String): Int? = when (id) {
        "ar_vocab_18" -> R.raw.ar_vocab_18
        "ar_vocab_19" -> R.raw.ar_vocab_19
        else -> null
    }

    /** Son enregistre du mot arabe d'un signe, ou null si absent. */
    @RawRes
    fun vocabByArabic(arabic: String): Int? =
        ArithmeticSign.entries.firstOrNull { it.arabic == arabic }?.let { sign(it) }

    @RawRes
    fun instruction(id: String): Int? = null
}
