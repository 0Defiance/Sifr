#!/usr/bin/env python3
"""Sonde Lingua Libre, Commons et Hugging Face pour les 3 mots des operations."""
import json
import urllib.parse
import urllib.request

OUT = "AUDIO_SOURCES2_REPORT.md"
WORDS = ["زائد", "زائدة", "زائداً", "زائدًا", "ناقص", "ناقصة", "يساوي", "يساوى", "تساوي", "تساوى"]
lines = ["# Sonde 2 : Lingua Libre, Commons, Hugging Face", ""]


def get_json(url):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrBot/1.0 (audio source probe)"})
    with urllib.request.urlopen(req, timeout=25) as resp:
        return json.loads(resp.read().decode("utf-8", "replace"))


lines.append("## Recherche audio (Lingua Libre + Commons)")
for word in WORDS:
    for site, api in [("Lingua Libre", "https://lingualibre.org/w/api.php"), ("Commons", "https://commons.wikimedia.org/w/api.php")]:
        params = urllib.parse.urlencode({"action": "query", "list": "search", "srsearch": word, "srnamespace": "6", "srlimit": "10", "format": "json"})
        try:
            data = get_json(api + "?" + params)
            titles = [h["title"] for h in data.get("query", {}).get("search", [])]
            lines.append("- {} [{}] : {}".format(word, site, "; ".join(titles) if titles else "aucun"))
        except Exception as exc:
            lines.append("- {} [{}] : ERREUR {}".format(word, site, str(exc)[:120]))

lines.append("")
lines.append("## Jeux de donnees Hugging Face")
for query in ["common voice arabic", "arabic words audio", "arabic speech", "arabic single word", "arabic tts"]:
    url = "https://huggingface.co/api/datasets?search=" + urllib.parse.quote(query) + "&limit=15"
    try:
        data = get_json(url)
        items = []
        for ds in data:
            items.append("{} (gated={}, dl={})".format(ds.get("id"), ds.get("gated"), ds.get("downloads")))
        lines.append("- {} : {}".format(query, "; ".join(items) if items else "aucun"))
    except Exception as exc:
        lines.append("- {} : ERREUR {}".format(query, str(exc)[:120]))

with open(OUT, "w", encoding="utf-8") as handle:
    handle.write("\n".join(lines) + "\n")
print("\n".join(lines))
