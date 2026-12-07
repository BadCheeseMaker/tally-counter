# Countarok 1.8.6

Countarok est un compteur Android hors ligne, pensé pour une utilisation rapide sur le terrain.

## Onglets

- **Compteur** : compteur simple avec un total et deux très grands boutons `−` et `+`, faciles à utiliser avec des gants.
- **Personnes** : trois compteurs indépendants — Adultes, Enfants et Chiens — avec pictogrammes violets et total général.
- **SIERA** : suivi des véhicules autorisés, des véhicules redirigés et des événements détaillés avec historique horodaté.
- **Réglages** : thèmes, accents, ordre des onglets et informations sur l’application.

Les onglets restent réorganisables depuis Réglages. Les données sont stockées localement sur l’appareil.

## SIERA

Chaque ajout de véhicule enregistre la date et l’heure. Le bouton **Nouvel Événement** permet d’enregistrer un motif et une description du véhicule ou de l’individu. Chaque ligne d’historique est consultable. Quand aucun élément n’est présent, le message affiché est « Aucun rapport pour le moment. »

Le bouton en forme de flèche circulaire, à droite du titre **HISTORIQUE**, réinitialise les compteurs de véhicules et efface tout l’historique SIERA après confirmation.

Le bouton rouge **Appel d’urgence**, accompagné d’un pictogramme téléphone, ouvre le composeur Android avec le numéro **117** prérempli. L’utilisateur doit encore appuyer sur le bouton d’appel dans l’application Téléphone. Countarok ne déclenche pas d’appel automatiquement. Le réglage de délai et le compte à rebours ont été supprimés.

## Apparence

- Auto, Nuit, AMOLED noir pur, Clair, Océan, Forêt et le skin secret **Pattounes**.
- Le thème Clair utilise un fond blanc, des cartes blanches, des surfaces secondaires gris pâle et du texte sombre ; les couleurs d’accent restent celles choisies dans Galerie.
- Accents Violet ou Dynamique.
- Le skin Pattounes se débloque en touchant dix fois la truffe du malinois sur la page d’informations de l’application.
- Le portrait pixel art de la mascotte est inclus dans les ressources de l’application ; la photo originale n’est pas incluse.

## Informations et code source

Le crédit développeur est **BadCheeseMaker**. La page d’informations présente la mention « Un petit logiciel open source pour simplifier le quotidien. » et un lien vers le dépôt public :

https://github.com/BadCheeseMaker/tally-counter

Le projet est distribué sous licence MIT. Le pictogramme de chien adapté de Material Design Icons est signalé dans `THIRD-PARTY-NOTICES.md`.

## Compilation APK

Le projet Android se trouve dans `tally-counter/`. GitHub Actions lance la compilation après un push sur `main` ou `master`, ou manuellement depuis **Actions → Countarok - Build APK → Run workflow**.

Le workflow effectue jusqu’à trois tentatives en cas d’erreur temporaire de téléchargement de dépendances. L’artefact s’appelle `countarok-debug-apk` et contient `app-debug.apk`.

Pour compiler localement, il faut Java 17, Android SDK (API 35) et Gradle 8.9 :

```bash
cd tally-counter
gradle --no-daemon assembleDebug
```

## Licence

MIT. Voir [LICENSE](LICENSE).
