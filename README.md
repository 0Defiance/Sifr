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
├── navigation/          # destinations et NavHost
└── ui/
    ├── home/            # état, ViewModel et écran d'accueil
    ├── sections/        # écrans en attente
    └── theme/           # couleurs, typographie, thème Material 3
```

## Compiler

```bash
./gradlew assembleDebug
```

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## État actuel

- Version `0.1.0` : structure Kotlin + Jetpack Compose, thème clair/sombre, navigation et écran d'accueil.
- Écrans en attente : Profils, Leçons, Révision, Récitation, Jeux, Progression, Réglages.
