#!/usr/bin/env python3
"""Sonde les datasets audio arabes publics (Common Voice, TTS) pour les 3 mots."""
import json
import urllib.parse
import urllib.request

OUT = "AUDIO_SOURCES3_REPORT.md"
WORDS = ["يساوي", "ناقص", "زائد"]
DATASETS = [
    "MohamedRashad/common-voice-18-arabic",
    "ahmedafaneh/common-voice-18-arabic",
    "ahmadsamirtarjama/arabic_common_voice_22_0_ar_train",
    "Geehuzze/common_voice_17_0_arabic_cleaned",
    "NeoBoy/arabic-tts-wav-24k",
    "PharynnxAI/arabic-merged-tts",
]
lines = ["# Sonde 3 : Common Voice et datasets audio", ""]


def get_json(url, timeout=60):
    req = urllib.request.Request(url, headers={"User-Agent": "SifrBot/1.0 (audio source probe)"})
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8", "replace"))


lines.append("## Recherche plein texte dans les jeux de donnees")
for ds in DATASETS:
    lines.append("### " + ds)
    try:
        info = get_json("https://datasets-server.huggingface.co/splits?dataset=" + urllib.parse.quote(ds, safe=""))
    except Exception as exc:
        lines.append("  splits : ERREUR " + str(exc)[:140])
        continue
    splits = info.get("splits", [])
    lines.append("  splits : " + "; ".join("{}/{}".format(s.get("config"), s.get("split")) for s in splits[:12]))
    tried = 0
    for split in splits:
        if tried >= 3:
            break
        tried += 1
        config = split.get("config")
        name = split.get("split")
        for word in WORDS:
            params = urllib.parse.urlencode({"dataset": ds, "config": config, "split": name, "query": word, "offset": 0, "length": 5})
            try:
                res = get_json("https://datasets-server.huggingface.co/search?" + params, timeout=50)
                total = res.get("num_rows_total")
                rows = res.get("rows", [])
                lines.append("  [{}] {} : {} resultat(s)".format(name, word, total))
                for row in rows[:5]:
                    rr = row.get("row", {})
                    text = rr.get("sentence") or rr.get("text") or rr.get("transcript") or rr.get("normalized_text") or str(list(rr.keys()))
                    lines.append("    - " + str(text)[:220])
            except Exception as exc:
                lines.append("  [{}] {} : ERREUR {}".format(name, word, str(exc)[:120]))

lines.append("")
lines.append("## Autres jeux de donnees Hugging Face")
for query in ["arabic word", "arabic vocabulary", "arabic numbers", "arabic math", "arabic isolated", "arabic audio words"]:
    url = "https://huggingface.co/api/datasets?search=" + urllib.parse.quote(query) + "&limit=12"
    try:
        data = get_json(url, 30)
        items = ["{} (gated={}, dl={})".format(ds.get("id"), ds.get("gated"), ds.get("downloads")) for ds in data]
        lines.append("- {} : {}".format(query, "; ".join(items) if items else "aucun"))
    except Exception as exc:
        lines.append("- {} : ERREUR {}".format(query, str(exc)[:120]))

with open(OUT, "w", encoding="utf-8") as handle:
    handle.write("\n".join(lines) + "\n")
print("\n".join(lines))
