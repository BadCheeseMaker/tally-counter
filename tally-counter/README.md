# Countarok 1.8.0

Countarok est un compteur Android open source, hors ligne et sans compte, pensé pour une utilisation rapide sur le terrain.

## Onglets

- **Compteur** : compteur simple avec un total et deux très grands boutons `−` et `+`, dimensionnés pour occuper l'espace disponible et rester faciles à toucher avec des gants.
- **Personnes** : trois compteurs indépendants — Adultes, Enfants et Chiens — avec pictogrammes dédiés et total général.
- **SIERA** : véhicules autorisés, véhicules redirigés, événements détaillés, historique horodaté et réinitialisation globale des compteurs et de l'historique.
- **Réglages** : thèmes, accents, ordre des onglets, délai de confirmation de l'appel d'urgence et À propos.

Les onglets restent réorganisables depuis Réglages. Les données sont stockées localement sur l'appareil.

## SIERA

Chaque ajout de véhicule enregistre la date et l'heure. Le bouton **Événement** permet d'enregistrer un motif et une description du véhicule ou de l'individu. Chaque ligne d'historique est consultable. Le bouton **Réinitialiser** de l'historique remet à zéro les deux compteurs et efface le journal après confirmation.

Le bouton **Appel d'urgence** conserve une double action de sécurité : premier appui, compte à rebours de 3, 5 ou 10 secondes ; second appui, ouverture du composeur Android avec le 117 prérempli. L'appel n'est pas déclenché automatiquement.

## Apparence

- Auto, Nuit, AMOLED noir pur, Clair, Océan, Forêt et le skin secret **Pattounes**.
- Accents Violet ou Dynamique.
- Le skin Pattounes reste déverrouillable en touchant dix fois la truffe du malinois sur la page À propos.
- Le portrait pixel art de la mascotte est inclus dans les ressources de l'application ; la photo originale n'est pas incluse.

## À propos et code source

Le crédit développeur est **BadCheeseMaker**. Le dépôt public reste accessible ici :

https://github.com/BadCheeseMaker/tally-counter

Le projet est distribué sous licence MIT.

## Compilation APK

Le projet Android se trouve dans `tally-counter/`. GitHub Actions lance la compilation après un push sur `main` ou `master`, ou manuellement depuis **Actions → Countarok - Build APK → Run workflow**.

Le workflow effectue jusqu'à trois tentatives en cas d'erreur temporaire de téléchargement de dépendances. L'artefact s'appelle `countarok-debug-apk` et contient `app-debug.apk`.

Pour compiler localement, il faut Java 17, Android SDK (API 35) et Gradle 8.9 :

```bash
cd tally-counter
gradle --no-daemon assembleDebug
```

## Licence

MIT. Voir [LICENSE](LICENSE).
