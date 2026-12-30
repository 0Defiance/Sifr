#!/usr/bin/env python3
"""Cherche زائد, ناقص et يساوي dans l'Arabic Speech Corpus, coupe les mots et les installe.

Ecrit AUDIO_EXTRACTION_REPORT.md. Si les 3 mots sont trouves, met a jour
AudioLibrary.kt, AUDIO_CREDITS.md et app/src/main/res/raw.
"""
import os
import re
import shutil
import subprocess
import sys
import time
import traceback
import zipfile
from collections import Counter

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
RAW = os.path.join(ROOT, "app", "src", "main", "res", "raw")
LIB = os.path.join(ROOT, "app", "src", "main", "java", "com", "sifr", "app", "data", "AudioLibrary.kt")
CREDITS = os.path.join(ROOT, "AUDIO_CREDITS.md")
REPORT = os.path.join(ROOT, "AUDIO_EXTRACTION_REPORT.md")
WORK = "/tmp/asc"
ZIP = os.path.join(WORK, "arabic-speech-corpus.zip")
URL = "https://en.arabicspeechcorpus.com/arabic-speech-corpus.zip"
EXPECTED = 1192302846

TARGETS = [
    ("plus", "ar_vocab_16.wav", "زائد"),
    ("moins", "ar_vocab_17.wav", "ناقص"),
    ("egal", "ar_vocab_20.wav", "يساوي"),
]

lines = []


def log(*parts):
    text = " ".join(str(p) for p in parts)
    lines.append(text)
    print(text)


DIACRITICS = re.compile("[\u064b-\u065f\u0670\u06d6-\u06ed\u0640]")


def strip_marks(s):
    return DIACRITICS.sub("", s).strip()


def normalize(s):
    s = strip_marks(s)
    for a, b in [("أ", "ا"), ("إ", "ا"), ("آ", "ا"), ("ٱ", "ا"), ("ئ", "ي"), ("ؤ", "و"), ("ى", "ي"), ("ة", "ه")]:
        s = s.replace(a, b)
    words = []
    for token in s.split():
        clean = "".join(ch for ch in token if "\u0621" <= ch <= "\u064a")
        if clean:
            words.append(clean)
    return " ".join(words)


BW_MAP = {
    "'": "\u0621", ">": "\u0623", "<": "\u0625", "|": "\u0622", "&": "\u0624", "}": "\u0626",
    "A": "\u0627", "b": "\u0628", "p": "\u0629", "t": "\u062a", "v": "\u062b", "j": "\u062c",
    "H": "\u062d", "x": "\u062e", "d": "\u062f", "*": "\u0630", "r": "\u0631", "z": "\u0632",
    "s": "\u0633", "$": "\u0634", "S": "\u0635", "D": "\u0636", "T": "\u0637", "Z": "\u0638",
    "E": "\u0639", "g": "\u063a", "_": "", "f": "\u0641", "q": "\u0642", "k": "\u0643",
    "l": "\u0644", "m": "\u0645", "n": "\u0646", "h": "\u0647", "w": "\u0648", "y": "\u064a",
    "Y": "\u0649", "a": "", "u": "", "i": "", "~": "", "F": "", "N": "", "K": "", "o": "",
}


def bw_to_arabic(s):
    out = "".join(BW_MAP.get(ch, ch) for ch in s)
    return normalize(out)


def edit_distance(a, b):
    if a == b:
        return 0
    prev = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        cur = [i]
        for j, cb in enumerate(b, 1):
            cur.append(min(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + (ca != cb)))
        prev = cur
    return prev[-1]


def parse_textgrid(path):
    with open(path, "r", encoding="utf-8", errors="replace") as handle:
        text = handle.read()
    tiers = []
    for match in re.finditer(r'name\s*=\s*"([^"]*)"', text):
        start = match.end()
        nxt = text.find("item [", start)
        region = text[start: nxt if nxt != -1 else len(text)]
        intervals = []
        for im in re.finditer(r'xmin\s*=\s*([0-9.eE+\-]+)\s*xmax\s*=\s*([0-9.eE+\-]+)\s*text\s*=\s*"((?:[^"]|"")*)"', region):
            intervals.append((float(im.group(1)), float(im.group(2)), im.group(3).replace('""', '"')))
        if not intervals:
            for sm in re.finditer(r'\[\s*([0-9.eE+\-]+)\s*,\s*([0-9.eE+\-]+)\s*,\s*"((?:[^"]|"")*)"\s*\]', region):
                intervals.append((float(sm.group(1)), float(sm.group(2)), sm.group(3).replace('""', '"')))
        if intervals:
            tiers.append((match.group(1), intervals))
    return tiers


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
 * Les mots زائد (16), ناقص (17) et يساوي (20) viennent de l'Arabic Speech Corpus
 * (Nawar Halabi, CC BY 4.0).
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


