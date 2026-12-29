# Sifr

Application Android pour apprendre les chiffres en arabe aux enfants (5–10 ans) et aux adultes débutants.

- Interface en français, chiffres arabes orientaux (٠١٢٣٤٥٦٧٨٩) et occidentaux (0123456789).
- Hors ligne, sans publicité et sans compte.

## Documents

- [CAHIER_DES_CHARGES.md](CAHIER_DES_CHARGES.md) : cahier des charges complet.
- [CONTENU_ARABE.md](CONTENU_ARABE.md) : liste du contenu audio arabe.

## Prérequis

- JDK 17
- Android SDK (plateforme 35, build-tools 36.0.0)
- Variable `ANDROID_HOME` ou fichier `local.properties` avec `sdk.dir`

## Structure

```
app/src/main/java/com/sifr/app/
├── MainActivity.kt
├── data/                # sauvegarde locale (DataStore)
├── navigation/          # destinations et NavHost
└── ui/
    ├── games/           # écran Jeux et jeu Compter les étoiles
    ├── home/            # état, ViewModel et écran d'accueil
    ├── lessons/         # écran Leçons (chiffres 0 à 9)
    ├── profiles/        # écran Profils (choix, ajout, suppression)
    ├── progress/        # écran Progression (résultats enregistrés)
    ├── recitation/      # mode récitation (écoute, enregistrement, score)
    ├── revision/        # quiz de révision (ViewModel et écran)
    ├── settings/        # écran Réglages et son ViewModel
    └── theme/           # couleurs, typographie, thème Material 3
```

## Compiler

```bash
./gradlew assembleDebug
```

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## État actuel

- Version `0.1.0` : structure Kotlin + Jetpack Compose, thème clair/sombre, navigation et écran d'accueil.
- Écran Leçons : module 1 sur les chiffres de 0 à 9, avec formes orientale et occidentale, nom arabe et translittération.
- Écran Révision : quiz de 10 questions sur les chiffres (forme orientale ou occidentale), 4 réponses possibles, retour immédiat et score final.
- Écran Récitation : sessions de 5 chiffres, écoute par la voix du téléphone (TTS arabe, avec message si la voix manque), enregistrement micro et réécoute, note de fin de session.
- Écran Jeux : jeu « Compter les étoiles » (5 manches, 4 réponses avec les deux écritures, retour immédiat et score), les autres jeux arrivent plus tard.
- Progression locale (DataStore) : dernier score, meilleur score et nombre de parties pour Révision, Récitation et Compter les étoiles ; affichés dans les écrans et conservés après la fermeture de l'application.
- Écran Progression : meilleur score, dernier score et nombre de parties pour Révision, Récitation et Compter les étoiles.
- Écran Réglages : afficher ou masquer la prononciation, choix de l'objectif du jour (5, 10, 15 ou 20 min), modèle de chiffres affiché en premier (oriental ou occidental), sons des exercices, voix du téléphone ; pris en compte dans Leçons, Récitation, Révision, Jeu Compter les étoiles et Accueil.
- Accueil : le temps fait aujourd'hui est mesuré sur le téléphone et remplace le temps fictif. Aucune limite de temps par jour : l'application est prévue pour les adultes.
- Écran Profils : liste des profils locaux, choix du profil actif (affiché sur l'accueil), ajout et suppression (au moins un profil gardé).
