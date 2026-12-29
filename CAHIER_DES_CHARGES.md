# Cahier des charges — Application Android « chiffres en arabe »

## 1. Contexte et objectif

Application mobile Android pour apprendre les chiffres en arabe de façon ludique et complète.
L'utilisateur apprend à lire, écrire, écouter, prononcer et utiliser les chiffres arabes, puis à faire des calculs et à lire les nombres du quotidien (heure, date, argent, mesures).

Objectifs :
- Reconnaître les chiffres dans les deux écritures arabes (٠١٢٣٤٥٦٧٨٩ et 0123456789), les noms en lettres arabes et leur translittération.
- Savoir compter, comparer, calculer (addition, soustraction, multiplication, division, fractions, pourcentages).
- Lire l'heure, la date, la monnaie, les mesures, les ordinaux.
- Apprendre par le jeu et par la répétition orale : leçons courtes, jeux, récitation guidée et récompenses.
- Fonctionner hors ligne sur téléphone Android.

## 2. Décisions validées

| Sujet | Décision |
|---|---|
| Modèles de chiffres | Arabe oriental (٠١٢٣٤٥٦٧٨٩) **et** arabe occidental (0123456789). Choix dans les réglages + exercices d'association entre les deux. |
| Langue de l'arabe enseigné | Arabe standard (fusha), pour les noms de nombres et l'audio. |
| Langue de l'interface | **Français uniquement.** L'arabe reste la matière enseignée. |
| Public cible | Enfants d'abord (5–10 ans), utilisable aussi par un adulte débutant. |
| Voix | Fichiers audio enregistrés (chiffres, nombres, consignes, leçons) + synthèse vocale du téléphone (TTS) en secours. |

## 3. Public cible

- Enfants de 5 à 10 ans (apprentissage scolaire ou familial).
- Débutants adultes en arabe, y compris ceux qui ne lisent pas encore l'alphabet arabe.
- Interface en français ; aucune connaissance de l'arabe n'est nécessaire pour commencer.

## 4. Périmètre