def cut_clip(src, start, end, out):
    pad = 0.04
    a = max(0.0, start - pad)
    b = end + pad
    dur = b - a
    fade_out = max(0.0, dur - 0.015)
    af = "atrim=start={:.3f}:end={:.3f},asetpts=PTS-STARTPTS,afade=t=in:d=0.008,afade=t=out:st={:.3f}:d=0.012".format(a, b, fade_out)
    subprocess.run([
        "ffmpeg", "-y", "-hide_banner", "-loglevel", "error",
        "-i", src, "-af", af, "-ar", "16000", "-ac", "1", "-c:a", "pcm_s16le", out,
    ], check=True)


def install(choices):
    for item in choices:
        tmp = os.path.join(WORK, "out_" + item["fname"])
        cut_clip(item["wav"], item["start"], item["end"], tmp)
        if not os.path.isfile(tmp) or os.path.getsize(tmp) < 1500:
            raise RuntimeError("Extrait vide pour " + item["fname"])
        shutil.copyfile(tmp, os.path.join(RAW, item["fname"]))
        log("Installe", item["fname"], ":", os.path.getsize(tmp), "octets")
    with open(LIB, "w", encoding="utf-8") as f:
        f.write(LIB_CONTENT)
    with open(CREDITS, "r", encoding="utf-8") as f:
        credits = f.read()
    src_lines = [
        "Source des trois mots (زَائِد, نَاقِص, يُسَاوِي) : **Arabic Speech Corpus** de Nawar Halabi",
        "(<https://en.arabicspeechcorpus.com/>), licence **CC BY 4.0**",
        "(<https://creativecommons.org/licenses/by/4.0/>).",
        "Enregistrement d'un locuteur arabe natif en arabe standard (MSA).",
        "",
    ]
    for item in choices:
        src_lines.append("- `{}` — {} ({}) : extrait de `{}` (dossier `{}`), de {:.2f} s a {:.2f} s.".format(
            item["fname"], item["arabic"], item["key"], item["wav_name"], item["folder"], item["start"], item["end"]))
    src_lines.append("")
    src_lines.append("Les cinq mots des operations ont maintenant un enregistrement libre. L'application utilise la voix arabe du telephone (TTS) en repli si un son manque.")
    new_note = "\n".join(src_lines)
    old_note = "Mots sans enregistrement libre trouvés (Wikimedia Commons / Lingua Libre) : زَائِد (plus), نَاقِص (moins), يُسَاوِي (égale). Pour ces trois mots, l'application utilise encore la voix arabe du téléphone (TTS) en repli."
    if old_note in credits:
        credits = credits.replace(old_note, new_note)
    else:
        credits = credits.rstrip() + "\n\n" + new_note + "\n"
    old_consigne = "## Consignes\n\nAucun enregistrement validé pour l'instant. L'application utilise la voix arabe du téléphone (TTS) en repli."
    new_consigne = "## Consignes\n\nLa voix arabe du téléphone (TTS) reste un repli si un son manque."
    credits = credits.replace(old_consigne, new_consigne)
    with open(CREDITS, "w", encoding="utf-8") as f:
        f.write(credits)


def download_archive():
    size = os.path.getsize(ZIP) if os.path.isfile(ZIP) else 0
    if size >= EXPECTED:
        log("Archive deja telechargee :", size, "octets")
        return
    for attempt in range(1, 41):
        size = os.path.getsize(ZIP) if os.path.isfile(ZIP) else 0
        if size >= EXPECTED:
            break
        if size == 0 and os.path.isfile(ZIP):
            os.remove(ZIP)
        log("Telechargement (essai {}) : {} octets deja la".format(attempt, size))
        rc = subprocess.run([
            "curl", "-L", "-C", "-", "--connect-timeout", "30", "--max-time", "600",
            "--speed-limit", "20000", "--speed-time", "30", "-o", ZIP, URL,
        ]).returncode
        new_size = os.path.getsize(ZIP) if os.path.isfile(ZIP) else 0
        log("  code curl", rc, "| taille", new_size, "octets /", EXPECTED)
        if new_size >= EXPECTED or (rc == 0 and new_size > 500000000):
            break
        if new_size <= size and os.path.isfile(ZIP):
            log("  pas de progression : on repart de zero")
            os.remove(ZIP)
        time.sleep(3)
    size = os.path.getsize(ZIP) if os.path.isfile(ZIP) else 0
    if size < 500000000:
        raise RuntimeError("Telechargement incomplet : {} octets".format(size))
    log("Archive :", size, "octets")


