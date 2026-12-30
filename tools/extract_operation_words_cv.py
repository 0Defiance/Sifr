#!/usr/bin/env python3
"""Cherche زائد, ناقص, يساوي dans Common Voice arabe (Parquet Hugging Face),
decoupe le mot par alignement force wav2vec2, et installe les sons."""
import json
import os
import subprocess
import sys
import time
import traceback
import urllib.parse
import urllib.request

import pyarrow.parquet as pq

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
RAW = os.path.join(ROOT, "app", "src", "main", "res", "raw")
LIB = os.path.join(ROOT, "app", "src", "main", "java", "com", "sifr", "app", "data", "AudioLibrary.kt")
CREDITS = os.path.join(ROOT, "AUDIO_CREDITS.md")
WORK = "/tmp/cv"
DS = "MohamedRashad/common-voice-18-arabic"
MODEL_NAME = "jonatasgrosman/wav2vec2-large-xlsr-53-arabic"

TARGETS = [
    ("plus", "ar_vocab_16.wav", "زائد"),
    ("moins", "ar_vocab_17.wav", "ناقص"),
    ("egal", "ar_vocab_20.wav", "يساوي"),
]


def log(*parts):
    text = " ".join(str(p) for p in parts)
    print(text)


def get_json(url, timeout=30):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrBot/1.0"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8", "replace"))


DIACRITICS = "\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652\u0653\u0654\u0655\u0656\u0657\u0658\u0659\u065a\u065b\u065c\u065d\u065e\u065f\u0670\u06d6\u06d7\u06d8\u06d9\u06da\u06db\u06dc\u06dd\u06de\u06df\u06e0\u06e1\u06e2\u06e3\u06e4\u06e5\u06e6\u06e7\u06e8\u06e9\u06ea\u06eb\u06ec\u06ed\u0640"


def normalize(s):
    s = "".join(ch for ch in s if ch not in DIACRITICS)
    for a, b in [("أ", "ا"), ("إ", "ا"), ("آ", "ا"), ("ٱ", "ا"), ("ئ", "ي"), ("ؤ", "و"), ("ى", "ي"), ("ة", "ه")]:
        s = s.replace(a, b)
    words = []
    for token in s.split():
        clean = "".join(ch for ch in token if "\u0621" <= ch <= "\u064a")
        if clean:
            words.append(clean)
    return words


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
 * Les mots زائد (16), ناقص (17) et يساوي (20) viennent de Common Voice (Mozilla, CC0).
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


def download_file(url, dest, expected):
    if os.path.isfile(dest) and (expected == 0 or os.path.getsize(dest) >= expected):
        return
    for attempt in range(1, 15):
        size = os.path.getsize(dest) if os.path.isfile(dest) else 0
        if expected and size >= expected:
            return
        rc = subprocess.run([
            "curl", "-L", "-C", "-", "--connect-timeout", "30", "--max-time", "600",
            "--speed-limit", "20000", "--speed-time", "30", "-o", dest, url,
        ]).returncode
        new_size = os.path.getsize(dest) if os.path.isfile(dest) else 0
        log("  dl {} : code {} | {:.1f}/{:.1f} Mo".format(os.path.basename(dest), rc, new_size / 1e6, expected / 1e6))
        if expected and new_size >= expected:
            return
        if rc == 0 and expected == 0:
            return
        if new_size <= size and os.path.isfile(dest):
            os.remove(dest)
        time.sleep(3)
    raise RuntimeError("Telechargement incomplet : " + dest)


def ffmpeg_cut(src, start, end, out):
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


def audio_to_wav16(raw_bytes, out):
    tmp = out + ".bin"
    with open(tmp, "wb") as handle:
        handle.write(raw_bytes)
    subprocess.run([
        "ffmpeg", "-y", "-hide_banner", "-loglevel", "error",
        "-i", tmp, "-ar", "16000", "-ac", "1", "-c:a", "pcm_s16le", out,
    ], check=True)
    os.remove(tmp)