### Dans le périmètre (v1)
- Leçons interactives sur les chiffres, avec audio et translittération.
- Mode récitation (écouter, répéter, s'enregistrer et comparer).
- Jeux d'apprentissage variés.
- Exercices de calcul complets.
- Lecture de l'heure, de la date, de la monnaie, des mesures, des ordinaux, des fractions et pourcentages.
- Suivi de progression, récompenses, mode parent.
- Mode hors ligne complet, aucune publicité.

### Hors périmètre (v1)
- Compte en ligne / synchronisation cloud.
- Version iOS.
- Réseaux sociaux, chat, classement en ligne.
- Achats intégrés.

## 5. Contenu pédagogique

### 5.1 Modèles de chiffres et translittération

Pour chaque nombre, l'application montre et fait travailler plusieurs représentations :

| Représentation | Exemple pour 7 |
|---|---|
| Chiffre arabe oriental (Machriq) | ٧ |
| Chiffre arabe occidental (usage courant) | 7 |
| Nom écrit en lettres arabes | سَبْعَة |
| Translittération simple (lecture à la française) | sab'a |
| Translittération savante (option, avec signes diacritiques) | sabʿa |
| Valeur concrète (objets, doigts, points) | 7 étoiles |

Règles de translittération :
- But : permettre à une personne qui ne lit pas l'alphabet arabe de prononcer le nombre en lisant des lettres latines.
- Convention simple et lisible par un francophone : `a, i, ou, e` ; `th` pour ث ; `kh` pour خ ; `dh` pour ذ ; `ch` pour ش ; `'` pour ع ; `'` (ou rien) pour ء ; `h` pour ه ; `r` roulé non noté.
- Exemples : 0 = sifr, 1 = wahid, 2 = ithnan, 3 = thalatha, 4 = arba'a, 5 = khamsa, 6 = sitta, 7 = sab'a, 8 = thamaniya, 9 = tis'a, 10 = 'achara.
- La translittération est affichée à côté du chiffre et du nom arabe dans toutes les leçons, les jeux et les fiches de révision.
- Un réglage permet de masquer la translittération (pour progresser vers la lecture de l'arabe seul).
- Les formes masculine et féminine sont données quand elles diffèrent (wahid / wahida).

### 5.2 Règles linguistiques
- Le nom du nombre s'accorde avec le genre (masculin / féminin) et suit les règles de l'arabe standard : formes pour 1, 2, 3–10, 11–19, 20–99.
- Les règles sont expliquées simplement en français dans des fiches « Astuce ».
- L'écriture arabe se lit de droite à gauche ; le sens d'écriture des chiffres est expliqué.
- Exercice de tracé guidé au doigt pour chaque chiffre (sens du trait, ordre des traits, feedback visuel).

### 5.3 Progression des leçons (parcours complet en 14 modules)
1. Chiffres 0 à 9 : forme, nom, prononciation, tracé.
2. Nombres 10 à 20.
3. Dizaines : 20, 30 … 100.
4. Nombres de 21 à 99 (composition unité + dizaine).
5. Nombres 100 à 1000, puis grands nombres (milliers, millions).
6. Comparaison : plus grand / plus petit, égal, ordre croissant / décroissant.
7. Suites et nombres manquants.
8. Pairs et impairs ; multiples ; chiffres romains (bonus).
9. Addition et soustraction (avec support visuel).
10. Multiplication et division ; tables de multiplication.
11. Fractions simples (moitié, tiers, quart) et pourcentages (10 %, 25 %, 50 %).
12. Lecture de l'heure et de la durée.
13. Date : jours de la semaine, mois (calendrier grégorien et calendrier hégirien), saisons, année.
14. Nombres du quotidien : monnaie, mesures (longueur, poids, température), numéros de téléphone, âge, adresses, numéros de page, scores.

### 5.4 Thèmes du quotidien liés aux chiffres
Pour chaque thème : nom arabe + translittération + audio + exercice.

- **Heure** : lire l'heure sur une horloge analogique et numérique, « quelle heure est-il ? », demi-heure, quart d'heure, « moins le quart », matin / soir, durées (heures et minutes), convertir minutes ↔ heures.
- **Date** : jours (الاثنين …), mois (يناير …), année, « quelle est la date ? », « quel jour ? », aujourd'hui / demain / hier.
- **Monnaie** : noms des unités (dinar, dirham, riyal, livre…), compter une somme, rendre la monnaie.
- **Mesures** : centimètre, mètre, kilomètre ; gramme, kilogramme ; degré, température ; litre.
- **Ordinaux** : premier, deuxième … dixième.
- **Numéros courants** : numéro de téléphone, numéro de maison, étage, page, numéro de bus, score d'un match.
- **Températures et pourcentages** dans des situations simples.

## 6. Voix et audio (récitation et compréhension)

Le projet doit fournir une voix pour chaque chiffre et chaque partie de l'application.

### 6.1 Bibliothèque audio enregistrée
Fichiers audio de qualité, en arabe standard, pour :
- Chaque chiffre 0 à 9 (forme isolée et en contexte).
- Chaque nombre de 0 à 20, puis les dizaines, centaines, milliers (au moins 0 à 100, puis 100 à 1000 par paliers).
- Les noms des ordinaux, des jours, des mois, des unités de monnaie et de mesure.
- Les consignes de jeu (« Choisis le bon chiffre », « Compte les étoiles », « Quelle heure est-il ? »…).
- Les messages de feedback : « Bravo ! », « Essaie encore », « Presque ! », « Bonne réponse ».
- Les syllabes et mots clés des leçons (comptage 1, 2, 3…).
- La lecture complète d'une leçon (mode « écouter la leçon »).

### 6.2 Synthèse vocale de secours
- Si un fichier audio manque ou si l'utilisateur active l'option « voix du téléphone », utiliser le TTS Android en arabe.
- Si aucune voix arabe n'est installée, afficher un message clair et un bouton vers les réglages du téléphone.
- Toujours prévoir un repli pour que l'application reste utilisable sans voix.

### 6.3 Mode récitation
But : écouter, répéter et mémoriser.
- L'application lit un chiffre ou un nombre, l'affiche (chiffre + nom arabe + translittération).
- L'utilisateur répète à voix haute, puis appuie sur « J'ai répété ».
- Possibilité de s'enregistrer avec le micro du téléphone, de réécouter sa voix et de la comparer au modèle.
- Répétition espacée : les nombres ratés reviennent plus souvent.
- Durée des pauses réglable (lent / normal / rapide).
- Mini-récitations de 5 nombres à la suite avec note de réussite.

### 6.4 Gestion de l'audio
- Lecture en arrière-plan autorisée pendant une leçon ; pause automatique si l'application passe en arrière-plan.
- Bouton son on/off ; volume suit le téléphone.
- Aucun téléchargement nécessaire : tous les fichiers sont dans l'application.

## 7. Fonctionnalités et modules de jeu

### 7.1 Écran d'accueil
- Bouton « Continuer » (reprendre le dernier module).
- Choix du profil enfant (prénom, avatar, niveau).
- Accès à la carte des leçons, aux jeux, à la progression, au mode récitation, aux réglages.
- Objectif quotidien affiché (ex. 10 minutes).

### 7.2 Mode Leçon
- Carte visuelle : chiffre oriental, chiffre occidental, nom arabe, translittération, prononciation audio.
- Animation de tracé et fiche « Astuce ».
- Mini-quiz de fin de leçon (3 à 5 questions) avec audio.
- Module débloqué quand le précédent est réussi.

### 7.3 Mode Révision / Fiches
- Fiche par chiffre et par thème (heure, date, monnaie…) avec audio et translittération.
- Fiches « Astuce » pour les règles d'accord et de composition.

### 7.4 Jeux (10 jeux)
1. **Reconnaître le chiffre** : entendre ou voir le nom, choisir le bon chiffre parmi 4.
2. **Compter les objets** : compter des étoiles / fruits et choisir le bon nombre.
3. **Associer** : relier chiffre oriental, chiffre occidental, nom arabe et translittération (jeu de paires).
4. **Tracer** : dessiner le chiffre avec le doigt sur un modèle.
5. **Écouter et choisir** : entendre un nombre et sélectionner le bon chiffre.
6. **Ranger** : remettre des nombres dans l'ordre croissant / décroissant.
7. **Calcul rapide** : résoudre 5 à 10 opérations en un temps limité (addition, soustraction, multiplication, division).
8. **Qu'est-ce qui manque ?** : compléter une suite de nombres.
9. **Écouter et écrire** : entendre un nombre et le composer avec le clavier arabe ou occidental.
10. **Jeux du quotidien** : lire l'heure, lire une date, compter une somme, lire une température.

Chaque jeu : 3 niveaux de difficulté, feedback audio, score, étoiles, réglage du modèle de chiffres utilisé (oriental / occidental / mélangé).

### 7.5 Gamification
- Points d'expérience (XP) par bonne réponse.
- 3 étoiles par leçon (selon le nombre d'erreurs).
- Série de jours (streak) : jours consécutifs de pratique.
- Badges : « Premier pas », « Je compte jusqu'à 10 », « Maître des additions », « Je sais lire l'heure », etc.
- Niveaux / ceintures débloquant le contenu suivant.
- Avatars et accessoires débloqués avec les points (sans achat réel).

### 7.6 Suivi de progression
- Tableau de bord par enfant : leçons terminées, précision (%), temps de pratique, points forts et faibles par catégorie.
- Historique des sessions.
- Liste des nombres à revoir (répétition espacée).

### 7.7 Mode parent
- Code PIN pour ouvrir les réglages.
- Limite de temps quotidienne.
- Rapport simple de progression.

## 8. Écrans et navigation

```
Écran d'accueil
├── Profils
├── Continuer le module
├── Carte des leçons (parcours visuel en 14 modules)
│   └── Écran leçon → Quiz
├── Révision / Fiches
├── Récitation
├── Jeux (liste) → Écran de jeu
├── Progression / Badges
└── Réglages (son, voix, modèle de chiffres, translittération, objectif, PIN parent)
```

- Navigation : Jetpack Navigation Compose.
- Parcours en carte avec modules verrouillés / débloqués.

## 9. Architecture technique

| Élément | Choix |
|---|---|
| Plateforme | Android uniquement |
| Langage | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Version minimale | Android 8.0 (API 26) |
| Version cible | Dernière API stable |
| Base de données locale | Room (SQLite) |
| Préférences | DataStore |
| Audio | ExoPlayer / MediaPlayer pour les fichiers locaux + TextToSpeech Android (arabe) en secours |
| Enregistrement micro | MediaRecorder / AudioRecord + permission micro optionnelle |
| Animations | Compose Animation + Lottie |
| Tracé au doigt | Canvas Compose |
| Architecture | MVVM + couches données / domaine / présentation |
| Hors ligne | 100 % des contenus embarqués |
| Comptes | Aucun compte ; profils locaux |
| Publicité / analytics | Aucune |

### 9.1 Données locales
- `profil` : id, prénom, avatar, modèle de chiffres, translittération visible, objectif.
- `progression` : module, état, étoiles, meilleur score, date.
- `session` : date, durée, catégorie, bonnes / mauvaises réponses.
- `badge` : id, date d'obtention.
- `audio_index` : correspondance nombre / thème → fichier audio.
- Contenu pédagogique en JSON / ressources (leçons, nombres, thèmes du quotidien).

### 9.2 Génération des noms arabes
- Module dédié qui génère le nom arabe (avec accord masculin / féminin) à partir du nombre, testé pour 0 à 1 000 000.
- La translittération est générée à partir du même module.

## 10. Exigences non fonctionnelles

- **Performance** : démarrage < 2 s ; réponse tactile < 100 ms ; 60 images/s pour les animations ; audio lancé en < 300 ms.
- **Hors ligne** : aucune fonctionnalité essentielle ne dépend d'Internet.
- **Taille** : installation < 200 Mo (à cause des fichiers audio) ; optimisation possible en compressant l'audio.
- **Accessibilité** : contrastes suffisants, tailles de texte adaptables, labels pour lecteurs d'écran, boutons de 48 dp minimum.
- **Compatibilité** : téléphones et tablettes, portrait principalement ; paysage pour les jeux si utile.
- **Vie privée** : aucune donnée envoyée à l'extérieur ; enregistrements micro stockés localement et supprimables.
- **Qualité** : pas de crash, gestion de la rotation, de la reprise et des appels entrants pendant une leçon.
- **Localisation** : interface en français uniquement (ressources `strings` prêtes pour d'autres langues plus tard).

## 11. Contenu à produire

- Liste complète des 14 modules et des 10 jeux, avec niveaux.
- Banque de questions : au moins 20 questions par jeu et par niveau.
- Textes arabes des nombres vérifiés par un locuteur natif (formes masculin / féminin).
- Translittérations relues et harmonisées.
- Fichiers audio enregistrés : chiffres 0–9, nombres 0–100 et paliers jusqu'à 1 000, ordinaux, jours, mois, monnaie, mesures, consignes, feedbacks, leçons.
- Fiches « Astuce » (règles, accord, composition, heure, date).
- Badges, avatars, illustrations (style enfant, coloré, lisible).
- Textes des écrans en français.

## 12. Planning indicatif (10 à 12 semaines)

| Phase | Contenu | Durée |
|---|---|---|
| 1 | Spécifications détaillées, maquettes, validation du contenu arabe | 1–2 semaines |
| 2 | Socle technique, navigation, base locale, profils, réglages | 1 semaine |
| 3 | Module de leçons + génération des noms arabes + translittération | 2 semaines |
| 4 | Audio : enregistrements, intégration, TTS de secours, mode récitation | 2 semaines |
| 5 | Jeux et calculs | 2 semaines |
| 6 | Thèmes du quotidien (heure, date, monnaie, mesures) | 1–2 semaines |
| 7 | Gamification, progression, mode parent | 1 semaine |
| 8 | Tests, corrections, optimisation de la taille | 1 semaine |

## 13. Critères d'acceptation (v1)

- L'application s'installe et se lance sur Android 8.0 et plus, sans Internet.
- Les 14 modules sont jouables et déblocables.
- Les 10 jeux fonctionnent et enregistrent les scores.
- Les deux modèles de chiffres s'affichent correctement et peuvent être échangés dans les réglages.
- La translittération s'affiche à côté de chaque nombre et peut être masquée.
- Chaque chiffre 0 à 9, chaque nombre 0 à 100 et chaque consigne ont un audio jouable hors ligne.
- Le mode récitation permet d'écouter, de répéter, de s'enregistrer et de réécouter.
- La lecture de l'heure, de la date, de la monnaie et des mesures fonctionne dans les leçons et les jeux.
- La progression est conservée après fermeture de l'application.
- Aucun crash lors d'un parcours complet d'utilisation.

## 14. Risques et points ouverts

- **Enregistrements audio** : nécessitent un locuteur natif et du temps ; prévoir une banque de secours en TTS dès le début.
- **Poids de l'application** : les fichiers audio augmentent la taille ; prévoir un format compressé et un seul locuteur.
- **Qualité des translittérations** : à faire relire par un francophone arabophone pour valider la lecture « à la française ».
- **TTS arabe** : dépend du téléphone ; toujours prévoir le repli par fichiers enregistrés.
- **Variété des unités de monnaie** : choisi de présenter plusieurs unités (dinar, dirham, riyal, livre) avec un choix dans les exercices.
