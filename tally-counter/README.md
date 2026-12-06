# Countarok 1.8.5

Countarok est un compteur Android hors ligne, pensé pour une utilisation rapide sur le terrain.

## Onglets

- **Compteur** : compteur simple avec un total et deux très grands boutons `−` et `+`, faciles à utiliser avec des gants.
- **Personnes** : trois compteurs indépendants — Adultes, Enfants et Chiens — avec pictogrammes violets et total général. Le pictogramme de l’onglet reprend celui de la catégorie Adultes.
- **SIERA** : pictogramme de l’autoroute suisse 4.01 en violet, véhicules autorisés, véhicules redirigés, événements détaillés et historique horodaté.
- **Réglages** : thèmes, accents, ordre des onglets, délai de confirmation de l’appel d’urgence et informations sur l’application.

Les onglets restent réorganisables depuis Réglages. Les données sont stockées localement sur l’appareil.

## SIERA

Chaque ajout de véhicule enregistre la date et l’heure. Le bouton **Événement** permet d’enregistrer un motif et une description du véhicule ou de l’individu. Chaque ligne d’historique est consultable.

Le bouton en forme de flèche circulaire, à droite du titre **HISTORIQUE**, réinitialise les compteurs de véhicules et efface tout l’historique SIERA après confirmation. La flèche suit le même sens que les autres commandes de réinitialisation. La confirmation rappelle que les événements détaillés seront également supprimés.

Le bouton **Appel d’urgence** conserve une double action de sécurité : premier appui, compte à rebours de 3, 5 ou 10 secondes ; second appui, ouverture du composeur Android avec le 117 prérempli. L’appel n’est pas déclenché automatiquement.

## Apparence

- Auto, Nuit, AMOLED noir pur, Clair blanc, Océan, Forêt et le skin secret **Pattounes**. Le thème Clair utilise un fond blanc et du texte sombre, tandis que les thèmes sombres utilisent du texte clair.
- Accents Violet ou Dynamique.
- Le skin Pattounes se débloque en touchant dix fois la truffe du malinois sur la page d’informations de l’application.
- Le portrait pixel art de la mascotte est inclus dans les ressources de l’application ; la photo originale n’est pas incluse.

## Informations et code source

Le crédit développeur est **BadCheeseMaker**. La page d’informations présente la mention « C’est pour le travail. » et un lien vers le dépôt public :

https://github.com/BadCheeseMaker/tally-counter

Le projet est distribué sous licence MIT. Le pictogramme de chien adapté de Material Design Icons est signalé dans `THIRD-PARTY-NOTICES.md`.

## Compilation APK

Les champs de l’événement SIERA et les dialogues de réglage adaptent désormais explicitement la couleur du texte au thème actif ; les exemples de saisie ont été retirés.

Le projet Android se trouve dans `tally-counter/`. GitHub Actions lance la compilation après un push sur `main` ou `master`, ou manuellement depuis **Actions → Countarok - Build APK → Run workflow**.

Le workflow effectue jusqu’à trois tentatives en cas d’erreur temporaire de téléchargement de dépendances. L’artefact s’appelle `countarok-debug-apk` et contient `app-debug.apk`.

Pour compiler localement, il faut Java 17, Android SDK (API 35) et Gradle 8.9 :

```bash
cd tally-counter
gradle --no-daemon assembleDebug
```

## Licence

MIT. Voir [LICENSE](LICENSE).
