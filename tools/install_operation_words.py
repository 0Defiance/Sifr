#!/usr/bin/env python3
"""Installe les 3 mots enregistres (zā'id, nāqiṣ, yusāwī) dans l'application.

Usage : python3 tools/install_operation_words.py <dossier_des_wav>

Le dossier doit contenir : ar_vocab_16.wav, ar_vocab_17.wav, ar_vocab_20.wav
(fichiers produits par tools/record_operation_words.html).

Le script convertit les fichiers, les copie dans res/raw, met a jour
AudioLibrary.kt et AUDIO_CREDITS.md, puis lance assembleDebug.
"""
import os
import shutil
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RAW = os.path.join(ROOT, "app", "src", "main", "res", "raw")
LIB = os.path.join(ROOT, "app", "src", "main", "java", "com", "sifr", "app", "data", "AudioLibrary.kt")
CREDITS = os.path.join(ROOT, "AUDIO_CREDITS.md")
FILES = ["ar_vocab_16.wav", "ar_vocab_17.wav", "ar_vocab_20.wav"]

LIB_CONTENT = '''package com.sifr.app.data

import androidx.annotation.RawRes
import com.sifr.app.R

/**
 * Sons enregistres hors ligne, stockes dans res/raw.
 * Les noms suivent CONTENU_ARABE.md : ar_num_<n> pour les chiffres, ar_vocab_<id> pour les mots.
 *
 * Les chiffres 0 a 9 viennent du jeu de donnees public mohnasgbr/spoken-arabic-digits
 * (Apache 2.0, locuteurs arabes natifs).
 * Les mots fi (18) et ala (19) viennent de Lingua Libre / Wikimedia Commons (CC0).
 * Les mots za'id (16), naqis (17) et yousawi (20) ont ete enregistres par un locuteur natif.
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
        ArithmeticSign.PLUS -> R.raw.ar_vocab_16
        ArithmeticSign.MINUS -> R.raw.ar_vocab_17
        ArithmeticSign.TIMES -> R.raw.ar_vocab_18
        ArithmeticSign.DIVIDE -> R.raw.ar_vocab_19
        ArithmeticSign.EQUALS -> R.raw.ar_vocab_20
    }

    /** Son enregistre par identifiant de note (ex. "ar_vocab_16"). */
    @RawRes
    fun vocab(id: String): Int? = when (id) {
        "ar_vocab_16" -> R.raw.ar_vocab_16
        "ar_vocab_17" -> R.raw.ar_vocab_17
        "ar_vocab_18" -> R.raw.ar_vocab_18
        "ar_vocab_19" -> R.raw.ar_vocab_19
        "ar_vocab_20" -> R.raw.ar_vocab_20
        else -> null
    }

    /** Son enregistre du mot arabe d'un signe, ou null si absent. */
    @RawRes
    fun vocabByArabic(arabic: String): Int? =
        ArithmeticSign.entries.firstOrNull { it.arabic == arabic }?.let { sign(it) }

    @RawRes
    fun instruction(id: String): Int? = null
}
'''


def main():
    if len(sys.argv) != 2:
        print("Usage : python3 tools/install_operation_words.py <dossier_des_wav>")
        return 1
    src_dir = sys.argv[1]
    missing = [f for f in FILES if not os.path.isfile(os.path.join(src_dir, f))]
    if missing:
        print("Fichiers manquants dans", src_dir, ":", ", ".join(missing))
        return 1
    if not shutil.which("ffmpeg"):
        print("ffmpeg manquant : sudo apt-get update && sudo apt-get install -y ffmpeg")
        return 1
    for name in FILES:
        src = os.path.join(src_dir, name)
        out = os.path.join(RAW, name)
        subprocess.run([
            "ffmpeg", "-y", "-hide_banner", "-loglevel", "error", "-i", src,
            "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", out,
        ], check=True)
        print("OK :", out)
    with open(LIB, "w", encoding="utf-8") as f:
        f.write(LIB_CONTENT)
    print("Mise a jour :", LIB)
    with open(CREDITS, encoding="utf-8") as f:
        text = f.read()
    old = "Mots sans enregistrement libre trouvé (Wikimedia Commons / Lingua Libre) : زَائِد (plus), نَاقِص (moins), يُسَاوِي (égale). Pour ces trois mots, l'application utilise encore la voix arabe du téléphone (TTS) en repli."
    new = ("- `ar_vocab_16.wav` — زَائِد (plus) : enregistré par un locuteur natif.\n"
           "- `ar_vocab_17.wav` — نَاقِص (moins) : enregistré par un locuteur natif.\n"
           "- `ar_vocab_20.wav` — يُسَاوِي (égale) : enregistré par un locuteur natif.\n\n"
           "Les 5 mots des opérations ont maintenant un enregistrement hors ligne.")
    if old in text:
        text = text.replace(old, new)
        with open(CREDITS, "w", encoding="utf-8") as f:
            f.write(text)
        print("Mise a jour :", CREDITS)
    gradlew = os.path.join(ROOT, "gradlew")
    os.chmod(gradlew, 0o755)
    code = subprocess.call([gradlew, "assembleDebug", "--console=plain"], cwd=ROOT)
    if code == 0:
        print("Build OK. Ensuite : git add app/src/main/res/raw app/src/main/java/com/sifr/app/data/AudioLibrary.kt AUDIO_CREDITS.md && git commit -m \"Ajoute les enregistrements des mots des operations\" && git push")
    return code


if __name__ == "__main__":
    sys.exit(main())
