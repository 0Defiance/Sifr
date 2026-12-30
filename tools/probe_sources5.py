#!/usr/bin/env python3
"""Recherche ciblee des 3 mots dans un miroir Common Voice arabe (rapport ecrit au fur et a mesure)."""
import json
import urllib.parse
import urllib.request

OUT = "AUDIO_SOURCES5_REPORT.md"
WORDS = ["يساوي", "ناقص", "زائد"]
DATASETS = ["MohamedRashad/common-voice-18-arabic"]
lines = ["# Sonde 5 : Common Voice arabe (recherche ciblee)", ""]


def log(text):
    lines.append(text)
    print(text)
    with open(OUT, "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines) + "\n")


def get_json(url, timeout=25):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrBot/1.0 (audio probe)"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8", "replace"))


log("debut")
for ds in DATASETS:
    log("### " + ds)
    try:
        info = get_json("https://datasets-server.huggingface.co/splits?dataset=" + urllib.parse.quote(ds, safe=""))
        splits = info.get("splits", [])
        log("splits : " + "; ".join("{}/{}".format(s.get("config"), s.get("split")) for s in splits[:12]))
    except Exception as exc:
        log("ERREUR splits : " + str(exc)[:160])
        continue
    for split in splits[:3]:
        config = split.get("config")
        name = split.get("split")
        for word in WORDS:
            params = urllib.parse.urlencode({"dataset": ds, "config": config, "split": name, "query": word, "offset": 0, "length": 5})
            try:
                res = get_json("https://datasets-server.huggingface.co/search?" + params, timeout=25)
                rows = res.get("rows", [])
                log("[{}/{}] {} : {} resultat(s)".format(config, name, word, res.get("num_rows_total")))
                for row in rows[:5]:
                    rr = row.get("row", {})
                    text = rr.get("sentence") or rr.get("text") or rr.get("transcript") or str(list(rr.keys()))
                    log("  - " + str(text)[:200])
            except Exception as exc:
                log("[{}/{}] {} : ERREUR {}".format(config, name, word, str(exc)[:140]))
log("fin")
