#!/usr/bin/env python3
"""Diagnostic : chercher File:Ar-<mot>.ogg/.wav sur Wikimedia Commons."""
import json
import urllib.parse
import urllib.request

UA = {"User-Agent": "SifrAudioScript/1.0 (https://github.com/0Defiance/Sifr)"}
WORDS = ["زائد", "ناقص", "في", "على", "يساوي"]
lines = []


def fetch(url, params):
    full = url + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(full, headers=UA)
    with urllib.request.urlopen(req, timeout=20) as r:
        return json.loads(r.read().decode("utf-8", "replace"))


api = "https://commons.wikimedia.org/w/api.php"
for word in WORDS:
    lines.append("## " + word)
    titles = ["File:Ar-%s%s" % (word, ext) for ext in (".ogg", ".wav", ".oga", ".mp3")]
    try:
        d = fetch(api, {"action": "query", "titles": "|".join(titles),
                         "prop": "imageinfo", "iiprop": "url|size|extmetadata", "format": "json"})
        for p in d.get("query", {}).get("pages", {}).values():
            if "imageinfo" in p:
                ii = p["imageinfo"][0]
                lic = ii.get("extmetadata", {}).get("LicenseShortName", {}).get("value", "?")
                lines.append("- TROUVE %s | %s | %s octets | %s" % (p["title"], lic, ii.get("size"), ii["url"][:120]))
            elif p.get("missing") is not None:
                lines.append("- absent %s" % p.get("title"))
    except Exception as e:
        lines.append("- ERREUR titres: %r" % e)
    try:
        d = fetch(api, {"action": "query", "list": "search", "srnamespace": 6, "srlimit": 10,
                         "srsearch": 'intitle:"Ar-%s"' % word, "format": "json"})
        lines.append("- recherche: %s" % [x["title"] for x in d.get("query", {}).get("search", [])])
    except Exception as e:
        lines.append("- ERREUR recherche: %r" % e)

lines.append("")
lines.append("Python OK")
with open("AUDIO_REPORT.md", "w", encoding="utf-8") as f:
    f.write("# Rapport audio\n\n" + "\n".join(lines) + "\n")
print("rapport ecrit")