def install(choices):
    for item in choices:
        subprocess.run(["ffmpeg", "-y", "-hide_banner", "-loglevel", "error", "-i", item["clip"], "-ar", "16000", "-ac", "1", "-c:a", "pcm_s16le", os.path.join(RAW, item["fname"])], check=True)
        log("Installe", item["fname"], ":", os.path.getsize(os.path.join(RAW, item["fname"])), "octets")
    with open(LIB, "w", encoding="utf-8") as f:
        f.write(LIB_CONTENT)
    with open(CREDITS, "r", encoding="utf-8") as f:
        credits = f.read()
    src_lines = [
        "Source des trois mots (زَائِد, نَاقِص, يُسَاوِي) : **Mozilla Common Voice** (arabe),",
        "enregistrements de locuteurs natifs, licence **CC0** (<https://commonvoice.mozilla.org/>).",
        "Le mot est decoupe dans une phrase lue par un locuteur (alignement automatique).",
        "",
    ]
    for item in choices:
        src_lines.append("- `{}` — {} ({}) : phrase « {} », locuteur {}, de {:.2f} s a {:.2f} s.".format(
            item["fname"], item["arabic"], item["key"], item["sentence"], item["client"], item["start"], item["end"]))
    src_lines.append("")
    src_lines.append("Les cinq mots des operations ont maintenant un enregistrement libre. L'application utilise la voix arabe du telephone (TTS) en repli si un son manque.")
    new_note = "\n".join(src_lines)
    old_note = "Mots sans enregistrement libre trouvés (Wikimedia Commons / Lingua Libre) : زَائِد (plus), نَاقِص (moins), يُسَاوِي (égale). Pour ces trois mots, l'application utilise encore la voix arabe du téléphone (TTS) en repli."
    if old_note in credits:
        credits = credits.replace(old_note, new_note)
    elif "**Mozilla Common Voice**" in credits:
        start = credits.find("**Mozilla Common Voice**")
        head_start = credits.rfind("\n### ", 0, start)
        head_start = head_start + 1 if head_start != -1 else start
        head_end = credits.find("\n", head_start)
        heading = credits[head_start:head_end] if head_end != -1 else "### Common Voice"
        end = credits.find("\n## ", start)
        if end == -1:
            end = len(credits)
        credits = credits[:head_start] + heading + "\n\n" + new_note + credits[end:]
    else:
        credits = credits.rstrip() + "\n\n" + new_note + "\n"
    cons = credits.find("\n## Consignes")
    if cons != -1:
        extra = credits.find("Source des trois mots", cons)
        if extra != -1:
            credits = credits[:extra].rstrip() + "\n"
    old_consigne = "## Consignes\n\nAucun enregistrement validé pour l'instant. L'application utilise la voix arabe du téléphone (TTS) en repli."
    new_consigne = "## Consignes\n\nLa voix arabe du téléphone (TTS) reste un repli si un son manque."
    credits = credits.replace(old_consigne, new_consigne)
    with open(CREDITS, "w", encoding="utf-8") as f:
        f.write(credits)


