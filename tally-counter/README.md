# Tally 1.7.0

Tally est un petit compteur Android open source, hors ligne et sans compte, pensé pour une utilisation rapide sur le terrain.

## Navigation

L'application propose quatre onglets réorganisables depuis Réglages :

- **Compteur** : compteur simple d'origine, avec grands boutons `+` et `−`.
- **Personnes** : compteurs Adultes, Enfants et Chiens, avec total général.
- **SIERA** : suivi des véhicules autorisés et redirigés, journal horodaté et saisie d'événements avec motif et description.
- **Réglages** : galerie des thèmes, accents, ordre des onglets, délai de confirmation d'appel d'urgence et À propos.

Les boutons de comptage sont grands et espacés pour faciliter l'utilisation avec des gants.

## SIERA

Chaque ajout de véhicule autorisé ou redirigé crée une entrée horodatée (date, heure et millisecondes). Le bouton jaune **Événement** permet d'enregistrer un motif et une description du véhicule ou de l'individu. Les entrées de l'historique peuvent être ouvertes pour consulter les détails. Les 500 derniers enregistrements sont conservés localement sur l'appareil.

Le bouton rouge **Appel d'urgence** démarre un délai de sécurité configurable (3, 5 ou 10 secondes). À la fin du compte à rebours, une seconde pression ouvre le composeur Android avec le 117 prérempli. L'application ne passe pas d'appel automatiquement : l'utilisateur doit encore confirmer dans le composeur du téléphone. Le délai peut être annulé et se réinitialise lorsque l'application passe en arrière-plan.

## Données et confidentialité

Les compteurs, les préférences et l'historique SIERA sont stockés localement sur l'appareil. Aucun compte ni connexion réseau n'est nécessaire pour les fonctions de comptage. Éviter de saisir des informations personnelles non nécessaires et respecter les procédures de l'employeur concernant les rapports et données opérationnelles.

## Apparence

- Auto, Nuit, AMOLED noir pur, Clair, Océan, Forêt et le skin secret **Pattounes**.
- Accents Violet ou Dynamique. Dynamique suit les couleurs du téléphone (Android 12+).
- Le thème secret **Pattounes** apparaît dans la galerie après déblocage en touchant dix fois la truffe du malinois dans À propos.
- Les touchers de la truffe déclenchent des cœurs originaux en pixel art, en nombre croissant. Le message de déblocage est : « Vous avez flairé quelque chose de nouveau dans la galerie ! »
- Pattounes transforme toute l'interface en univers pixel art : palette rétro, panneaux carrés, empreintes, herbe, balle de tennis, boudin bleu et mascotte.

## À propos et code source

La page À propos affiche le crédit **BadCheeseMaker**, le logo GitHub et un lien vers le dépôt :

https://github.com/BadCheeseMaker/tally-counter

Le portrait pixel art du malinois est intégré au dépôt et à l'application. La photo originale n'est pas incluse. Le projet est distribué sous licence MIT.

## Compilation APK

GitHub Actions compile un APK debug après un push sur `main` ou `master`, ou manuellement depuis Actions → **Tally - Build APK** → **Run workflow**. Le workflow effectue jusqu'à trois tentatives en cas d'erreur temporaire de téléchargement de dépendances.

L'artefact s'appelle `tally-debug-apk`. Le fichier à installer est `app-debug.apk`.

Pour compiler localement, il faut Java 17, Android SDK (API 35) et Gradle 8.9 :

```bash
cd tally-counter
gradle --no-daemon assembleDebug
```

## Licence

MIT. Voir [LICENSE](LICENSE).
