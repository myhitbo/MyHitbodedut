# Feuille de route iOS

Trente tâches, dans l'ordre. Chacune tient en une session de travail (une branche, une demande de fusion, une intégration continue verte) et se termine par un **critère vérifiable**. Le pourquoi de chaque choix est dans `PORTAGE.md` ; les numéros de section y renvoient.

**Où se vérifie le critère**

| Mot | Sens |
| --- | --- |
| Linux | tests du paquet `Coeur` ou de l'outil d'export, sur un runner Linux et dans la session elle-même |
| macOS | compilation de l'app, tests d'interface sur simulateur, captures (Codemagic, § 7.3) |
| iPhone | une des quatre recettes sur l'iPhone de l'ami (fin de ce document) |

**Hypothèses** : les recommandations du § 8 de `PORTAGE.md` (iOS 26.5 au moins, KosherSwift 1.10.11, journal exclu de la sauvegarde iCloud, vol en direct après la v1). Une autre réponse à D2, D4 ou D10 change les tâches 2, 4, 26, 27 et 28, pas l'ordre.

## Préalables : ce qui ne dépend que de vous

| # | Quoi | Sert à | Décision |
| --- | --- | --- | --- |
| P1 | Adhérer à l'Apple Developer Program | tout ce qui se signe | D1 |
| P2 | Créer la clé d'API **d'équipe** d'App Store Connect et la poser en secrets | tâche 3 | — |
| P3 | Demander l'entitlement Family Controls (Distribution) pour les quatre identifiants, dès que la tâche 3 les a créés | TestFlight et App Store de la barrière | D3 |
| P4 | Relever le modèle, la version d'iOS (26.5 au moins) et l'identifiant de l'iPhone de l'ami ; convenir de quatre rendez-vous | tâches 3, 4, 19, 28 | D15 |
| P5 | Ouvrir un compte Codemagic personnel relié au dépôt | tâche 3 | D5 |
| P6 | Faire préciser « App Store » dans les accords des ayants droit (musique, textes) | tâche 30 | D9, D11 |
| P7 | Fournir une vraie sauvegarde exportée d'Android (hors dépôt si elle porte des notes) | tâche 7 | — |
| P8 | Étendre l'export d'Android (demande séparée ; décidé le 13/11/2026) | annonce de la migration | D8 |

## Vue d'ensemble

