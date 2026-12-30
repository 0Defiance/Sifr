#!/usr/bin/env python3
"""Verifie l'endpoint de recherche HF et liste les fichiers Parquet de Common Voice arabe."""
import json
import urllib.parse
import urllib.request

OUT = "AUDIO_SOURCES6_REPORT.md"
DS = "MohamedRashad/common-voice-18-arabic"
lines = ["# Sonde 6 : recherche HF et Parquet Common Voice", ""]


def log(text):
    lines.append(text)
    print(text)
    with open(OUT, "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines) + "\n")


def get_json(url, timeout=25):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrBot/1.0 (audio probe)"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8", "replace"))


log("## Test de la recherche (mots courants et cibles) sur train")
for word in ["الله", "خمسة", "الكتاب", "يساوي", "ناقص", "زائد"]:
    params = urllib.parse.urlencode({"dataset": DS, "config": "default", "split": "train", "query": word, "offset": 0, "length": 3})
    try:
        res = get_json("https://datasets-server.huggingface.co/search?" + params, timeout=25)
        rows = res.get("rows", [])
        log("{} : {} resultat(s)".format(word, res.get("num_rows_total")))
        for row in rows[:3]:
            rr = row.get("row", {})
            log("  - " + str(rr.get("sentence") or rr.get("text") or list(rr.keys()))[:160])
    except Exception as exc:
        log("{} : ERREUR {}".format(word, str(exc)[:140]))

log("")
log("## Fichiers du depot (taille)")
try:
    tree = get_json("https://huggingface.co/api/datasets/{}/tree/main?recursive=true".format(DS), timeout=25)
    total = sum(int(item.get("size") or 0) for item in tree)
    log("nb fichiers : {} | total : {:.1f} Mo".format(len(tree), total / 1e6))
    for item in tree[:40]:
        log("  {} | {:.1f} Mo".format(item.get("path"), (item.get("size") or 0) / 1e6))
except Exception as exc:
    log("ERREUR tree : " + str(exc)[:140])

log("")
log("## Autres miroirs : fichiers") 
for other in ["ahmedafaneh/common-voice-18-arabic", "ahmadsamirtarjama/arabic_common_voice_22_0_ar_train", "Geehuzze/common_voice_17_0_arabic_cleaned"]:
    try:
        tree = get_json("https://huggingface.co/api/datasets/{}/tree/main?recursive=true".format(other), timeout=25)
        total = sum(int(item.get("size") or 0) for item in tree)
        log("{} : {} fichiers | {:.1f} Mo | exemples : {}".format(other, len(tree), total / 1e6, ", ".join(item.get("path", "") for item in tree[:5])))
    except Exception as exc:
        log("{} : ERREUR {}".format(other, str(exc)[:140]))
log("fin")
