#!/usr/bin/env python3
"""Branche les sons des operations dans Calcul rapide et les lecons."""
import re

changes = []


def edit(path, func):
    with open(path, encoding="utf-8") as f:
        before = f.read()
    after = func(before)
    if after != before:
        with open(path, "w", encoding="utf-8") as f:
            f.write(after)
        changes.append("modifie : " + path)
    else:
        changes.append("inchange : " + path)


def vm(t):
    t = t.replace(
        '    val transliteration: String = "",\n)',
        '    val transliteration: String = "",\n    /** Signe de l\'operation, pour jouer le son enregistre. */\n    val sign: ArithmeticSign? = null,\n)',
        1,
    )
    t = re.sub(r'(\n\s*)signWord = sign\.arabic,', r'\1sign = sign,\1signWord = sign.arabic,', t, count=1)
    return t


def screen(t):
    if "import com.sifr.app.data.SifrAudio" not in t:
        t = t.replace('import com.sifr.app.R\n', 'import com.sifr.app.R\nimport com.sifr.app.data.SifrAudio\n', 1)
    t = t.replace('speaker.canPlay(null)', 'speaker.canPlay(question.sign?.let { SifrAudio.sign(it) })')
    t = t.replace(
        'speaker.playOrSpeak(null, question.arabic)',
        'speaker.playOrSpeak(question.sign?.let { SifrAudio.sign(it) }, question.arabic)',
    )
    return t


def lessons(t):
    pattern = r'note\.audioId\?\.let\s*\{\s*SifrAudio\.instruction\(it\)\s*\}'
    replacement = '(note.audioId?.let { SifrAudio.vocab(it) } ?: SifrAudio.vocabByArabic(note.arabic) ?: SifrAudio.instruction(note.audioId.orEmpty()))'
    t, n = re.subn(pattern, replacement, t)
    changes.append("occurrences lecons : %d" % n)
    return t


base = "app/src/main/java/com/sifr/app/"
edit(base + "ui/games/ChoiceGameViewModel.kt", vm)
edit(base + "ui/games/ChoiceGameScreen.kt", screen)
edit(base + "ui/lessons/LessonsScreen.kt", lessons)

with open("PATCH_REPORT.md", "w", encoding="utf-8") as f:
    f.write("# Rapport de branchement\n\n" + "\n".join(changes) + "\n")
print("\n".join(changes))