def run():
    os.makedirs(WORK, exist_ok=True)
    installed = 0
    try:
        download_archive()
        extract_dir = os.path.join(WORK, "x")
        if not os.path.isdir(extract_dir) or not os.listdir(extract_dir):
            os.makedirs(extract_dir, exist_ok=True)
            with zipfile.ZipFile(ZIP) as zf:
                log("Fichiers dans l'archive :", len(zf.namelist()))
                zf.extractall(extract_dir)
            log("Archive extraite.")
        wavs = {}
        textgrids = []
        for dirpath, _dirs, files in os.walk(extract_dir):
            for name in files:
                low = name.lower()
                full = os.path.join(dirpath, name)
                if low.endswith(".wav"):
                    wavs.setdefault(os.path.splitext(name)[0].lower(), full)
                elif low.endswith(".textgrid"):
                    textgrids.append(full)
        log("Fichiers wav :", len(wavs), "| TextGrid :", len(textgrids))
        occs = {key: [] for key, _f, _a in TARGETS}
        tgt_norm = {key: normalize(ar) for key, _f, ar in TARGETS}
        raw_freq = Counter()
        parsed = 0
        for tg in textgrids:
            base = os.path.splitext(os.path.basename(tg))[0].lower()
            wav = wavs.get(base)
            try:
                tiers = parse_textgrid(tg)
            except Exception as exc:
                log("Erreur TextGrid", os.path.basename(tg), exc)
                continue
            if tiers:
                parsed += 1
            for tname, ints in tiers:
                if "word" not in tname.lower():
                    continue
                for a, b, tx in ints:
                    if not tx.strip():
                        continue
                    tok = tx.strip()
                    raw_freq[tok] += 1
                    nt = normalize(tok)
                    nb = bw_to_arabic(tok)
                    for key, _fn, ar in TARGETS:
                        if nt == tgt_norm[key] or nb == tgt_norm[key]:
                            dur = b - a
                            if dur < 0.15 or dur > 3.0:
                                continue
                            exact = strip_marks(tok) == ar
                            score = (2.0 if exact else 0.0) - abs(dur - 0.7)
                            occs[key].append({
                                "key": key, "arabic": ar, "score": score,
                                "start": a, "end": b, "text": tok,
                                "wav": wav, "wav_name": os.path.basename(wav) if wav else "?",
                                "folder": os.path.basename(os.path.dirname(wav)) if wav else "?",
                                "tier": tname, "exact": exact, "dur": dur,
                            })
        log("TextGrid lus avec intervalles :", parsed, "| mots uniques :", len(raw_freq))
        for key, _fn, ar in TARGETS:
            items = sorted(occs[key], key=lambda o: -o["score"])
            log("")
            log("Mot {} ({}) : {} occurrence(s)".format(ar, key, len(items)))
            for item in items[:8]:
                log("  {} | {} | {:.2f}-{:.2f} s | score {:.2f} | {} | {}".format(
                    item["wav_name"], item["folder"], item["start"], item["end"], item["score"],
                    item["text"], "exact" if item["exact"] else "normalise"))
            tn = tgt_norm[key]
            close = []
            for tok, count in raw_freq.items():
                w = bw_to_arabic(tok) or normalize(tok)
                if not w or " " in w:
                    continue
                d = edit_distance(w, tn)
                if d <= 2:
                    close.append((d, -count, w, tok, count))
            close.sort()
            log("  Voisins : " + ", ".join("{} ({} x{})".format(w, tok, c) for _d, _c, w, tok, c in close[:12]))
            pats = {"plus": ["zA", "zaA", "zAy"], "moins": ["nAq", "naAq"], "egal": ["sAw", "sw", "sy" ]}[key]
            sub = [(tok, c) for tok, c in raw_freq.items() if any(p in tok for p in pats)]
            sub.sort(key=lambda x: -x[1])
            log("  Sous-chaines : " + ", ".join("{} x{}".format(tok, c) for tok, c in sub[:20]))
        choices = []
        missing = []
        for key, fname, ar in TARGETS:
            items = [o for o in sorted(occs[key], key=lambda o: -o["score"]) if o["wav"] and os.path.isfile(o["wav"])]
            if items:
                c = dict(items[0])
                c["fname"] = fname
                choices.append(c)
            else:
                missing.append(ar)
        if len(choices) == 3:
            install(choices)
            log("")
            log("INSTALLE : les 3 sons sont dans app/src/main/res/raw.")
            installed = 1
        else:
            log("")
            log("NON INSTALLE : mots introuvables :", ", ".join(missing))
    except Exception:
        log("ERREUR :")
        log(traceback.format_exc())
        installed = 0
    lines.insert(0, "# Extraction des mots des operations\n")
    lines.append("")
    lines.append("Resultat : " + ("3 sons installes." if installed else "aucune installation."))
    with open(REPORT, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    out = os.environ.get("GITHUB_OUTPUT")
    if out:
        with open(out, "a", encoding="utf-8") as f:
            f.write("installed={}\n".format(installed))
    return 0


if __name__ == "__main__":
    sys.exit(run())
