#!/usr/bin/env python3
"""Diagnostic v5 : variantes des mots manquants et autres sources."""
import json
import urllib.parse
import urllib.request

UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}
MISSING = ["زائد", "ناقص", "يساوي", "يساوى", "زايد", "ناقصه", "يساوى"]
lines = []


def get_json(url, params):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.loads(r.read().decode("utf-8", "replace"))


api = "https://commons.wikimedia.org/w/api.php"
titles = []
cont = {}
while True:
    p = {"action": "query", "list": "categorymembers", "cmtitle": "Category:Lingua Libre pronunciation-ara",
         "cmtype": "file", "cmlimit": 500, "format": "json"}
    p.update(cont)
    d = get_json(api, p)
    titles += [m["title"] for m in d.get("query", {}).get("categorymembers", [])]
    if "continue" in d:
        cont = d["continue"]
    else:
        break
lines.append("total: %d" % len(titles))
for w in MISSING:
    hits = [t for t in titles if w in t]
    lines.append("contient %s : %s" % (w, hits[:8]))

# Wiktionnaire arabe
for w in ["زائد", "ناقص", "يساوي", "يساوى"]:
    for ext in (".ogg", ".wav", ".oga", ".mp3"):
        try:
            d = get_json("https://ar.wiktionary.org/w/api.php", {
                "action": "query", "titles": "File:Ar-%s%s" % (w, ext), "prop": "imageinfo", "format": "json"})
            for pg in d.get("query", {}).get("pages", {}).values():
                if "imageinfo" in pg:
                    lines.append("WIKT TROUVE %s" % pg["title"])
        except Exception as e:
            lines.append("wikt err %r" % e)
            break

# Hugging Face : jeux de donnees de mots arabes isoles
for q in ["arabic isolated words", "arabic words audio", "arabic speech commands", "arabic keyword spotting"]:
    try:
        req = urllib.request.Request("https://huggingface.co/api/datasets?search=" + urllib.parse.quote(q) + "&limit=10", headers=UA)
        with urllib.request.urlopen(req, timeout=20) as r:
            ds = [x["id"] for x in json.loads(r.read().decode())]
        lines.append("HF %s -> %s" % (q, ds[:10]))
    except Exception as e:
        lines.append("HF %s ERR %r" % (q, e))

lines.append("Python OK")
with open("AUDIO_REPORT.md", "w", encoding="utf-8") as f:
    f.write("# Rapport audio\n\n" + "\n".join(lines) + "\n")
print("ok")
