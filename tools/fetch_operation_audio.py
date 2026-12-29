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
import urllib.parse
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RAW = os.path.join(ROOT, "app", "src", "main", "res", "raw")
UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}

WORDS = [
    ("16", "زائد"),
    ("17", "ناقص"),
    ("18", "في"),
    ("19", "على"),
    ("20", "يساوي"),
]


def get_json(url, params):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode("utf-8"))


def find_audio(word):
    """Cherche un enregistrement Lingua Libre du mot et renvoie son nom de fichier."""
    data = get_json("https://lingualibre.org/api.php", {
        "action": "wbsearchentities", "search": word, "language": "ar",
        "uselang": "ar", "type": "item", "limit": 10, "format": "json",
    })
    ids = [x["id"] for x in data.get("search", [])]
    if not ids:
        return None
    entities = get_json("https://lingualibre.org/api.php", {
        "action": "wbgetentities", "ids": "|".join(ids[:10]),
        "props": "claims", "format": "json",
    })
    found = []
    for ent in entities.get("entities", {}).values():
        for claims in ent.get("claims", {}).values():
            for c in claims:
                try:
                    val = c["mainsnak"]["datavalue"]["value"]
                except (KeyError, TypeError):
                    continue
                if isinstance(val, str) and val.lower().endswith((".wav", ".ogg", ".oga", ".mp3", ".flac")):
                    found.append(val.removeprefix("File:").replace("_", " "))
    if not found:
        return None
    # Preferer une prise de son en arabe (ara).
    found.sort(key=lambda n: 0 if "(ara)" in n else 1)
    return found[0]


def download(filename, dest):
    info = get_json("https://commons.wikimedia.org/w/api.php", {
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
    credits = ["## Mots des operations (hors ligne)", ""]
    with tempfile.TemporaryDirectory() as tmp:
        for vid, word in WORDS:
            print("Recherche :", word)
            filename = find_audio(word)
            if not filename:
                print("ERREUR : aucun enregistrement trouve pour", word)
                return 1
            print("  trouve :", filename)
            src = os.path.join(tmp, "src_" + vid)
            lic, artist = download(filename, src)
            out = os.path.join(RAW, "ar_vocab_" + vid + ".wav")
            subprocess.run([
                "ffmpeg", "-y", "-hide_banner", "-loglevel", "error", "-i", src,
                "-ac", "1", "-ar", "16000", "-c:a", "pcm_s16le", out,
            ], check=True)
            credits.append("- %s : `%s` (%s)" % (word, filename, lic))
            print("  OK :", out)
    with open(os.path.join(ROOT, "AUDIO_CREDITS_WORDS.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(credits) + "\n")
    print("Credits ecrits dans AUDIO_CREDITS_WORDS.md")
    if os.environ.get("SKIP_BUILD") == "1":
        return 0
    gradlew = os.path.join(ROOT, "gradlew")
    os.chmod(gradlew, 0o755)
    return subprocess.call([gradlew, "assembleDebug", "--console=plain"], cwd=ROOT)


if __name__ == "__main__":
    sys.exit(main())

# relance
