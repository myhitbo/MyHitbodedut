# Manifestes de confidentialité

Un `PrivacyInfo.xcprivacy` par cible (exigé par Apple pour l'app et chaque extension), copié à la racine
de son paquet par `project.yml` et `projet-commun.yml`. `ios-app.yml` vérifie qu'il est présent et valide
dans l'app et dans chaque `.appex`.

Ce qui est déclaré, et pourquoi :

| Cible | API à raison requise | Raison |
| --- | --- | --- |
| App, Widgets | `UserDefaults` du groupe d'apps (`Widgets/Commun/Commun.swift`, langue de l'app) | `1C8F.1` : lire et écrire des réglages partagés entre l'app et ses extensions du même groupe |
| App, Widgets | heure de démarrage (`Horloge.monotone` : `clock_gettime`, `kern.bootsessionuuid` ; `ContinuousClock`) | `35F9.1` : mesurer le temps écoulé d'une séance, sans changer l'heure du téléphone |
| Bouclier, BouclierAction, Surveillance | aucune | les extensions n'écrivent que des fichiers du groupe d'apps (`FichiersBarriere`) |

Aucun pistage, aucun domaine de pistage, aucune donnée collectée : rien ne quitte l'appareil (position,
journal et Temps d'écran restent sur le téléphone). Si une fonction en ligne arrive (vol en direct, D10),
ce manifeste et la fiche « Confidentialité de l'app » d'App Store Connect sont à revoir ensemble.

À vérifier à l'audit (plan, étape 8) : le rapport de confidentialité d'Xcode (Product → Archive →
Generate Privacy Report) sur une archive signée, et KosherSwift, qui n'a pas de manifeste propre.