| # | Tâche | Où | Après | Critère de fin, en bref |
| --- | --- | --- | --- | --- |
| 1 | Squelette et CI Linux | Linux | — | `swift test` vert ; le flux ignore `android/` |
| 2 | KosherSwift devant les vecteurs | Linux | 1 | 35 lignes de zmanim à une seconde |
| 3 | Projet, signature, première installation | macOS, iPhone | P1, P2, P4, P5 | recette R1 |
| 4 | Prototype de barrière | iPhone | 3 | recette R2 ; § 2.1 mis à jour |
| 5 | Export des contenus | Linux | 1 | manifeste stable ; tests de données verts |
| 6 | Tables du Kotlin, index de recherche | Linux | 5 | `tables.json` complet ; garde de dérive |
| 7 | Modèle et sauvegarde JSON | Linux | 1, P7 | fichiers d'or verts |
| 8 | Règles de la pratique | Linux | 7 | 12 fichiers de tests portés |
| 9 | Paliers, trophées, 'hizouk, règles de texte | Linux | 6, 8 | 22 fichiers de tests portés |
| 10 | Calendrier juif | Linux | 2 | 3 896 entrées à l'identique |
| 11 | Siddour du jour, Levana, halakha, hilloulot | Linux | 5, 10 | 8 fichiers de tests portés |
| 12 | Logique de la barrière, planificateur, chronologies | Linux | 8, 10 | jamais plus de 64 ; 13 états |
| 13 | Vol et géographie | Linux | 2, 5 | 26 vols à deux secondes |
| 14 | Système visuel et galerie | Linux, macOS | 3, 5 | contrastes tenus ; galerie publiée |
| 15 | Accueil, navigation, présentation | macOS | 8, 14 | parcours des trois onglets ; import par l'écran |
| 16 | Séance, journal, parcours | macOS | 9, 15 | séance d'une minute jusqu'au journal |
| 17 | La séance hors de l'app | macOS | 16 | réconciliation testée ; Live Activity en captures |
| 18 | Musique et ambiances | macOS | 16 | mêmes échantillons qu'Android |
| 19 | Rappels, alertes, première TestFlight | macOS, iPhone | 12, 17, 18 | recette R3 |
| 20 | Paliers et trophées à l'écran | macOS | 9, 15 | 9 formes en 5 métaux |
| 21 | Le lecteur et le siddour | macOS | 11, 14 | trois jours × trois rites ; saut au signet 300 |
| 22 | Tehilim, Tikoun, Tefilot, livres, sources, 'hizouk | macOS | 21 | Tikoun dit → trophée |
| 23 | Halakha, hilloulot, recherche | macOS | 6, 21 | recherche sous 300 ms |
| 24 | Zmanim, calendrier, lieu, partage | macOS | 10, 15 | captures en regard de `captures-calendrier/` |
| 25 | Boussole et widgets | macOS | 12, 13, 24 | chronologie d'un jour ; trois familles |
| 26 | Vol à l'écran | macOS | 13, 24 | phrase → frise ; billet lu |
| 27 | Barrière I : l'app, le bouclier, l'action | macOS, iPhone | 4, 12, 16 | trois visages × trois langues |
| 28 | Barrière II : la surveillance, le diagnostic | iPhone | 27 | recette R4 |
| 29 | Accessibilité, iPad, performance | macOS | 21 à 28 | audit sans défaut ; mesures tenues (en cours : captures, iPad et audit faits, l'audit fait échouer la CI ; mesures à faire) |
| 30 | TestFlight externe, fiche, soumission | macOS | 29, P3, P6 | construction acceptée ; dossier des droits complet |

## Jalons

| Jalon | Tâches | Ce qui existe à la fin |
| --- | --- | --- |
| A. Le socle | 1 à 6 | le moteur de calendrier est jugé, une app vide signée tourne sur l'iPhone, la barrière est éprouvée en prototype, les contenus s'exportent |
| B. Le cœur | 7 à 13 | toute la logique d'Android passe ses tests en Swift, sans écran |
| C. Une app utile | 14 à 20 | séance, journal, musique, rappels, trophées ; en TestFlight interne, sans barrière |
| D. Les textes | 21 à 23 | siddour, Tehilim, Tikoun, livres, halakha, recherche |
| E. Le ciel | 24 à 26 | zmanim, calendrier, boussole, widgets, vol |
| F. La barrière | 27, 28 | « Je suis avec Hachem », complète |
| G. Finir | 29, 30 | prête pour l'App Store |

---

## A. Le socle

### 1. Squelette et CI Linux

- **But** : poser `ios/` et prouver qu'on peut tester du Swift sans Mac.
- **Livrable** : `ios/Paquets/Coeur/Package.swift` (mode de langage Swift 6), le type `JourCivil` (§ 3.3) et ses tests ; `.github/workflows/ios-coeur.yml`, sur Linux, déclenché par `ios/**`, `tools/export_contenu/**` et les contenus.
- **Critère de fin** : `swift test` vert dans la CI ; un envoi qui ne touche que `android/` ne déclenche pas le flux ; `JourCivil` refuse `2026-02-30` et `2026-9-5`, accepte `2026-11-04`, et son arithmétique passe les changements d'année et les 29 février.
- **Où** : Linux.

### 2. KosherSwift devant les vecteurs

- **But** : juger le moteur avant de bâtir dessus (§ 5.1, décision D4).
- **Sources** : `Zmanim.kt`, `Holidays.kt`, `tools/vecteurs_kosherjava/`, `web/test/vecteurs_kosherjava.json`, `android/app/src/test/resources/zmanim_reference_*.json`, `ZmanimTest.kt`, `HolidaysTest.kt`.
- **Livrable** : le fork de KosherSwift épinglé à 1.10.11 ; `Zmanim.jour`, `Zmanim.allumage`, `Holidays` ; `ios/KOSHERSWIFT.md` : résultats de 1.10.11 **et** de 3.1.2, compilation sous Linux (oui ou non), avertissements en Swift 6.
- **Critère de fin** : les 35 lignes de zmanim (15 horaires et l'allumage) à une seconde, `ABSENT` exact à Tromsø ; références NOAA à 2 s (20 s pour 'hatsot) et PyEphem à 60 s ; `HolidaysTest` porté. Si un écart demeure, il est **chiffré** dans la note et D4 vous est reposée : la tâche est finie quand le chiffre existe.
- **Où** : Linux (macOS si KosherSwift ne compile pas sous Linux).

### 3. Projet, signature, première installation

- **But** : la chaîne complète, du dépôt à l'iPhone, sur une app vide (§ 7).
- **Livrable** : `ios/project.yml` (l'app, les widgets, les trois extensions de la barrière, vides ; groupe d'apps ; entitlements) et `ios/project-sans-barriere.yml` (la construction `SANS_BARRIERE`) ; `codemagic.yaml` (`ios-verification` sur simulateur, `ios-dev` signée par la signature automatique de Codemagic, § 7.4) ; `ios/SIGNATURE.md`, les gestes du propriétaire ; les cinq identifiants créés. Ni fastlane, qui viendra avec la fiche et les captures (tâche 30), ni secours GitHub `macos-26` (décision D5).
- **Critère de fin** : Codemagic produit une archive de développement signée qui contient les quatre extensions et l'entitlement Family Controls de développement ; **recette R1** réussie ; P3 déposé.
- **Où** : macOS, iPhone.

### 4. Prototype de barrière

- **But** : lever les « à éprouver » du § 2.1 avant de construire dessus. Code jetable, derrière un écran « Laboratoire ».
- **Livrable** : autorisation individuelle, sélecteur, un magasin nommé piloté par `isActive`, un bouclier à sous-menu, la réponse `.openParentalControlsApp`, une activité dont le début est dans cinq minutes, un journal écrit par les extensions dans le groupe d'apps.
- **Critère de fin** : la grille de la **recette R2** est remplie ; dans `PORTAGE.md` § 2.1, chaque « à éprouver » devient « éprouvé le … » ou cède la place au repli décrit.
- **Où** : iPhone.

### 5. Export des contenus

- **But** : `tools/export_contenu`, étapes 1, 2, 4 à 7, 9 et 10 du § 4.2.
- **Livrable** : l'outil ; `ios/Ressources/MANIFESTE.json` ; la garde de dérive dans la CI ; dans `Coeur`, les types `Codable` des contenus et les tests de données portés (`DataLoadTest`, `SiddurTest`, `LivresTest`, `NomsDivinsTest`, `LicencesEditionsTest`, `TraductionTest`, `MusicFilesTest`, `VillesTest`).
- **Critère de fin** : deux exports de suite donnent le même manifeste ; les JSON copiés sont identiques à `res/raw` octet pour octet ; les comptes tiennent : 38 textes × 3 rites, 150 psaumes et 2 527 versets, 10 psaumes du Tikoun, 171 textes de 'hizouk, 12 livres, 4 049 hilloulot, 51 villes, 3 226 aéroports, 26 morceaux ; mêmes clés de chaînes dans les trois langues, marqueurs de format concordants ; rien n'est écrit hors de `ios/`.
- **Où** : Linux.

### 6. Tables du Kotlin, index de recherche

- **But** : étapes 3 et 8 du § 4.2.
- **Sources** : les fichiers du tableau C du § 4.1 ; `RechercheGlobale.kt`.
- **Livrable** : `tools/export_contenu/tables/` (projet Gradle autonome, deux bouchons), `tables.json` ; `recherche.sqlite` ; `RechercheGlobale` en Swift (normalisation, extraits, portées).
- **Critère de fin** : `tables.json` porte 6 échelles de paliers, 11 familles et 128 niveaux, 30 et 7 portions, 10 sujets, 5 temps, 21 correspondances de poses, 15 zmanim ; modifier un seuil dans une copie de `Trophees.kt` fait échouer la garde ; une liste de cas communs prouve que la normalisation Python et la normalisation Swift rendent la même chaîne ; les cas de recherche de `HalakhaTest` rendent les mêmes résultats.
- **Où** : Linux.

## B. Le cœur

Tout se vérifie sur Linux. Une tâche est finie quand les tests nommés, portés en Swift avec les mêmes cas, sont verts.

### 7. Modèle et sauvegarde JSON

- **Sources** : `Store.kt` (journées, `exportJson`, `importJson`), `JournalPlus.kt`, `web/src/js/store.js:509-631`.
- **Livrable** : `Journee`, `Journal`, `Reglages` (clés d'Android), `actor Depot`, `Sauvegarde` (décodage tolérant, sérialiseur ordonné), la fusion (§ 3.5).
- **Critère de fin** : les six lignes du § 3.9 ; un fichier illisible est mis de côté et non écrasé (l'équivalent de `days_corrompu`) ; la sauvegarde réelle du propriétaire se lit sans perte.

### 8. Règles de la pratique

- **Sources** : `SessionRule.kt`, `DureeSeance.kt`, `Store.kt` (série, semaine, exemptions, fenêtre de nuit, jour du Tikoun), `Anneaux.kt`, `JaugeSemaine.kt`, `BilanSemaine.kt`, `Plaque.kt`, `Salutation.kt`, `Character.kt`, `Theme.kt`, `Adresse.kt`, `AjoutTemps.kt`.
- **Critère de fin** : portés et verts : `SessionRuleTest`, `DureeSeanceTest`, `DureeCourteTest`, `FiabiliteTest`, `AnneauxTest`, `JaugeSemaineTest`, `PlaqueTest`, `SalutationTest`, `ThemeTest`, `AdresseTest`, `VoyageNuitTest`, `RepriseBoussoleTest` (bascule à 4 h).

### 9. Paliers, trophées, 'hizouk, règles de texte

- **Sources** : `Paliers.kt`, `Trophees.kt`, `Confettis.kt` (`Celebrations`), `ChizukRules.kt`, `ChizukBag.kt`, `ChizukCard.kt` (`translationOf`), `LibraryRules.kt`, `Reference.kt`, `MarquesPages.kt`, `Langue.kt`, `LanguesTexte.kt`, `Aeration.kt`, `MelangeMusique.kt`, `DanseMesure.kt`, `Tehilim.kt`, `Tikkun.kt`, `Tefilot.kt`, `Hitbodedut.kt`, `QuestionsBlocage.kt`, `ParcoursActivity.kt` (objet `Parcours`).
- **Critère de fin** : portés et verts : `PaliersTest`, `TropheesTest`, `CheminTropheesTest`, `BilanTropheesTest`, `TropheesTikkunTest`, `ChizukRulesTest`, `ChizukBagTest`, `ChizukCardTest`, `LibraryRulesTest`, `TraductionAffichageTest`, `MarquesPagesTest`, `RegleLangueTest`, `LanguesTexteTest`, `AerationTest`, `MelangeMusiqueTest`, `DanseMesureTest`, `TehilimTest`, `TikkunTest`, `TefilotTest`, `HitbodedutTest`, `QuestionsBlocageTest`, `ParcoursTest`.

### 10. Calendrier juif

- **Sources** : `CalendrierJuif.kt`, `JourAffiche.kt`, `HorairePriere.kt`, `RappelsTefila.kt`.
- **Critère de fin** : les **3 896 entrées** de `vecteurs_kosherjava.json` rendues à l'identique (date, texte hébreu, fêtes, omer, paracha, chômé, conditions) ; portés et verts : `CalendrierJuifTest`, `JourAfficheTest`, `BasculeTest`, `RappelsTefilaTest`, `HemisphereSudTest`.

### 11. Siddour du jour, Levana, halakha, hilloulot

- **Sources** : `SiddurJour.kt`, `Siddur.kt`, `Levana.kt`, `Halakha.kt`, `YalkutYosef.kt`, `Hilloulot.kt`, `SourceDuJour.kt`.
- **Livrable** : les règles ; `tools/vecteurs_kosherjava/VecteursIos.kt` et son fichier (molad, bornes de Birkat haLevana, paracha à venir, Roch 'Hodech), sans toucher au fichier du site.
- **Critère de fin** : portés et verts : `SiddurJourTest`, `MegilaTest`, `IlanotTest`, `LevanaTest`, `HalakhaTest`, `YalkutYosefTest`, `HilloulotTest`, `SourceDuJourTest` ; le fichier de `VecteursIos` rendu à l'identique.

### 12. Logique de la barrière, planificateur, chronologies

- **Sources** : `GateStatus.kt`, `Store.kt` (fenêtre, report, exemptions), `ReminderRule.kt`, `Reminder.kt`, `ChabbatAlerte.kt`, `LevanaAlerte.kt`, `ZmanimWidget.kt`, `ZmanimVignette.kt`.
- **Livrable** : le paquet `Barriere` (état, évaluation, boîte, jours exemptés des deux années à venir) ; `PlanNotifications` ; les chronologies des widgets.
- **Critère de fin** : portés et verts : `ReminderRuleTest`, `ReminderTimesTest`, `ChabbatAlerteTest`, `DixAmeliorationsTest` ; tests neufs : jamais plus de 64 notifications, quels que soient les réglages ; aucune un jour de repos ni la veille après midi ; les rappels du jour disparaissent quand la journée est faite ; les treize états du § 2.1.8 ; report de 5 et de 15 minutes ; fenêtre de nuit un vendredi soir ; une entrée de chronologie par zman et la bascule du jour hébreu à tsét.

### 13. Vol et géographie

- **Sources** : `Vol.kt`, `VolCalendrier.kt`, `VolPriere.kt`, `VolRappels.kt`, `SaisieVol.kt`, `CarteEmbarquement.kt`, `Aeroports.kt`, `RouteVol.kt`, `SuiviVol.kt` (lecture des réponses), `DirectionJerusalem.kt`, `TerritoireIsrael.kt`, `Villes.kt`, `web/src/js/magnetisme.js`.
- **Critère de fin** : les **26 vols** de `vecteurs_vol.json` à deux secondes, mêmes réserves, mêmes dates de ligne ; portés et verts : `VolTest`, `VolRappelsTest`, `SaisieVolTest`, `RouteVolTest` (faux serveur), `DirectionJerusalemTest`, `TerritoireIsraelTest`, `VillePlusProcheTest` ; le modèle magnétique rend les valeurs de `vecteurs_wmm2025.txt`.

## C. Une app utile

Les critères se vérifient par des tests d'interface sur simulateur et par les captures publiées sur la branche `claude/captures-ios` (§ 7.6).

### 14. Système visuel et galerie

- **Sources** : `Apparence.kt`, `res/values*/palettes.xml`, `colors.xml`, `themes.xml`, `dimens.xml`, `Effets.kt`, `Personnage.kt`, `PoliceHebraique.kt`.
- **Livrable** : `Palette` (13 jetons, 36 combinaisons, clair et sombre), les composants (carte, boutons, pastille, ligne de section), `Illustration`, les sept polices, le premier test d'interface « galerie », l'extraction des captures.
- **Critère de fin** : le test de contraste porté de `PaletteTest` est vert (4,5 et 7,0 sur toutes les combinaisons) ; la galerie paraît sur la branche, en français, anglais et hébreu, clair et sombre, iPhone SE et Pro Max ; l'hébreu y est de droite à gauche.

### 15. Accueil, navigation, présentation

- **Sources** : `MainActivity.kt`, `AnneauxDessin.kt`, `AnneauxView.kt`, `Onboarding.kt`, `OnboardingActivity.kt`, `SettingsActivity.kt` (prénom, adresse, apparence, données), `AccueilMoment.kt`, `Dedicace.kt`, `Tips.kt`, `TipsActivity.kt`.
- **Critère de fin** : un test d'interface va de la présentation à l'accueil puis dans les trois onglets (Le Jour,
  Les Livres, Le Chemin ; refonte d'Android du 13/11), et ouvre Zmanim et les réglages depuis l'en-tête du Jour ; il importe un fichier d'or par l'écran des réglages et lit la série attendue ; captures de l'accueil dans ses quatre états (pas encore faite, en cours, faite, jour sans obligation) ; les anneaux ne bougent pas quand « Réduire les animations » est actif.
- **Les versions de l'app (17/11)** : `VersionApp.kt`, `ChoixVersionActivity.kt`, `AccueilVersion.kt`, `VueVersion.kt`, `SereniteActivity.kt`, `BentoActivity.kt`, `InstantActivity.kt`, `PileActivity.kt`. Classique est l'accueil aux trois onglets ; Sérénité, Bento, Instant (26/11) et Pile ont le leur (`AccueilVersionModele`, testé sous Linux ; `SereniteVue`, `BentoVue`, `InstantVue`, `PileVue`), posé par la racine à la place des onglets, comme l'activité de la version remplace MainActivity ; la fiche d'un trophée neuf et le bilan de la semaine s'y ouvrent comme au Classique (23-24/11).

### 16. Séance, journal, parcours

- **Sources** : `SessionActivity.kt`, `PratiqueCalme.kt`, `SouffleView.kt`, `HitbodedutCard.kt`, `ChizukCard.kt`, `CelebrationActivity.kt`, `Confettis.kt`, `NoteDialog.kt`, `JournalActivity.kt`, `JournalPlus.kt`, `ParcoursActivity.kt`.
- **Critère de fin** : avec une horloge injectée, un test d'interface mène une séance d'une minute jusqu'au bravo, écrit une note, et retrouve la journée au journal ; un abandon montre « 'Hazak ! » et n'inscrit rien ; une séance commencée à 23 h 59 s'inscrit la veille.

### 17. La séance hors de l'app

- **Sources** : `SessionService.kt`, `Notifications.kt` ; § 2.2.1.
- **Livrable** : Live Activity et Dynamic Island, notification de fin, option « minuterie système », actions « Commencer » et « Terminer », réconciliation au retour.
- **Critère de fin** : tests : une séance de 20 minutes constatée trois heures plus tard inscrit 20 minutes au jour de son début ; une séance sans durée oubliée est plafonnée à 240 ; « Terminer » avant une minute pleine n'inscrit rien. Captures de la Live Activity dans ses trois états (reste, écoulé, masqué).
- **État (23/11)** : fait, compilé par la CI, pas encore vu sur un téléphone. La réconciliation et ses trois tests (SeanceEnCoursTests) ; la Live Activity sur ActivityKit (`App/Services/Activite.swift`, attributs dans `Widgets/Commun`, `NSSupportsLiveActivities`), posée et retirée par `SeanceEnCours`, ce qu'elle montre testé (`SeanceAffichee` : reste, écoulé, masqué) ; l'écran verrouillé et l'île dynamique (`Widgets/SeanceActivite.swift`, minuteur `Text(timerInterval:)`) ; « Terminer maintenant » sans ouvrir l'app (`TerminerSeanceIntent`, aussi sur le widget de la série) ; la notification de fin posée par le planificateur (tâche 19). L'option « minuterie système » (23/11), propre à iOS et éteinte d'origine : une alarme d'AlarmKit à l'heure de la fin d'une séance minutée, qui sonne malgré le silencieux et la concentration (le son de fin d'Android, `SessionService.finishSession`, que la notification d'iOS tait en silencieux) ; posée au début (`SeanceEnCours`, `MinuterieSeance.swift`), retirée par « Terminer » et « Abandonner », laissée sonner seule au terme ; l'interrupteur des réglages demande l'autorisation des alarmes (`NSAlarmKitUsageDescription`) et reste éteint sans elle ; testé sous Linux sur un faux (`MinuterieSeanceTests`), l'adaptateur dans `App/Services/Minuterie.swift`. Une alarme à heure fixe plutôt qu'une minuterie d'AlarmKit : la Live Activity montre déjà le décompte (et le tait sous « Masquer le décompte »), et un décompte d'AlarmKit demanderait sa propre Live Activity. Restent les captures (la CI ne montre pas l'écran verrouillé) et l'essai de l'alarme sur un téléphone (recette R3).

### 18. Musique et ambiances

- **Sources** : `MusicActivity.kt`, `MusicLibrary.kt`, `MusicPlayer.kt`, `MiniLecteur.kt`, `Ambiance.kt`, `MusiquePlay.kt`.
- **Critère de fin** : `AmbianceTest` porté et vert (mêmes échantillons que sur Android) ; test de la file de lecture : suivant, « précédent » qui reprend le morceau après 3 s, aléatoire sans redite, morceau illisible sauté ; un fichier ajouté est copié et survit à un relancement ; captures de l'écran Musique et du mini-lecteur.

### 19. Rappels, alertes, première TestFlight

- **Sources** : `Reminder.kt`, `RemindersActivity.kt`, `ChabbatAlerte.kt`, `LevanaAlerte.kt`, `BootReceiver.kt` ; § 2.2.2.
- **Livrable** : le planificateur branché sur les notifications du système, les actions « Commencer » et « Plus tard », l'écran des rappels, la tâche de rafraîchissement, un écran de diagnostic qui liste les notifications en attente ; la construction `SANS_BARRIERE` en TestFlight interne.
- **Critère de fin** : sur simulateur, les demandes en attente sont exactement celles du plan ; **recette R3** réussie.
- **Où** : macOS, iPhone.
- **État (23/11)** : le planificateur branché (`PlanificateurNotifications`, Ecrans : l'attente égale le plan, testé sous Linux sur un faux centre ; `App/Services/Notifications.swift` sur `UNUserNotificationCenter`, 56 notifications au plus), repassé au lancement, au premier plan, en arrière-plan, au début et à la fin d'une séance et après chaque réglage, présentation, rappel ou vol ; « Commencer » et « Plus tard » ; un toucher ouvre la séance, Birkat haLevana ou la prière du vol (`LienApp`) ; le trophée annoncé noté une fois ; l'écran des rappels (`RappelsModele`, `RappelsVue`, ouvert depuis les Livres) avec la demande partagée des notifications. Restent : la tâche de rafraîchissement en arrière-plan (`BGAppRefreshTask`), l'écran de diagnostic des notifications en attente, la construction TestFlight et la recette R3, qui demandent un téléphone.

### 20. Paliers et trophées à l'écran

- **Sources** : `PaliersActivity.kt`, `TropheeDessin.kt`, `FicheTrophee.kt`, `AnimationsTrophees.kt`.
- **Critère de fin** : l'analyseur de chemins lit sans erreur les 9 formes et les 11 icônes de `trophees_formes.json` ; captures des 9 formes dans les 5 métaux ; avec un journal forgé, un trophée neuf est fêté une fois à l'accueil, et rien n'est fêté au tout premier passage.

## D. Les textes

### 21. Le lecteur et le siddour

- **Sources** : `SiddurLectureActivity.kt`, `SiddurActivity.kt`, `ReglagesLecture.kt`, `PoliceHebraique.kt`, `RepriseFavoris.kt` ; § 2.2.9.
- **Critère de fin** : captures de Cha'harit un jour ordinaire, un Roch 'Hodech et un jour de jeûne, dans les trois rites, à mettre en regard de `captures-calendrier/` ; un test d'interface ouvre Likoutei Moharan, saute au signet 300, change la taille, et retrouve le même bloc en tête ; la galerie montre un verset vocalisé dans les sept polices ; aucune image dans l'écran de lecture.

### 22. Tehilim, Tikoun, Tefilot, livres, sources, 'hizouk

- **Sources** : `TehilimActivity.kt`, `TehilimLectureActivity.kt`, `TikkunFlowActivity.kt`, `TefilotActivity.kt`, `LibraryActivity.kt`, `LibrarySubSectionActivity.kt`, `LibraryEntryActivity.kt`, `ChizukActivity.kt`.
- **Critère de fin** : un test d'interface lit la portion du jour, pose un marque-page sur un verset et le retrouve ; « J'ai dit le Tikoun en entier » fait gagner le premier trophée du Tikoun ; « Un autre » ne redonne pas le même texte ; un article protégé ne montre que sa fiche.

### 23. Halakha, hilloulot, recherche

- **Sources** : `HalakhaActivity.kt`, `HilloulotActivity.kt`, `RechercheActivity.kt` ; § 2.2.10.
- **Critère de fin** : une recherche rend ses résultats groupés en moins de 300 ms sur simulateur, mesurés par le test ; un résultat par texte, 30 par sorte ; la hilloula du jour s'ouvre avec sa biographie et sa source ; l'écran de la halakha passe au lendemain sans écraser un jour choisi.

## E. Le ciel

### 24. Zmanim, calendrier, lieu, partage

- **Sources** : `ZmanimActivity.kt`, `VueJour.kt`, `CalendrierActivity.kt`, `ChoixLieu.kt`, `Levana.kt` (dessin), `PartageJour.kt`.
- **Critère de fin** : captures des mêmes jours que `captures-calendrier/zmanim-*.png`, mêmes ajouts, mêmes horaires à la minute ; avec la position simulée, le lieu devient « Ma position · près de … » en précision approximative ; l'image de partage est engendrée par un test.
- **État (23/11)** : la position du téléphone (`App/Services/Lieu.swift` : CoreLocation, approximative par défaut, `NSLocationDefaultAccuracyReduced`, raison traduite dans `Chaines/InfoPlist.xcstrings`) branchée sur `LieuModele` : « Ma position · près de … » d'après la ville la plus proche, coordonnées exactes pour le calcul, reprise sans bruit quand elle est permise, et ses messages ; le choix d'une ville reste. Le calendrier (`CalendrierVue`, ouvert depuis Zmanim) et l'ajout de temps (`AjoutTempsVue`) ; le partage du jour (`PartageJourLien` : l'image de `PartageImage` rendue au moment de partager). Restent les captures des jours de `captures-calendrier/` et l'essai de la position simulée.

### 25. Boussole et widgets

- **Sources** : `BoussoleActivity.kt`, `BoussoleDessin.kt`, `BoussoleView.kt`, `BoussoleWidget.kt`, `StreakWidget.kt`, `VignetteDecor.kt`, `ZmanimVignette.kt` ; § 2.2.3, § 2.2.5.
- **Critère de fin** : captures des widgets dans les trois familles et sur l'écran verrouillé, en clair, sombre et teinté ; captures de la boussole pour six caps. La boussole réelle se voit en recette R4.
- **État (23/11)** : la boussole branchée (`App/Services/Boussole.swift` : CoreMotion, la gravité et le champ calibré, la matrice de `getRotationMatrix` et `remapCoordinateSystem` portée et testée, `Boussole.matriceCoreMotion` et `remapper` ; la calibration de `CMMagneticFieldCalibrationAccuracy`), ouverte depuis Zmanim et son widget. Les widgets réels (`ios/Widgets`) : la série en trois tailles, les trois vignettes des zmanim sur `Chronologies` (une entrée par zman et toutes les dix minutes), leur pendant de l'écran verrouillé, la boussole ; ils lisent le conteneur du groupe d'apps, dans la langue de l'app, aux couleurs choisies. Depuis le 23/11, la grande série porte le texte de 'hizouk du jour (StreakWidget.texteDuJour : `WidgetTexteDuJour`, testé ; chizuk.json copié dans l'extension), et la boussole la rose d'Android avec le hassid de dos (BoussoleDessin.rose, sa pose féminine comprise). Restent les captures (la CI ne pose pas de widget) et la recette R4.

### 26. Vol à l'écran

- **Sources** : `VolActivity.kt`, `LecteurBillet.kt`, `VolAlerte.kt`.
- **Critère de fin** : un test d'interface saisit « El Al Lyon TLV demain 11h » et obtient la carte du vol puis la frise ; un billet PDF d'essai est lu par Vision ; les notifications du vol posées égalent le plan ; sans adresse de relais, aucun élément des services en ligne n'apparaît et aucune requête ne part.
- **État (23/11), la part du lieu** : le relevé GPS (`LieuSysteme(precision: .gps)` : la position précise demandée pour une fois, clé « vol » de `NSLocationTemporaryUsageDescriptionDictionary`, 2 min 30 d'attente, sans réseau) recale la route ; les rappels du vol passent par le planificateur (les quatorze places du plan, le texte du siddour à ouvrir). Les services en ligne restent hors du port (D10).

## F. La barrière

### 27. Barrière I : l'app, le bouclier, l'action

- **Sources** : `GateStatus.kt`, `BlockerView.kt`, `AppPickerActivity.kt`, `Divulgation.kt`, `SettingsActivity.kt` (cartes de la barrière) ; § 2.1.
- **Livrable** : l'écran et sa carte d'état, l'explication avant l'autorisation, le sélecteur, les deux magasins, l'extension du bouclier (trois visages, textes lus dans `etat.json`), l'extension d'action (commencer, déjà faite, plus tard), la boîte, l'aide-mémoire de la liste d'Android.
- **Critère de fin** : la réplique du bouclier en captures, trois visages × trois langues ; les tests du paquet `Barriere` restent verts ; la construction de développement s'installe sur l'iPhone et le bouclier « rien de fait » paraît.
- **Où** : macOS, iPhone.
- **Fait (23/11, vérifié sous Linux et compilé par la CI macOS, jamais vu sur un iPhone)** : la règle du bouclier dans
  `Barriere` (`PlanBouclier` : invite et son sous-menu, deuxième page, séance, essai, bouclier resté posé à tort ; les
  gestes de GateService), le dossier partagé (`FichiersBarriere` : instantané, boîte, journal, sélection et son
  appareil), l'instantané vu avec la boîte ; dans `Coeur`, les textes, l'apparence (palette, personnage du jour) et la
  boîte versée au journal (`EtatBarriere.verser`) ; l'adaptateur de l'app (`App/Services/TempsEcran.swift` :
  FamilyControls, les magasins, la synchronisation à chaque changement et à chaque retour) ; les écrans de l'aperçu (la
  réplique, l'essai réel), du choix des applications (`FamilyActivityPicker`, `Label(jeton)`, limite de 50,
  aide-mémoire d'Android) et de la dédicace ; les extensions `Bouclier` et `BouclierAction` (« Commencer » ouvre l'app
  par `.openParentalControlsApp`, avec une notification de repli). Reste à l'iPhone : les captures et le critère.

### 28. Barrière II : la surveillance, le diagnostic

- **Livrable** : l'extension de surveillance et ses cinq activités, l'essai réel, le journal de la barrière, les états propres à iOS, la mise à jour de `etat.json` à chaque changement.
- **Critère de fin** : **recette R4** réussie.
- **Où** : iPhone.
- **Fait (23/11, même réserve)** : l'extension `Surveillance` et ses cinq activités (`Planification` : fenêtre, minuit,
  report, séance, essai ; un rendez-vous unique planifié à la minute pleine qui suit, avec son jour), l'essai réel de
  deux minutes, le journal de la barrière (`JournalBarriereVue`, à partager), les cinq états d'iOS sur la carte d'état et
  leur geste (rendre l'accès, choisir de nouveau, relancer la surveillance ; le bouclier désaccordé corrigé et noté),
  `etat.json` réécrit à chaque changement du journal ou des réglages. Le magasin `seance` du § 2.1.2 est fondu dans
  `barriere` : le visage se choisit à l'affichage. Reste la recette R4.

## G. Finir

### 29. Accessibilité, iPad, performance

- **Critère de fin** : l'audit d'accessibilité des tests d'interface passe sans défaut sur chaque écran ; chaque élément de l'accueil, de la séance et d'un texte du siddour porte un libellé d'accessibilité dans les trois langues (vérifié par test) ; captures iPad en deux colonnes ; mesures tenues : premier écran en moins de 400 ms, défilement du plus long livre sans image perdue ; l'app pèse moins de 200 Mo.
- **Où** : macOS.
- **Fait (23/11)** : l'app est lancée et photographiée sur le simulateur (`ios-captures.yml`, ECRANS.md « Les
  captures ») : les 41 écrans de `Captures.ecrans` (le Jour, le volet, la séance, le bravo, la note, les Livres et
  chacun de leurs textes, le Chemin, les réglages, Zmanim, le calendrier, la boussole, les rappels, le vol, la
  musique, la barrière, la dédicace, les accueils Sérénité, Bento, Instant et Pile, la fête d'un trophée, le bilan) dans les
  cinq langues sur iPhone, puis en sombre, aux tailles d'accessibilité de Dynamic Type et sur iPad ; aucun
  plantage (un plantage ferait échouer le travail, avec son rapport). L'app tourne sur iPad
  (`TARGETED_DEVICE_FAMILY` 1,2, toutes les orientations) avec les marges des grands écrans d'Android
  (`GrandEcran` : values-w600dp à w1200dp), la barre de départ comprise ; le Jour couché se met en deux colonnes,
  les anneaux à côté de l'en-tête (layout-land), photographié couché par le test d'interface (`XCUIDevice`).
  L'audit d'accessibilité d'Xcode (`UITests/AuditAccessibiliteTests.swift`) passe sur chaque écran et liste ses
  défauts dans le résumé du travail. Corrigé d'après les captures : la barre d'onglets ne couvre plus la séance,
  le lecteur ni les autres écrans poussés (comme les activités d'Android) ; la bande des signets du lecteur ne prend
  plus la moitié de l'écran ; les chiffres du Chemin tiennent sur une ligne ; le titre des conseils n'est plus
  coupé ; « English » au lieu de « تونسي » dans les réglages en arabe ; « Monday » dans les Tehilim en espagnol ;
  les titres des Livres, du bravo et du volet suivent Dynamic Type ; les humeurs de la note se disent comme sur
  Android (`journal_humeur_n`).
- **Fait (24/11)** : l'audit d'accessibilité fait échouer le travail des captures (`ios-captures.yml`) au premier
  défaut. Des 174 défauts du 23/11 (dont 17 écrans à l'audit inachevé), il n'en reste aucun hors des faux positifs
  connus, tolérés chacun avec sa raison (`AuditAccessibiliteTests.tolerance`, liste « Tolérés » du résumé) : aucune
  taille de police fixe (`tailleSp`, `policeHebraique`, @ScaledMetric au centième) ; au-delà de la taille ordinaire
  du texte, rien ne se tronque (`lignesAuPlus`, `uneLigne`) ; aux tailles d'accessibilité les rangées se mettent en
  colonne (`RangeeAdaptable` : semaine du Jour, chiffres du Chemin, réglages, boutons de Zmanim, choix du
  calendrier, tuiles de Bento et de Mon parcours), les étagères des Livres prennent deux couvertures, la grille des
  Tehilim trois cases, les tuiles de Bento et les couvertures grandissent avec leur texte, les feuilles s'ouvrent en
  grand ; les bandeaux défilent avec leur page ; les boutons de lecture (« Aa ») sont sous le texte et n'en couvrent
  plus une ligne, couché comme debout ; les onglets de Sérénité et la grille du calendrier passent au visualiseur
  de grand contenu ; 44 points de toucher partout ; le gris discret prend un quart d'encre et les jours à venir de
  la semaine ne sont plus estompés (contraste). Vues/Accessibilite.swift rassemble ces outils.
  L'iPad en deux colonnes, quand la place entre les marges en tient deux de 343 points au moins, celle du plus
  petit iPhone (`GrandEcran.deuxColonnes(place:)`, testé sous Linux : l'iPad debout sauf le mini, couché sauf le
  Pro 11 pouces, à qui la marge de w1200dp ne laisse que 570 points ; jamais l'iPhone, même couché, ni aux tailles
  d'accessibilité) : `DeuxColonnes` (Vues/GrandEcranVue.swift, un `Layout` qui lit la largeur proposée, sans état)
  met côte à côte les deux moitiés de Zmanim (le jour et ses horaires | Levana, hilloula, halakha, réglages), du
  calendrier (la grille, le jour, Levana, hilloula | halakha, horaires), du Chemin (chiffres et mois | cartes),
  des réglages (langue, apparence, Zmanim, le mode | rythme et la suite) et de l'accueil Sérénité ; ailleurs, la
  colonne de toujours, au point près. Le Jour se met aussi en deux colonnes debout sur l'iPad. Chaque colonne est
  un conteneur d'accessibilité (VoiceOver lit la première, puis la seconde) ; en hébreu, elles s'inversent.
  Photographié en fr et he sur l'iPad 13 pouces, debout et couché (couché, chaque colonne n'a que 361 points, un
  peu moins que l'iPhone 17 Pro : « Calendrier » s'y coupe sur deux lignes dans les boutons de Zmanim), et sur
  l'iPhone, debout et couché, au pixel près comme avant. Les autres écrans gardent une colonne (les Livres et les Tehilim sont déjà
  des grilles, les textes se lisent sur une colonne).
  Les libellés et les mesures, à chaque envoi (`ios-interface.yml`, ECRANS.md « Les libellés et les mesures ») :
  l'app compilée une fois en Release pour le simulateur, puis deux tests d'interface. `LibellesTests` ouvre
  l'accueil, la séance et Cha'harit en fr, en, he, es et ar-TN et juge ce que VoiceOver lit : l'audit des
  descriptions d'Xcode dans chaque langue, chaque bouton, onglet ou champ sans libellé, toute clé ou gabarit non
  résolus, tout libellé anglais ou espagnol identique au français, tout mot latin en hébreu ou en arabe ; tolérés,
  chacun avec sa raison : « Sections » (le même mot en anglais, comme Android), la référence d'une source en espagnol
  et en arabe (`Reference.localise` ne la rend qu'en anglais et en hébreu, comme Android). Relevé sur la CI (runs
  45401611745, 45410886554 et 45457864463) : un seul défaut, dans les cinq langues, l'image de la hitbodedout guidée
  de la séance (décorative, mais atteinte par VoiceOver sans description). `Image(decorative:)` n'y a rien fait : le
  contenu de la séance portait `accessibilityHidden(modele.calme)`, et hors du calme ce false l'emportait sur le true
  de ses enfants ; corrigé par `accessibilityHidden(true, isEnabled: modele.calme)`, qui ne pose rien hors du calme
  (de même pour le voile des trophées neufs). Runs 45468876947 et 45490166257 : **aucun défaut** dans les cinq
  langues (accueil, séance, Cha'harit : de 44 à 65 éléments vérifiés par écran), six tolérés, chacun avec sa raison
  (« Sections » en anglais ; la référence d'une source, deux fois en espagnol, trois en arabe) ; le test échoue au
  premier défaut.
  `MesuresTests` mesure, l'app écrivant elle-même ses temps (« -mesures », App/Mesures.swift) : chaque étape du
  lancement depuis le démarrage du processus, avec son temps de calcul ; l'ouverture du plus long livre (le
  Kitsour Yalkout Yossef, 1 048 chapitres, 15 440 lignes, `LectureModele.mesure`) ; son défilement, que l'app fait
  elle-même en comptant ses images (`DefilementMesure`) ; `XCTApplicationLaunchMetric`. Le poids : **155,5 Mo**
  (155 452 773 octets, le .app en Release pour le simulateur, x86_64, sans signature : la musique 64,4 Mo, les
  contenus 43,5 Mo, le binaire 27,5 Mo, les extensions 14,7 Mo dont les widgets 11,3 Mo), sous les 200 Mo ; le
  travail échoue au-delà. Au simulateur de la CI (iPhone 17 Pro, iOS 26.5, sur un Mac Intel virtualisé), rapporté
  tel quel, sans seuil (ios-interface.yml dit pourquoi) : premier écran à 12,9 s du démarrage (médiane de huit
  lancements, de 11,3 à 15,0 s), l'accueil prêt à 13,9 s ; le détail, sur deux lancements du passage suivant :
  `main` à 3,1–3,7 s, les modèles faits à 6,5–6,7 s, la première image à 10,0–10,3 s, le temps de calcul suivant le
  temps écoulé (6,6 à 7,2 s de calcul à la première image) ; le plus long livre : texte lu en 1,2–1,3 s, lignes
  faites en 45–49 ms, première image 3,2 s plus tard. Au doigt, chaque geste d'un test d'interface faisait
  photographier tout l'arbre d'accessibilité du livre ouvert, sur le fil principal de l'app (15 à 30 s par geste) :
  ce défilement-là ne mesurait que ces photographies ; d'où le défilement fait par l'app.
  Le 24/11 au soir, avant puis après la liste des chapitres (run 45457864463, puis 45468876947 et 45490166257, même
  simulateur) : le poids, **155,5 puis 155,8 Mo** (155 849 821 octets : la musique 64,4 Mo, les contenus 43,5 Mo, le
  binaire 27,9 Mo, les extensions 14,7 Mo dont les widgets 11,3 Mo, les images 1,6 Mo, les chaînes 1,6 Mo, les
  polices 1,4 Mo) ; le premier écran à **8,3 s, puis 11,1 et 8,0 s** du démarrage (médianes de huit lancements ; le
  run 45468876947 partageait la machine avec deux travaux de captures, et le temps de calcul a suivi : 9,4 s à la
  première image contre 6,1 et 5,7 : le simulateur ne dit rien de l'iPhone) ; l'ouverture du plus long livre, avec
  la bande de 1 048 signets : texte lu en 2,4 s, lignes faites en 78 ms, **première image 12,1 s plus tard** (29,7 s
  du lancement à l'affichage) ; avec la liste des chapitres : texte lu en 1,5 puis 2,0 s, lignes en 48–50 ms,
  **première image 0,9 puis 1,4 s plus tard** (15,1 puis 17,0 s du lancement à l'affichage) ; son défilement par
  l'app (dix secondes vers la fin à 3 000 points par seconde, trois vers le début, environ 38 400 points) : avec la
  bande, 158 images en 13,05 s, 111 accrocs, **631 images perdues**, 796 ms d'accroc par seconde, le plus long
  361 ms ; avec la liste, 746–747 images en 13,0 s, 21–23 accrocs, **33–34 images perdues**, 42–44 ms d'accroc par
  seconde, le plus long 107–158 ms.
  Les mesures d'XCTest (`XCTApplicationLaunchMetric`) ne sortent pas du paquet de résultats (liste vide).
  La liste des chapitres (FLECTURE-03, comme SiddurLectureActivity) : au-delà de quarante sections, « Chapitres (n)
  ▾ » à la place de la bande, à droite dans toutes les langues, qui ouvre la liste filtrable (« Numéro ou mot »,
  `Chapitres.filtrer`, paresseuse) ; un chapitre touché passe en tête et la liste se ferme, rouverte elle repart
  entière (`LectureModele.feuilleChapitres`, `ouvrirListeChapitres` ; testé sous Linux sur le Kitsour Yalkout
  Yossef et un texte court qui garde sa bande). Photographiée en fr, he et ar, en sombre et aux tailles
  d'accessibilité (runs 45470677593 et 45470817665, captures « chapitres »).
  Le défilement automatique partout où Android l'a : la barre des sources de la bibliothèque, et une barre de lecture
  à la halakha (le Ben Ish 'Haï compris) et aux hilloulot, sans lune ni langues comme Android (A−, %, A+, la police,
  le défilement, masquer, replier ; `TehilimBarreLecture` avec `avecNuit` et `avecLangues` faux) ; dix vitesses, la
  troisième d'origine, le niveau commun aux écrans de lecture. Il s'arrête au bout, à la pause, au masquage, l'écran
  parti, l'app en arrière-plan, et au doigt posé n'importe où sur le texte, sur une partie qui se touche aussi
  (`ToucherDuTexte` voit l'appui et le laisse passer, comme l'indicateur de défilement d'Android). L'écran allumé se
  demande sous un nom (`EcranAllumeDemandes`) : le défilement qui s'arrête rend l'écran à ce qu'il était. Le réglage
  « Garder l'écran allumé pendant la lecture » ne faisait rien sur iOS : `VeilleLecture` (FLECTURE-01) garde l'écran
  allumé dix minutes après le dernier toucher au lecteur, aux Tehilim, au Tikoun et à une entrée de la
  bibliothèque, si le réglage le veut. Photographié en fr et he, barres dépliées (« halakha-barre »,
  « hilloulot-barre », « source-barre », run 45470677593). L'audit des captures couvre deux écrans de plus,
  « chapitres » et « source » (Likoutei Moharan II, 25) ; ce qu'il a relevé sur les écrans touchés (runs 45470677593,
  45480057201, 45490172262, 45495089938) est corrigé : la bande des boutons de lecture se mesure entière (un
  conteneur, « barre-bas » avec ses marges), la zone visible de la liste des chapitres se mesure une fois la liste
  ouverte, sous son champ de recherche, et les textes courts de la halakha ont la tolérance du lecteur (le toucher
  et l'action « Réglages de lecture » valent pour toute la page) ; un écran « -barre » a les tolérances de son
  écran. Chapitres, halakha, hilloulot, Tehilim, Tikoun : aucun défaut.
- **Reste** : sur le simulateur lent de la CI, l'audit des tailles du texte ne finit pas toujours à temps sur les
  écrans de texte long (le Tikkoun, les trophées, le calendrier, parfois d'autres) : toléré et dit à part, ces
  écrans se voient sur les captures « grand » ; l'audit complet ne passe qu'en français (les captures montrent he
  et ar ; l'audit des descriptions passe dans les cinq langues, `LibellesTests`). À mesurer sur un iPhone, en
  Release (`MesuresTests` depuis Xcode, `XCTHitchMetric` compris) : les 400 ms du premier écran (au simulateur,
  huit à treize secondes, presque tout en calcul de l'app : rien n'en dit encore la part sur l'appareil) et le
  défilement du plus long livre sans image perdue (33 perdues au simulateur, sans processeur graphique) ; le
  simulateur de la CI ne prouve ni l'un ni l'autre. À essayer sur un iPhone, ce qu'aucune capture ne montre : le
  doigt qui arrête le défilement automatique sur une tête de tsadik, une flèche de la halakha ou le bouton de
  Sefaria (sans retarder ni manger leur toucher), l'écran qui ne s'éteint pas pendant le défilement ni dix minutes
  après le dernier toucher, puis s'éteint, et la liste des chapitres sous VoiceOver. L'audit de « source » (25/11) : le
  badge « Source » de l'en-tête était relevé « Dynamic Type en partie » à chaque passage parce qu'il était en
  `.caption2`, qui reste à 11 points de la plus petite taille du texte à la taille ordinaire : il prend 11 points qui
  suivent chaque pas (`tailleSp(11, relativeA: .footnote)`, comme `Etiquette`, qui avait eu le même défaut). Depuis,
  quatre passages de suite sans défaut (run 45527024520, l'écran ouvert depuis la bibliothèque ou directement), et un
  dans le run 45511600916. Le titre, la référence et les premiers paragraphes, relevés avec lui « une fois sur
  deux », ne l'étaient que sur les passages lents (l'audit des tailles du texte à 11 s et plus, contre 7 s) : tout le
  texte visible à la fois, la référence en `.footnote` (un style du système) comprise, ce qui est la marque d'une
  mesure prise avant que l'écran ait fini de grandir, pas d'une police fixe ; sans tolérance ajoutée, à surveiller sur
  les prochains audits complets. L'audit complet en français du 25/11 (run 45530323926, avec le ciel du Jour) : rien à
  la source ni au Jour ; un seul défaut, le contraste du titre de la carte de Sérénité (« Hitbodedout · 20 min »),
  blanc sur le voile sombre de la carte, à 18:1 de son fond uni sur la capture du même passage : relevé depuis le
  paysage continu (encore aux runs 45538900389 et 45547024927), jamais avant, sans qu'on voie ce qui trompe l'audit ;
  toléré par une règle à son nom (`AuditAccessibiliteTests.tolerance`), à regarder avec l'inspecteur d'accessibilité
  d'Xcode. L'audit complet suivant (run 45538900389, sur 73fd05cb) a relevé tout le texte de la note et de la
  présentation « Dynamic Type en partie », le bouton « Enregistrer » du système compris, sur des passages lents (13 s
  et 10 s, contre 7 s) : la même marque que la source plus haut ; ces deux écrans, que le ciel ne touche pas, repassés
  seuls avec le Jour, Sérénité et la source, n'ont plus rien (run 45547024927). Sans tolérance ajoutée. L'audit
  complet suivant (run 45554544337, sur 957d3ae4) a relevé de même tout le texte de Bravo et de la source, et rien à
  la note ni à la présentation, sur des passages qui n'étaient pas les plus lents (11 s et 13 s ; la note, à 13 s,
  sans rien) : un écran au hasard, un audit complet sur deux. L'audit refait donc un second passage des tailles du
  texte quand il relève « Dynamic Type en partie », et seul compte ce qu'il relève les deux fois : une police fixe
  l'est à chaque passage (le badge « Source », le 24/11), ce relevé-là non.

### 30. TestFlight externe, fiche, soumission

- **Livrable** : la fiche (textes, captures engendrées), `PrivacyInfo.xcprivacy` pour l'app et chaque extension, l'écran « Sources et licences » rempli depuis le manifeste, la note à l'examinateur, la voie `release`.
- **Critère de fin** : la construction complète est acceptée en TestFlight externe ; le dossier des écrits du § 6 est complet ; la soumission est prête, et ne part que sur votre accord.
- **Où** : macOS.
- **Fait (06/12, sans compte ni Mac)** : `PrivacyInfo.xcprivacy` pour l'app et chacune des quatre extensions (`ios/Confidentialite/`, ce qui est déclaré et pourquoi dans son LISEZMOI), vérifié dans chaque paquet par `ios-app.yml`. Reste le rapport de confidentialité d'Xcode sur une archive signée.

---

## Les quatre recettes sur l'iPhone

Chacune tient en moins d'une heure. L'ami renvoie la grille remplie et, pour la barrière, le journal partagé depuis l'app.

### R1. Installer (tâche 3)

| # | Geste | Attendu |
| --- | --- | --- |
| 1 | relever l'identifiant de l'appareil | noter par quel moyen |
| 2 | ouvrir le lien d'installation | l'app s'installe |
| 3 | toucher l'icône | iOS demande le Mode développeur ; **noter où le réglage apparaît** |
| 4 | l'activer, redémarrer | l'app s'ouvre, affiche sa version et son identifiant |
| 5 | poser le widget vide | il paraît |

### R2. La barrière en prototype (tâche 4)

| # | Question | Oui / non, remarque |
| --- | --- | --- |
| 1 | L'autorisation individuelle s'obtient-elle ? | |
| 2 | Le sélecteur rend-il les applications, et l'app montre-t-elle leur nom et leur icône ? | |
| 3 | Le bouclier paraît-il avec notre icône, notre titre, nos couleurs ? | |
| 4 | Le sous-menu du bouton secondaire paraît-il, et ses deux entrées arrivent-elles à l'extension ? | |
| 5 | « Commencer » ouvre-t-il MyHitbodedut ? En combien de temps ? | |
| 6 | Après « déjà faite », le bouclier disparaît-il sans autre geste ? | |
| 7 | Désactiver puis réactiver le magasin suffit-il à lever et remettre le bouclier ? | |
| 8 | Un rendez-vous dans 5 minutes réveille-t-il l'extension à l'heure ? Dans 15 ? | |
| 9 | Le bouclier survit-il à la fermeture de l'app ? Au redémarrage ? | |
| 10 | Le journal écrit par les extensions se lit-il dans l'app ? | |
| 11 | Le nom de l'application retenue se lit-il dans le bouclier ? | |
| 12 | Autorisation retirée dans les Réglages : que montre l'app au retour ? | |

### R3. Une matinée sans barrière (tâche 19, par TestFlight)

| # | Geste | Attendu |
| --- | --- | --- |
| 1 | importer la sauvegarde d'Android | « N journées importées », la série est la bonne |
| 2 | séance de 15 minutes avec musique, écran éteint | la musique tient, s'éteint en fondu, le bravo attend au retour |
| 3 | séance de 5 minutes en silence, téléphone en mode silencieux | la notification de fin paraît ; avec « minuterie système », elle sonne |
| 4 | regarder l'écran verrouillé pendant une séance | le décompte y est ; « Terminer » fonctionne |
| 5 | rappel réglé à dans dix minutes | il arrive ; « Plus tard » le renvoie 30 minutes après |
| 6 | écran de diagnostic | aucune notification prévue un samedi ni un jour fait |

### R4. La barrière complète (tâche 28, construction de développement)

| # | Geste | Attendu |
| --- | --- | --- |
| 1 | « Faire un essai » | le vrai bouclier, « APERÇU, AUCUN EFFET », puis il se lève |
| 2 | fenêtre réglée pour commencer dans 20 minutes | à l'heure, l'application choisie montre le bouclier |
| 3 | « Commencer maintenant » | l'app s'ouvre sur la séance qui démarre |
| 4 | ouvrir l'application retenue pendant la séance | « Hitbodedout en cours » |
| 5 | fin de la séance, app fermée | tout est levé ; la journée est inscrite pour la durée choisie |
| 6 | le lendemain : « Plus tard », 5 puis 15 minutes | le bouclier revient à l'heure, à une minute près |
| 7 | « Je l'ai déjà faite » | levé jusqu'au lendemain ; « Validée sans minuteur » |
| 8 | « Pause aujourd'hui » | levé ; l'état dit « Jour sans obligation » |
| 9 | fenêtre de nuit, 21:00 – 02:00 | la séance de 21 h 30 couvre jusqu'à 2 h |
| 10 | redémarrer le téléphone dans la fenêtre | le bouclier est toujours là |
| 11 | éteindre le mode | plus aucun bouclier |
| 12 | carte d'état, à chaque étape | elle dit vrai ; le journal de la barrière raconte la même histoire |
| 13 | boussole dehors, à plat puis tenue droite ; widgets posés | la direction est stable ; les widgets suivent l'heure |

## Suivi d'Android main (refonte du 13/11, audit du 16/11, langues du 17/11)

La ligne iOS a repris l'Android de main le 17/11 (modèle, vecteurs, export), puis ses écrans le 20/11. Ce qui est
fait est vérifié sous Linux (modèles d'écran et règles) ; depuis le 22/11, toutes les vues sont compilées par la CI
macOS (`ios-vues.yml`, puis `ios-app.yml`) : plus aucune n'est en chantier.

| Sujet d'Android | Fait sur iOS | Reste |
| --- | --- | --- |
| Trois onglets (nav_main.xml) : Le Jour, Les Livres, Le Chemin | `Onglet`, `AccueilModele.entete` (date hébraïque → Zmanim, roue → réglages, ciel du moment, `CielDuJour`), `CheminModele` ; `Racine`, `CheminVue`, `EnteteJour`, `AccueilVue` (le Jour entier : anneaux, plaque, bande, relance, cartes du moment), la barre de départ et son volet sur les trois onglets (`BarreDepart`, `feuilleDepart`, `AccueilModele.volet`), `TextesVue` (les trois rayons, `TextesModele.rayons`), le mois en barres au Chemin (`GraphiqueMois`), la fête des trophées neufs à l'accueil (`TropheeFeteModele` ; la fiche qui se retourne, les confettis et les étincelles par-dessus les onglets, `feteDesTrophees` ; la phrase et les étincelles d'un palier autour de la médaille du grade) | — |
| Pastille « Avec Hachem » | `GateStatus.pastilleDe`, `GateRule.geste` d'après Temps d'écran | — |
| Versions de l'app (VersionApp, ChoixVersionActivity) | `VersionApp`, réglage « version_app », `ChoixVersionModele` (et l'aperçu des trois couleurs), ligne des réglages, le choix proposé au retour de la présentation (`AccueilRoute.choixVersion`) ; les accueils Sérénité, Bento, Instant et Pile (`AccueilVersionModele`, `SereniteVue` et son paysage du ciel, `BentoVue` et ses tuiles vivantes, `InstantVue` et son tableau de bord sombre, `PileVue` et ses quatre cartes), posés par la racine à la place des onglets ; leurs polices (Bellefair, Heebo, Secular One, Rubik) ; depuis la fusion du 26/11 : jamais « dans 0 min », le dernier repère du jour le soir, aucune note écrite en clair, le bilan et la fiche des trophées partout, le profil du rite, les petits écrans | — |
| « Continuer ? » et l'horloge de la séance (24/11) | l'option avant de commencer, la question dix secondes avant la fin sur l'écran (quatre réponses) et dans une notification programmée d'avance (trois boutons, une catégorie par suite de réponses) qui agit sans ouvrir l'app (`SuiteDeSeance`) ; la séance prolongée déplace la Live Activity, l'alarme et la notification de fin ; la séance mesurée sur l'horloge qui ne recule jamais (`Horloge.monotone`) | sur un iPhone : la notification et ses boutons écran verrouillé, l'app tuée ; un changement d'heure en pleine séance |
| Espagnol, arabe de Tunisie | localisations es et ar-TN déclarées (`CFBundleLocalizations`, catalogues `Catalogue/` en « ar-TN ») ; `Traducteur.langueDuTelephone` (LangueApp.livree) ; l'app de droite à gauche en arabe | le choix de la langue reste dans les Réglages d'iOS (§ 2.2.7) : iOS n'a pas d'équivalent sûr au sélecteur d'Android dans l'app |
| Audit : Zmanim | question de la région, note du Yom tov chéni, ligne de date, jour hébreu depuis tsét, allumage par rite, « Pas de Ta'hanoun aujourd'hui », deux sorties des Edot ; leurs cartes dans `ZmanimVue`, avec le choix du lieu par les villes ou la position du téléphone (`LieuSysteme`) ; le calendrier, la boussole et le partage du jour depuis Zmanim | — |
| Audit : lecteur | condition « nuit », Ta'hanoun du jour, notes de traduction (partielle, automatique, siddour), office de semaine un Chabbat, liste filtrée des chapitres (`Chapitres.filtrer`, à l'écran au-delà de quarante sections depuis le 24/11 : « Chapitres (n) ▾ ») ; le défilement automatique aussi aux sources, à la halakha et aux hilloulot (24/11) ; les vues du lecteur compilées et ouvertes depuis les Livres, la recherche et le Jour | — |
| Audit : journal, durées | corriger ou retirer un jour (`Store.corrigerJour`), durée réglable refusée sans être ramenée (`DureeSeance.valide`) ; le verrou du journal (VerrouJournal.kt, 23/11 : `VerrouJournal`, `JournalVerrouille`, Ecrans, testés ; LocalAuthentication `.deviceOwnerAuthentication` dans `App/Services/CodeDuTelephone.swift`, `NSFaceIDUsageDescription`) : l'écran du journal, refermé à l'arrière-plan, la note déjà écrite ouverte hors du journal, l'export, la désactivation du verrou, et les notes des accueils Sérénité, Bento et Pile | la vraie demande de Face ID ou du code, sur un téléphone ; le clavier qui n'apprend pas les mots du journal verrouillé (IME_FLAG_NO_PERSONALIZED_LEARNING) n'a pas d'équivalent sur iOS |
| Audit : vol | durée invraisemblable, zmanim absents, ligne de date et Omer, repli polaire, HaGomel ; `VolVue` (saisie rapide, tuiles, prière du moment, frise, jalons, rappels, fiabilité), ouverte depuis Zmanim ; le billet (`VolBilletBouton` : l'appareil photo par VisionKit, une photo ou un PDF lus par Vision dans `LecteurBilletSysteme`, puis `CarteEmbarquement`) | les services en ligne (D10), le test d'interface de la tâche 26 ; la lecture du billet par l'appareil photo et le relevé GPS (`LieuSysteme`, branché) restent à essayer sur un téléphone |
| Audit : réglages, présentation | alerte de Chabbat, écran allumé en lecture (le réglage, et depuis le 24/11 `VeilleLecture` aux quatre écrans de lecture), historique de Chabbat daté, présentation sans la page de la barrière en construction SANS_BARRIERE | — |
| Les arrière-plans animés et le ciel continu (24/11, branche `claude/arriere-plans-animes` d'Android) | le ciel du moment sur toute la page du Jour, pas dans la plaque (« sur toute la page, pas dans le logo dans les anneaux ») : `Soleil` (NOAA, comparé à NOAACalculator de KosherJava, `VecteursSoleil.kt`), `CielContinu` (les clés du matin et du soir, la lune du mois hébreu), `TeintesCiel` (chaque palette garde l'encre à 7:1, le reste à 4,5:1, marge 0,05, à toute heure), `PlanCiel` (l'arc qui longe les anneaux, les étoiles hors des textes, les nuages), `CielVivant` (les animations et ce qui les arrête), `PaysageCiel` (Sérénité), au bit près, testés sous Linux comme sur Android ; `CielPageVue` en fond du Jour (le dégradé du premier écran, les collines, le sol sous la barre de départ, le soleil puis la lune, les étoiles, trois nuages et les rayons de l'heure dorée peints une fois en images), `CielVivantHorloge` (20 images par seconde au plus ; immobile avec Réduire les animations, en Économie d'énergie, app inactive, écran caché), `SereniteCiel` continu ; la légende des anneaux à l'encre de texte de la semaine et de la série ; les captures à heure fixe (« ciel-m+03 », « serenite-s-04 », ECRANS.md), le ciel dans sa pose de repos pour les captures et l'audit (« -cielImmobile »), le Jour sur son papier pour l'audit (« -cielPapier » : le contraste sur le ciel est celui de TeintesCielTests) ; photographié le 25/11 aux quatorze heures des captures d'Android, en fr, he et ar, clair, sombre, texte AX3 et iPad, et Sérénité à quatre heures (runs 45538894859 et 45538897738) : l'astre suit le même chemin que sur Android (levé à gauche, couché à droite, en hébreu et en arabe aussi), et sur l'iPad en deux colonnes il ne se montre que du côté des anneaux | à voir sur un iPhone : la fluidité des animations et la batterie, le ciel au vrai soleil du lieu au fil d'une journée, VoiceOver qui ne le voit pas, les animations qui s'arrêtent avec Réduire les animations et en Économie d'énergie ; le contraste du titre de la carte de Sérénité dans l'inspecteur d'accessibilité d'Xcode |
| Barrière (GateService) | `Evaluation.bouclier` (invite, séance), `activiteSeance`, séance minutée finie qui honore la fenêtre, pause du soir jusqu'à la fin de la fenêtre de nuit ; les trois extensions, l'adaptateur de Temps d'écran, l'aperçu, le choix des applications, le journal de la barrière (tâches 27 et 28) | l'essai sur un iPhone (recettes R2 et R4) ; sur iOS, le bouclier ne se pose que sur les applications choisies, et la surveillance ne se réveille qu'à ses rendez-vous : le bouclier de la séance part de l'app, qui est devant quand la séance commence |

## Phase 3 : l'app utilisable (22/11)

| Écran | Vue | État |
| --- | --- | --- |
| Le Jour | `AccueilVue`, `BarreDepart`, `feuilleDepart`, `feteDesTrophees` | réel, avec la fête des trophées neufs |
| Les accueils des versions | `AccueilVersionVue` : `SereniteVue`, `BentoVue`, `InstantVue`, `PileVue` ; `ChoixVersionVue` | réels : la version choisie remplace aussitôt les onglets |
| La séance, le bravo, la note | `SeanceVue`, `CelebrationEcran`, `JournalNoteVue` | réels, avec la musique, l'ambiance et le mini-lecteur ; la Live Activity et l'île dynamique (`Widgets/SeanceActivite.swift`) |
| La musique | `MusiqueVue` sur `MusiqueLecteur`, ouverte depuis le volet ; `App/Services/Musique.swift` (AVAudioPlayer, AVAudioEngine, copie des morceaux ajoutés, pochettes) | réelle ; le mini-lecteur (`MusiqueMiniLecteurVue`) posé sur l'écran de séance |
| Les Livres | `TextesVue` ; siddour, lecteur, Tehilim, Tikoun, Tefilot, sources et livres, halakha, hilloulot, recherche, 'hizouk, conseils | réels |
| Le Chemin | `CheminVue` (et le mois en barres), `JournalVue`, `ParcoursVue`, `PaliersVue` | réels |
| Les réglages | `ReglagesVue`, `ChoixVersionVue`, `DedicaceVue` | réels, avec la dédicace |
| La barrière | `ApercuBouclierVue` (la réplique et l'essai réel), `ChoixApplicationsVue` (le sélecteur d'Apple), `JournalBarriereVue` ; `App/Services/TempsEcran.swift` ; les extensions `Bouclier`, `BouclierAction`, `Surveillance` | réels, compilés ; Temps d'écran ne tourne pas sur le simulateur : rien n'est vu avant l'iPhone (recette R4) |
| Zmanim | `ZmanimVue`, `CalendrierVue`, `AjoutTempsVue`, `PartageJourLien` | réels, avec la position du téléphone, le calendrier, l'ajout de temps et le partage du jour |
| Le vol | `VolVue`, `VolBilletBouton` | réel, hors ligne, avec le billet (appareil photo, photo, PDF) et le relevé GPS |
| La présentation | `PresentationVue` | réelle |
| La boussole, les rappels | `BoussoleVue` sur CoreMotion, `RappelsVue` | réels |
| Les widgets, la Live Activity | `ios/Widgets` : la série, les trois vignettes des zmanim et l'écran verrouillé, la boussole, la séance | réels ; les notifications et leurs boutons, par le planificateur |

Le journal et les réglages vivent dans les fichiers du dossier de l'app (`PersistanceFichiers` sur l'acteur
`Depot`) ; les notifications locales et leur planificateur, l'icône, la musique, Temps d'écran, la position, la
boussole, la Live Activity et les widgets ont leurs adaptateurs (`ios/App/Services`, `ios/Widgets`). Rien de ce qui
touche le téléphone (la position réelle, une notification qui paraît, un widget posé, la Live Activity, Temps d'écran)
n'a encore été vu sur un appareil : la CI compile et teste sur simulateur. Depuis le 23/11, elle lance aussi l'app sur
le simulateur et photographie chaque écran de ce tableau, sur iPhone et iPad, dans les cinq langues (`ios-captures.yml`,
ECRANS.md « Les captures », tâche 29) : chaque écran est vu tourner, sans plantage ; ce qui ne tourne que sur un
appareil (Temps d'écran, capteurs, notifications, widgets) n'y paraît que par ce que l'app en montre.

## Hors de ces trente tâches

- Le vol en direct (relais en ligne, écrits d'OpenSky et d'adsbdb : décision D10).
- La synchronisation entre iPhone et iPad (D7).
- Le passage des trois plateformes à KosherJava 3.x (D4).
- L'extension de l'export d'Android (D8), qui est une demande sur `android/`.
- Spotlight, le filtre de mode de concentration, le Centre de contrôle (§ 2.4) : une session chacun, quand vous le voudrez.
- Apple Watch, Mac.
