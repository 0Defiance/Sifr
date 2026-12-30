#!/usr/bin/env python3
"""Sonde Tatoeba : phrases arabes contenant زائد, ناقص, يساوي et leur audio."""
import json
import urllib.parse
import urllib.request

OUT = "AUDIO_SOURCES4_REPORT.md"
WORDS = ["زائد", "ناقص", "يساوي"]
lines = ["# Sonde 4 : Tatoeba", ""]


def get(url, timeout=40):
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0 SifrBot/1.0 (audio source probe)"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()


for word in WORDS:
    lines.append("## " + word)
    params = urllib.parse.urlencode({"from": "ara", "query": word, "orphans": "no", "unapproved": "no", "sort": "relevance", "page": "1"})
    try:
        data = json.loads(get("https://tatoeba.org/en/api_v0/search?" + params).decode("utf-8", "replace"))
        results = data.get("results", [])
        with_audio = [s for s in results if s.get("audios")]
        lines.append("resultats : {} | avec audio : {}".format(len(results), len(with_audio)))
        shown = 0
        for s in with_audio:
            sid = s.get("id")
            audio = s["audios"][0]
            user = (audio.get("user") or {}).get("username")
            lines.append("- #{} : {} | audio par {} | https://audio.tatoeba.org/sentences/ara/{}.mp3".format(sid, s.get("text"), user, sid))
            shown += 1
            if shown >= 15:
                break
        if with_audio:
            sid = with_audio[0].get("id")
            try:
                url = "https://audio.tatoeba.org/sentences/ara/{}.mp3".format(sid)
                req = urllib.request.Request(url, method="HEAD", headers={"User-Agent": "Mozilla/5.0 SifrBot/1.0"})
                with urllib.request.urlopen(req, timeout=25) as resp:
                    lines.append("  test audio #{} : HTTP {} | {} octets | {}".format(sid, resp.status, resp.headers.get("Content-Length"), resp.headers.get("Content-Type")))
            except Exception as exc:
                lines.append("  test audio #{} : ERREUR {}".format(sid, str(exc)[:120]))
        if not with_audio and results:
            sample = results[0]
            lines.append("  exemple resultat cles : " + ", ".join(sample.keys()))
    except Exception as exc:
        lines.append("ERREUR " + str(exc)[:160])
    lines.append("")

with open(OUT, "w", encoding="utf-8") as handle:
    handle.write("\n".join(lines) + "\n")
print("\n".join(lines))
