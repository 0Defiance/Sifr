# Crédits audio

## Chiffres 0 à 9 (hors ligne)

Fichiers : `app/src/main/res/raw/ar_num_0.wav` à `ar_num_9.wav`.

Source : jeu de données public **mohnasgbr/spoken-arabic-digits**
(<https://huggingface.co/datasets/mohnasgbr/spoken-arabic-digits>).

- Licence : Apache License 2.0.
- Contenu : enregistrements de locuteurs arabes natifs (micro de qualité, environnement calme).
- Fichiers utilisés :
  - 0 : `صفر/zero-t-23.wav`
  - 1 : `واحد/one-t-23.wav`
  - 2 : `اثنين/two-t-4.wav`
  - 3 : `ثلاثة/three-t-23.wav`
  - 4 : `أربعة/four-t-23.wav`
  - 5 : `خمسة/five-t-20.wav`
  - 6 : `ستة/six-t-23.wav`
  - 7 : `سبعة/seven-t-23.wav`
  - 8 : `ثمانية/eight-t-20.wav`
  - 9 : `تسعة/nine-t-23.wav`

Le jeu de données mélange plusieurs dialectes arabes. Les fichiers choisis viennent en majorité d'un même locuteur (23), sauf 2, 5 et 8. À faire relire par un locuteur natif pour vérifier que la prononciation correspond à l'arabe standard (fusha) enseigné dans l'application.

## Mots des opérations (hors ligne)

### فِي et عَلَى

Source : **Lingua Libre** (Wikimedia Commons), enregistrements de locuteurs natifs.

- `ar_vocab_18.wav` — فِي (fois, ×) : `LL-Q13955 (ara)-Besma05-في.wav`, licence CC0.
- `ar_vocab_19.wav` — عَلَى (divisé par, ÷) : `LL-Q13955 (ara)-Besma05-على.wav`, licence CC0.

### زَائِد, نَاقِص et يُسَاوِي

Source : **Mozilla Common Voice** (arabe), enregistrements de locuteurs natifs,
licence **CC0** (<https://commonvoice.mozilla.org/>).
Le mot est découpé dans une phrase lue par un locuteur (alignement automatique).

- `ar_vocab_16.wav` — زائد (plus) : phrase « وأحد زائد اثنان يساوي ثلاثة. », locuteur `a63fea39`, de 2.53 s à 2.99 s.
- `ar_vocab_17.wav` — ناقص (moins) : phrase « كل زائد ناقص », locuteur `1ebda36c`, de 1.82 s à 2.27 s.
- `ar_vocab_20.wav` — يساوي (égal) : phrase « وأحد زائد اثنان يساوي ثلاثة. », locuteur `a63fea39`, de 3.69 s à 4.15 s.

Les cinq mots des opérations ont maintenant un enregistrement libre. L'application utilise la voix arabe du téléphone (TTS) en repli si un son manque.

## Consignes

La voix arabe du téléphone (TTS) reste un repli si un son manque. À faire réécouter par un locuteur natif avant de publier une version finale.

Source des trois mots (زَائِد, نَاقِص, يُسَاوِي) : **Mozilla Common Voice** (arabe),
enregistrements de locuteurs natifs, licence **CC0** (<https://commonvoice.mozilla.org/>).
Le mot est decoupe dans une phrase lue par un locuteur (alignement automatique).

- `ar_vocab_16.wav` — زائد (plus) : phrase « واحد زائد اثنان يساوي ثلاثة. », locuteur a63fea39, de 2.53 s a 2.99 s.
- `ar_vocab_17.wav` — ناقص (moins) : phrase « كل زائد ناقص », locuteur 1ebda36c, de 1.82 s a 2.27 s.
- `ar_vocab_20.wav` — يساوي (egal) : phrase « واحد زائد اثنان يساوي ثلاثة. », locuteur a63fea39, de 3.69 s a 4.15 s.

Les cinq mots des operations ont maintenant un enregistrement libre. L'application utilise la voix arabe du telephone (TTS) en repli si un son manque.
