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
  [3 mots] كل زائد ناقص (up=2, down=0, common_voice_ar_24156722.mp3)
  [3 mots] كل زائد ناقص (up=0, down=0, common_voice_ar_24177298.mp3)
  [5 mots] ما هو إثنان زائد إثنان؟ (up=2, down=0, common_voice_ar_28010892.mp3)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_21374240.mp3)
  [5 mots] واحد زائد اثنان يساوي ثلاثة. (up=1, down=0, common_voice_ar_22769484.mp3)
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
  echec زائد : كل زائد ناقص | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : كل زائد ناقص | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : ما هو إثنان زائد إثنان؟ | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : واحد زائد اثنان يساوي ثلاثة. | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : واحد زائد اثنان يساوي ثلاثة. | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : ما هو إثنان زائد إثنان؟ | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : لا يوجد تعقّل زائد عن الحاجة. | [Errno 2] No such file or directory: 'ffmpeg'
  echec زائد : وَقَالَ بَعْضُ الْبُلَغَاءِ زَائِدُ الْإِمْهَالِ رَائِدُ الْ | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : كل زائد ناقص | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : كل زائد ناقص | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : جسدي ناقص وحبك نام | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : ناقص العقل من يعارض مرءا | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : ناقص العقل من يعارض مرءا | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : إذا ما هجاني ناقص لا أجيبه | [Errno 2] No such file or directory: 'ffmpeg'
  echec ناقص : إذا ما هجاني ناقص لا أجيبه | [Errno 2] No such file or directory: 'ffmpeg'
  echec يساوي : واحد زائد اثنان يساوي ثلاثة. | [Errno 2] No such file or directory: 'ffmpeg'
  echec يساوي : واحد زائد اثنان يساوي ثلاثة. | [Errno 2] No such file or directory: 'ffmpeg'
  echec يساوي : أي رقم لا يساوي الصفر يتم رفعه للأس صفر | [Errno 2] No such file or directory: 'ffmpeg'
NON INSTALLE : mots sans extrait : زائد, ناقص, يساوي

Resultat : aucune installation.
