# Extraction des mots des operations depuis Common Voice

## Telechargement des Parquet Common Voice
fichiers : 7
  dl other-00000-of-00003.parquet : code 0 | 379.8/379.8 Mo
  dl other-00001-of-00003.parquet : code 0 | 343.3/343.3 Mo
  dl other-00002-of-00003.parquet : code 0 | 325.5/325.5 Mo
  dl test-00000-of-00001.parquet : code 0 | 296.8/296.8 Mo
  dl train-00000-of-00002.parquet : code 0 | 345.7/345.7 Mo
  dl train-00001-of-00002.parquet : code 0 | 309.0/309.0 Mo
  dl validation-00000-of-00001.parquet : code 0 | 285.9/285.9 Mo

## Scan des transcriptions
  other-00000-of-00003.parquet : 13862 lignes lues
  other-00001-of-00003.parquet : 27724 lignes lues
  other-00002-of-00003.parquet : 41586 lignes lues
  test-00000-of-00001.parquet : 52057 lignes lues
  train-00000-of-00002.parquet : 66262 lignes lues
  train-00001-of-00002.parquet : 80467 lignes lues
  validation-00000-of-00001.parquet : 90938 lignes lues
Lignes lues : 90938
Mot زائد : 11 phrase(s) candidate(s)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_21374240.mp3)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_22769484.mp3)
  [3 mots] كل زائد ناقص (up=2, down=0, common_voice_ar_24156722.mp3)
  [3 mots] كل زائد ناقص (up=0, down=0, common_voice_ar_24177298.mp3)
  [5 mots] ما هو إثنان زائد إثنان؟ (up=2, down=0, common_voice_ar_28010892.mp3)
Mot ناقص : 7 phrase(s) candidate(s)
  [3 mots] كل زائد ناقص (up=2, down=0, common_voice_ar_24156722.mp3)
  [3 mots] كل زائد ناقص (up=0, down=0, common_voice_ar_24177298.mp3)
  [4 mots] جسدي ناقص وحبك نام (up=1, down=0, common_voice_ar_32845432.mp3)
  [5 mots] ناقص العقل من يعارض مرءا (up=1, down=0, common_voice_ar_32520474.mp3)
  [5 mots] ناقص العقل من يعارض مرءا (up=0, down=0, common_voice_ar_38799667.mp3)
Mot يساوي : 3 phrase(s) candidate(s)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_21374240.mp3)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_22769484.mp3)
  [9 mots] أي رقم لا يساوي الصفر يتم رفعه للأس صفر (up=0, down=0, common_voice_ar_37878334.mp3)

## Alignement force et decoupage
vocab : 51 tokens, delim=4, blank=0
    debug plus : 27 tokens / 27 cibles ; texte cible = و ا ا ح ح د | | ز ا ي د | | ا ث ن ا ا ن | | ي س ا و ي | | ث ل ا ا ث ه
OK زائد : « واحد زائد اثنان يساوي ثلاثة. » -> 2.53-2.99 s (0.46 s)
    debug moins : 12 tokens / 12 cibles ; texte cible = ك ل ل | | | ز ا ا ي د | | ن ا ق ص
OK ناقص : « كل زائد ناقص » -> 1.82-2.27 s (0.44 s)
    debug egal : 27 tokens / 27 cibles ; texte cible = و ا ا ح ح د | | ز ا ي د | | ا ث ن ا ا ن | | ي س ا و ي | | ث ل ا ا ث ه
OK يساوي : « واحد زائد اثنان يساوي ثلاثة. » -> 3.69-4.15 s (0.46 s)
Installe ar_vocab_16.wav : 17390 octets
Installe ar_vocab_17.wav : 16750 octets
Installe ar_vocab_20.wav : 17422 octets
INSTALLE : les 3 sons sont dans app/src/main/res/raw.

Resultat : 3 sons installes.
