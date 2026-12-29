#!/usr/bin/env python3
"""Telecharge les 5 mots des operations depuis Lingua Libre (Wikimedia Commons),
les convertit en WAV dans app/src/main/res/raw, puis lance assembleDebug.

Usage : python3 tools/fetch_operation_audio.py
Variable SKIP_BUILD=1 : ne pas lancer Gradle (utilise par GitHub Actions).
"""
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unicodedata
import urllib.parse
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RAW = os.path.join(ROOT, "app", "src", "main", "res", "raw")
UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}
API = "https://commons.wikimedia.org/w/api.php"

WORDS = [
    ("16", "زائد"),
    ("17", "ناقص"),
    ("18", "في"),
    ("19", "على"),
    ("20", "يساوي"),
]
AUDIO_EXT = (".wav", ".ogg", ".oga", ".mp3", ".flac")
CATEGORIES = [
    "Category:Lingua Libre pronunciation-ara",
    "Category:Arabic pronunciation",
]


def get_json(url, params):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode("utf-8"))


def strip_marks(text):
    """Enleve les harakat pour comparer les mots."""
    return "".join(c for c in unicodedata.normalize("NFD", text) if unicodedata.category(c) != "Mn")


def all_category_files():
    titles = []
    for cat in CATEGORIES:
        cont = {}
        while True:
            params = {
                "action": "query", "list": "categorymembers", "cmtitle": cat,
                "cmtype": "file", "cmlimit": 500, "format": "json",
            }
            params.update(cont)
            d = get_json(API, params)
            titles += [m["title"] for m in d.get("query", {}).get("categorymembers", [])]
            if "continue" in d:
                cont = d["continue"]
            else:
                break
        print("Categorie lue :", cat, len(titles))
    return titles


def find_audio(word, titles):
    """Cherche un fichier dont le nom se termine par -<mot>.wav (ou .ogg)."""
    target = strip_marks(word)
    candidates = []
    for title in titles:
        name = title[5:] if title.startswith("File:") else title
        low = name.lower()
        if not low.endswith(AUDIO_EXT):
            continue
        stem = low.rsplit(".", 1)[0]
        tail = strip_marks(stem.rsplit("-", 1)[-1])
        if tail == target:
            score = 0 if "(ara)" in name else 1
            candidates.append((score, len(name), name))
    if not candidates:
        return None
    candidates.sort()
    return candidates[0][2]


def download(filename, dest):
    info = get_json(API, {
        "action": "query", "titles": "File:" + filename, "prop": "imageinfo",
        "iiprop": "url|extmetadata", "format": "json",
    })
    page = next(iter(info["query"]["pages"].values()))
    if "imageinfo" not in page:
        raise RuntimeError("fichier absent de Commons : " + filename)
    ii = page["imageinfo"][0]
    meta = ii.get("extmetadata", {})
    req = urllib.request.Request(ii["url"], headers=UA)
    with urllib.request.urlopen(req, timeout=120) as r, open(dest, "wb") as f:
        shutil.copyfileobj(r, f)
    license_name = meta.get("LicenseShortName", {}).get("value", "?")
    artist = meta.get("Artist", {}).get("value", "?")
    return license_name, artist


def main():
    if not shutil.which("ffmpeg"):
        print("ffmpeg manquant : sudo apt-get update && sudo apt-get install -y ffmpeg")
        return 1
    os.makedirs(RAW, exist_ok=True)
    titles = all_category_files()
    credits = ["## Mots des operations (hors ligne)", ""]
    report = ["# Rapport de telechargement", "", "Fichiers vus : %d" % len(titles), ""]
    missing = []
    with tempfile.TemporaryDirectory() as tmp:
        for vid, word in WORDS:
            print("Recherche :", word)
            filename = find_audio(word, titles)
            if not filename:
                print("ERREUR : aucun enregistrement trouve pour", word)
                report.append("- %s : ABSENT" % word)
                credits.append("- %s : non enregistre" % word)
                missing.append(word)
                continue
            print("  trouve :", filename)
            src = os.path.join(tmp, "src_" + vid)
            lic, artist = download(filename, src)
            out = os.path.join(RAW, "ar_vocab_" + vid + ".wav")
            subprocess.run([
                "ffmpeg", "-y", "-hide_banner", "-loglevel", "error", "-i", src,
                "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", out,
            ], check=True)
            credits.append("- %s : `%s` (%s)" % (word, filename, lic))
            report.append("- %s : %s (%s)" % (word, filename, lic))
            print("  OK :", out)
    with open(os.path.join(ROOT, "AUDIO_CREDITS_WORDS.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(credits) + "\n")
    with open(os.path.join(ROOT, "AUDIO_FETCH_REPORT.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(report) + "\n")
    print("Credits ecrits dans AUDIO_CREDITS_WORDS.md")
    if missing:
        print("Mots absents :", ", ".join(missing))
        return 2
    if os.environ.get("SKIP_BUILD") == "1":
        return 0
    gradlew = os.path.join(ROOT, "gradlew")
    os.chmod(gradlew, 0o755)
    return subprocess.call([gradlew, "assembleDebug", "--console=plain"], cwd=ROOT)


if __name__ == "__main__":
    sys.exit(main())
