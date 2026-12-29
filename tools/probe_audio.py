#!/usr/bin/env python3
"""Diagnostic v4 : categories Commons et API Lingua Libre."""
import json
import urllib.parse
import urllib.request

UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}
WORDS = ["زائد", "ناقص", "يساوي"]
lines = []


def get(url, params, raw=False):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=25) as r:
        body = r.read().decode("utf-8", "replace")
        return body if raw else json.loads(body)


api = "https://commons.wikimedia.org/w/api.php"
try:
    d = get(api, {"action": "query", "list": "allcategories", "acprefix": "Lingua Libre pronunciation", "aclimit": 20, "format": "json"})
    lines.append("categories LL: " + repr([c["*"].encode("unicode_escape").decode() for c in d.get("query", {}).get("allcategories", [])][:10]))
    cats = [c["*"] for c in d.get("query", {}).get("allcategories", [])]
    lines.append("raw count %d" % len(cats))
except Exception as e:
    lines.append("ERR allcategories %r" % e)
    cats = []

for t in ["Category:Lingua Libre pronunciation-ara", "Category:Arabic pronunciation", "Category:Arabic words with audio"]:
    try:
        d = get(api, {"action": "query", "titles": t, "prop": "categoryinfo", "format": "json"})
        p = next(iter(d["query"]["pages"].values()))
        lines.append("cat %s existe=%s info=%s" % (t, "missing" not in p, p.get("categoryinfo")))
    except Exception as e:
        lines.append("ERR cat %s %r" % (t, e))

for base in ["https://api.lingualibre.org/", "https://lingualibre.org/w/api.php", "https://lingualibre.org/api/"]:
    try:
        b = get(base, {"action": "query", "list": "search", "srsearch": "test", "format": "json"}, raw=True)
        lines.append("URL %s -> %s" % (base, b[:160].replace("\n", " ")))
    except Exception as e:
        lines.append("URL %s ERR %r" % (base, e))

# Recherche Commons dans toutes les langues, sans filtre audio, pour voir si les mots existent
for w in WORDS:
    try:
        d = get(api, {"action": "query", "list": "search", "srnamespace": 6, "srlimit": 8, "srsearch": w, "format": "json"})
        lines.append("rech %s -> %s" % (w, [x["title"] for x in d.get("query", {}).get("search", [])]))
    except Exception as e:
        lines.append("ERR rech %s %r" % (w, e))

lines.append("")
lines.append("Python OK")
with open("AUDIO_REPORT.md", "w", encoding="utf-8") as f:
    f.write("# Rapport audio\n\n" + "\n".join(lines) + "\n")
print("ok")
