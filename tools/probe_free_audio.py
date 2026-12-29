#!/usr/bin/env python3
"""Sonde les sources audio libres pour les mots des operations."""
import html as htmlmod
import json
import re
import urllib.parse
import urllib.request

OUT = []

def add(s):
    print(s, flush=True)
    OUT.append(s)

def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrAudioResearch/1.0 (github actions)"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read().decode("utf-8", "replace")

WORDS = ["زائد", "ناقص", "يساوي"]
HARAKAT = ["زَائِد", "نَاقِص", "يُسَاوِي"]

add("# Sources audio libres - rapport")
add("")

add("## 1. Wikimedia Commons - recherche audio")
for w in WORDS + HARAKAT:
    try:
        q = urllib.parse.urlencode({
            "action": "query", "list": "search",
            "srsearch": 'filetype:audio "%s"' % w,
            "srlimit": "20", "format": "json",
        })
        d = json.loads(get("https://commons.wikimedia.org/w/api.php?" + q))
        hits = [h["title"] for h in d.get("query", {}).get("search", [])]
        add("- %s : %s" % (w, hits if hits else "aucun"))
    except Exception as e:
        add("- %s : erreur %s" % (w, e))
add("")

add("## 2. Wiktionnaire arabe")
for w in WORDS:
    try:
        q = urllib.parse.urlencode({"action": "parse", "page": w, "prop": "wikitext", "format": "json"})
        d = json.loads(get("https://ar.wiktionary.org/w/api.php?" + q))
        txt = d.get("parse", {}).get("wikitext", {}).get("*", "")
        files = re.findall(r"([^\s|]+\.[Oo][Gg][Gg])", txt)
        add("- %s : %s" % (w, files if files else "aucun fichier audio"))
    except Exception as e:
        add("- %s : erreur %s" % (w, e))
add("")

add("## 3. Hugging Face - datasets arabe")
try:
    d = json.loads(get("https://huggingface.co/api/datasets?search=arabic&limit=200"))
    keys = ("word", "speech", "audio", "voice", "pronunc", "lexicon", "isolated", "digits", "letter")
    names = [x.get("id", "") for x in d if any(k in x.get("id", "").lower() for k in keys)]
    for n in names:
        add("- %s" % n)
except Exception as e:
    add("erreur %s" % e)
add("")

add("## 4. OpenSLR 33 - Arabic Speech Corpus")
try:
    page = get("https://www.openslr.org/33/")
    txt = re.sub(r"<[^>]+>", " ", htmlmod.unescape(page))
    txt = re.sub(r"\s+", " ", txt).strip()
    add(txt[:2500])
    links = re.findall(r'href="([^"]+)"', page)
    add("")
    add("Liens : " + ", ".join(l for l in links if ".zip" in l or ".tar" in l or "tgz" in l))
except Exception as e:
    add("erreur %s" % e)
add("")

open("AUDIO_SOURCES_REPORT.md", "w", encoding="utf-8").write("\n".join(OUT) + "\n")
print("Rapport ecrit")