def main():
    os.makedirs(WORK, exist_ok=True)
    installed = 0
    try:
        import torch
        import torchaudio
        import soundfile as sf
        from transformers import Wav2Vec2ForCTC, Wav2Vec2Processor

        log("## Telechargement des Parquet Common Voice")
        tree = get_json("https://huggingface.co/api/datasets/{}/tree/main?recursive=true".format(DS))
        files = [item for item in tree if item.get("path", "").endswith(".parquet") and "invalidated" not in item.get("path", "")]
        log("fichiers :", len(files))
        local = []
        for item in files:
            path = item["path"]
            dest = os.path.join(WORK, os.path.basename(path))
            url = "https://huggingface.co/datasets/{}/resolve/main/{}?download=true".format(DS, urllib.parse.quote(path))
            download_file(url, dest, int(item.get("size") or 0))
            local.append(dest)

        log("")
        log("## Scan des transcriptions")
        tgt_norm = {key: normalize(ar)[0] for key, _f, ar in TARGETS}
        cands = {key: [] for key, _f, _a in TARGETS}
        total_rows = 0
        for path in local:
            pf = pq.ParquetFile(path)
            names = [f.name for f in pf.schema_arrow]
            cols = [c for c in ["sentence", "audio", "up_votes", "down_votes", "client_id", "path"] if c in names]
            for batch in pf.iter_batches(columns=cols, batch_size=128):
                for row in batch.to_pylist():
                    total_rows += 1
                    sentence = row.get("sentence") or ""
                    words = normalize(sentence)
                    if not (3 <= len(words) <= 9):
                        continue
                    if (row.get("down_votes") or 0) > 0:
                        continue
                    for key, _f, _a in TARGETS:
                        tn = tgt_norm[key]
                        if words.count(tn) != 1:
                            continue
                        if len(cands[key]) >= 25:
                            continue
                        audio = row.get("audio") or {}
                        raw = audio.get("bytes") if isinstance(audio, dict) else None
                        if not raw:
                            continue
                        cands[key].append({
                            "key": key, "arabic": _a, "sentence": sentence, "words": words,
                            "index": words.index(tn), "bytes": raw,
                            "client": str(row.get("client_id") or "?")[:8],
                            "up": row.get("up_votes") or 0, "down": row.get("down_votes") or 0,
                            "src": os.path.basename(row.get("path") or ""),
                        })
            log("  {} : {} lignes lues".format(os.path.basename(path), total_rows))
        log("Lignes lues :", total_rows)
        for key, _f, ar in TARGETS:
            log("Mot {} : {} phrase(s) candidate(s)".format(ar, len(cands[key])))
            for c in sorted(cands[key], key=lambda x: (0 if tgt_norm["egal"] in x["words"] else 1, len(x["words"]), -x["up"]))[:5]:
                log("  [{} mots] {} (up={}, down={}, {})".format(len(c["words"]), c["sentence"][:90], c["up"], c["down"], c["src"]))

        log("")
        log("## Alignement force et decoupage")
        proc = Wav2Vec2Processor.from_pretrained(MODEL_NAME)
        model = Wav2Vec2ForCTC.from_pretrained(MODEL_NAME).eval()
        vocab = proc.tokenizer.get_vocab()
        delim_id = vocab.get("|")
        blank_id = proc.tokenizer.pad_token_id if proc.tokenizer.pad_token_id is not None else 0
        log("vocab : {} tokens, delim={}, blank={}".format(len(vocab), delim_id, blank_id))

        def filter_words(words):
            out = []
            for w in words:
                kept = "".join(ch for ch in w if ch in vocab)
                if kept:
                    out.append(kept)
            return out

        def cut_from_candidate(cand, out):
            wav16 = os.path.join(WORK, "sentence16.wav")
            audio_to_wav16(cand["bytes"], wav16)
            words = filter_words(cand["words"])
            tn = tgt_norm[cand["key"]]
            if tn not in words:
                raise RuntimeError("mot cible absent apres filtrage vocab")
            target_index = words.index(tn)
            speech, sr = sf.read(wav16, dtype="float32")
            if speech.ndim > 1:
                speech = speech.mean(axis=1)
            duration = len(speech) / 16000.0
            inputs = proc(speech, sampling_rate=16000, return_tensors="pt").input_values
            with torch.no_grad():
                logits = model(inputs).logits
            log_probs = torch.log_softmax(logits, dim=-1)
            targets = []
            target_span = None
            for wi, w in enumerate(words):
                if wi > 0 and delim_id is not None:
                    targets.append(delim_id)
                start_i = len(targets)
                for ch in w:
                    targets.append(vocab[ch])
                if wi == target_index:
                    target_span = (start_i, len(targets))
            t = torch.tensor([targets], dtype=torch.int32)
            alignment, scores = torchaudio.functional.forced_align(log_probs, t, blank=blank_id)
            spans = torchaudio.functional.merge_tokens(alignment[0], scores[0].exp())
            nonblank = [s for s in spans if s.token != blank_id]
            log("    debug {} : {} tokens / {} cibles ; texte cible = {}".format(
                cand["key"], len(nonblank), len(targets), " ".join(proc.tokenizer.convert_ids_to_tokens([int(x) for x in alignment[0] if int(x) != blank_id])[:80])))
            if len(nonblank) != len(targets):
                raise RuntimeError("alignement {} tokens / {} cibles".format(len(nonblank), len(targets)))
            sf0 = nonblank[target_span[0]].start
            ef0 = nonblank[target_span[1] - 1].end
            total_frames = log_probs.shape[1]
            start = sf0 * duration / total_frames
            end = ef0 * duration / total_frames
            if end - start < 0.2 or end - start > 2.0:
                raise RuntimeError("duree du mot hors limites : {:.2f} s".format(end - start))
            ffmpeg_cut(wav16, start, end, out)
            return start, end, (" ".join(words), target_index)

        choices = []
        missing = []
        for key, fname, ar in TARGETS:
            ok = None
            ordered = sorted(cands[key], key=lambda x: (0 if tgt_norm["egal"] in x["words"] else 1, len(x["words"]), -x["up"]))[:8]
            for cand in ordered:
                out = os.path.join(WORK, "clip_" + fname)
                try:
                    start, end, dbg = cut_from_candidate(cand, out)
                    ok = dict(cand)
                    ok.update({"fname": fname, "start": start, "end": end, "clip": out})
                    log("OK {} : « {} » -> {:.2f}-{:.2f} s ({:.2f} s)".format(ar, cand["sentence"][:80], start, end, end - start))
                    break
                except Exception as exc:
                    log("  echec {} : {} | {}".format(ar, cand["sentence"][:60], str(exc)[:200]))
            if ok:
                choices.append(ok)
            else:
                missing.append(ar)
        if len(choices) == 3:
            install(choices)
            installed = 1
            log("INSTALLE : les 3 sons sont dans app/src/main/res/raw.")
        else:
            log("NON INSTALLE : mots sans extrait :", ", ".join(missing))
    except Exception:
        log("ERREUR :")
        log(traceback.format_exc())
        installed = 0
    out = os.environ.get("GITHUB_OUTPUT")
    if out:
        with open(out, "a", encoding="utf-8") as f:
            f.write("installed={}\n".format(installed))
    return 0


if __name__ == "__main__":
    sys.exit(main())
