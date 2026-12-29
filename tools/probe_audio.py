#!/usr/bin/env python3
"""Diagnostic : teste les sources en ligne pour les 5 mots des operations.
Ecrit le resultat dans AUDIO_REPORT.md.
"""
import json
import traceback
import urllib.parse
import urllib.request

UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}
WORDS = ["زائد", "ناقص", "في", "على", "يساوي"]
lines = []


def fetch(url, params):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=20) as r:
        body = r.read().decode("utf-8", "replace")
        return r.status, body


def log(*a):
    lines.append(" ".join(str(x) for x in a))


for word in WORDS:
    log("##", word)
    # 1. Lingua Libre Wikibase
    try:
        st, body = fetch("https://lingualibre.org/api.php", {
            "action": "wbsearchentities", "search": word, "language": "ar",
            "uselang": "ar", "type": "item", "limit": 5, "format": "json",
        })
        log("LL status", st, "body", body[:400].replace("\n", " "))
    except Exception:
        log("LL ERROR", traceback.format_exc().replace("\n", " | ")[:400])
    # 2. Commons search Lingua Libre
    try:
        st, body = fetch("https://commons.wikimedia.org/w/api.php", {
            "action": "query", "list": "search", "srnamespace": 6, "srlimit": 5,
            "srsearch": 'intitle:"LL-Q" ' + word, "format": "json",
        })
        try:
            titles = [x["title"] for x in json.loads(body).get("query", {}).get("search", [])]
        except Exception:
            titles = ["parse err"]
        log("Commons LL status", st, "titles", titles)
    except Exception:
        log("Commons LL ERROR", traceback.format_exc().replace("\n", " | ")[:400])
    # 3. Commons search simple
    try:
        st, body = fetch("https://commons.wikimedia.org/w/api.php", {
            "action": "query", "list": "search", "srnamespace": 6, "srlimit": 5,
            "srsearch": word + " filetype:audio", "format": "json",
        })
        try:
            titles = [x["title"] for x in json.loads(body).get("query", {}).get("search", [])]
        except Exception:
            titles = ["parse err"]
        log("Commons simple status", st, "titles", titles)
    except Exception:
        log("Commons simple ERROR", traceback.format_exc().replace("\n", " | ")[:400])

lines.append("")
lines.append("Python OK")
with open("AUDIO_REPORT.md", "w", encoding="utf-8") as f:
    f.write("# Rapport audio\n\n" + "\n\n".join(lines) + "\n")
print("rapport ecrit")

# v2
