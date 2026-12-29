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

- Version `0.3.0` (versionCode 3) : structure Kotlin + Jetpack Compose, thème clair/sombre, navigation et écran d'accueil.
- Générateur de noms arabes (`data/ArabicNumbers.kt`) : nom arabe (masculin et féminin) et translittération pour 0 à 1 000 000 000, avec les chiffres orientaux.
- Écran Leçons : parcours de 14 modules (chiffres, dizaines, centaines, comparaison, suites, pairs et impairs, calculs, fractions, heure, date, monnaie et mesures). Chaque module s'ouvre quand le précédent est terminé ; la progression est enregistrée par profil.
- Écran Leçons : les nombres des modules sont générés par le module de noms arabes.
- Écran Révision : quiz de 10 questions sur les chiffres (forme orientale ou occidentale), 4 réponses possibles, retour immédiat et score final.
- Écran Récitation : sessions de 5 chiffres, écoute par la voix du téléphone (TTS arabe, avec message si la voix manque), enregistrement micro et réécoute, note de fin de session.
- Écran Jeux : 10 jeux — « Compter les étoiles », « Reconnaître le nombre » (nom arabe à lire), « Calcul rapide » (+, −, ×), « Qu'est-ce qui manque ? » (suites), « Ranger les nombres » (du plus petit au plus grand), « Associer » (paires : chiffre oriental, chiffre occidental, nom arabe, prononciation), « Tracer les chiffres » (au doigt avec vérification du tracé), « Écouter et choisir », « Écouter et écrire » (clavier arabe ou occidental) et « Jeux du quotidien » (heure, date, somme d'argent, température). Les nouveaux jeux ont 3 niveaux (facile, moyen, difficile). Scores enregistrés par profil.
- Sons hors ligne : chiffres 0 à 9 enregistrés par des locuteurs arabes natifs (`res/raw/ar_num_0.wav` à `ar_num_9.wav`), issus du jeu de données Apache 2.0 `mohnasgbr/spoken-arabic-digits` (voir `AUDIO_CREDITS.md`). Le lecteur (`ui/audio/SifrSpeaker.kt`) joue le son enregistré, puis se replie sur la voix arabe du téléphone s'il manque. Les consignes n'ont pas encore d'enregistrement validé : repli sur la voix du téléphone.
- Récitation : écoute le chiffre enregistré hors ligne (repli sur la voix arabe du téléphone), vitesse de la voix réglable (lent, normal, rapide), bouton pour réessayer la voix arabe, message si le micro ne démarre pas.
- Leçons : bouton « Écouter » sur les chiffres 0 à 9 (son hors ligne) et sur les consignes (voix du téléphone).
- Progression locale (DataStore) : dernier score, meilleur score et nombre de parties pour Révision, Récitation et Compter les étoiles ; affichés dans les écrans et conservés après la fermeture de l'application.
- Écran Progression : meilleur score, dernier score et nombre de parties pour Révision, Récitation et Compter les étoiles.
- Écran Réglages : afficher ou masquer la prononciation, taille du texte (100 %, 115 % ou 130 %), choix de l'objectif du jour (5, 10, 15 ou 20 min), modèle de chiffres affiché en premier (oriental ou occidental), sons des exercices, voix du téléphone ; pris en compte dans Leçons, Récitation, Révision, Jeux et Accueil.
- Progression par profil : scores, parties et modules terminés sont séparés pour chaque profil.
- Accueil : le temps fait aujourd'hui est mesuré sur le téléphone et remplace le temps fictif. Aucune limite de temps par jour : l'application est prévue pour les adultes.
- Écran Profils : liste des profils locaux, choix du profil actif (affiché sur l'accueil), ajout et suppression (au moins un profil gardé).
