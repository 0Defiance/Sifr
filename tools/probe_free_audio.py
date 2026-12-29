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

def get(url, timeout=30):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrAudioResearch/1.0 (github actions)"})
    with urllib.request.urlopen(req, timeout=timeout) as r:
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

add("## 3. Hugging Face - recherche profonde des 3 mots")
CANDS = [
    "mohamedabdullah/Arabic-unique-words",
    "halabi2016/arabic_speech_corpus",
    "abdosah/arabic_speech_massive",
    "arbml/arabic_stop_words",
    "oddadmix/arabic-audio-collection-mostafa-mahmoud",
    "Salam1429/common_voice_Arabic_12.0_Augmented",
    "ayoubkiourouane/Arabic_common_voice_11_0",
    "abuelkhair-corpus/arabic_billion_words",
]
for ds in CANDS:
    add("### %s" % ds)
    try:
        d = json.loads(get("https://huggingface.co/api/datasets/%s" % ds, timeout=20))
        card = d.get("cardData") or {}
        add("licence : %s" % card.get("license"))
        add("tags : %s" % d.get("tags"))
        sib = [s.get("rfilename", "") for s in d.get("siblings", [])]
        add("fichiers (%d) : %s" % (len(sib), "; ".join(sib[:60])))
    except Exception as e:
        add("info erreur %s" % e)
    try:
        s = json.loads(get("https://datasets-server.huggingface.co/splits?dataset=%s" % ds, timeout=20))
        splits = s.get("splits", [])[:3]
        for sp in splits:
            cfg = sp.get("config")
            spl = sp.get("split")
            for w in WORDS:
                try:
                    url = ("https://datasets-server.huggingface.co/search?dataset=%s&config=%s&split=%s"
                           "&query=%s&offset=0&length=2") % (ds, urllib.parse.quote(cfg), urllib.parse.quote(spl), urllib.parse.quote(w))
                    r = json.loads(get(url, timeout=25))
                    rows = r.get("rows", [])
                    add("recherche %s [%s/%s] : %d resultat(s)" % (w, cfg, spl, len(rows)))
                    for row in rows:
                        add("  " + json.dumps(row.get("row", {}), ensure_ascii=False)[:400])
                except Exception as e:
                    add("recherche %s [%s/%s] : erreur %s" % (w, cfg, spl, str(e)[:120]))
    except Exception as e:
        add("splits erreur %s" % str(e)[:160])
    add("")

open("AUDIO_SOURCES_REPORT.md", "w", encoding="utf-8").write("\n".join(OUT) + "\n")
print("Rapport ecrit")
