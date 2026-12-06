
# Tally 1.7.0

Tally est un petit compteur Android open source, hors ligne et sans compte, pensé pour une utilisation rapide sur le terrain.

## Navigation

L'application dispose de trois onglets réorganisables depuis Réglages :

- **Compteur** : le compteur simple d'origine, avec un grand bouton `+` et un grand bouton `−`.
- **Personnes** : quatre compteurs indépendants — Adultes, Enfants, Vélos et Chiens — avec un total général.
- **Réglages** : thèmes, accents, ordre des onglets et À propos.

Le compteur simple reste l'écran ouvert par défaut. Les boutons principaux sont volontairement grands et espacés pour faciliter l'utilisation avec des gants.

## Données et mise à jour

Les valeurs sont stockées localement sur l'appareil. Lors d'une mise à jour depuis les versions précédentes :

- Le compteur historique unique est repris dans l'onglet **Compteur** lorsqu'il n'a pas déjà été migré vers des catégories.
- Les valeurs Adultes, Enfants, Vélos et Chiens déjà enregistrées sont conservées dans **Personnes**.
- L'ancienne catégorie « Personnes en situation de handicap » n'est plus affichée ni incluse dans le total.

## Apparence

- Système (auto), Nuit, AMOLED noir pur, Clair, Océan, Forêt et le skin secret **Pattounes**.
- Accents Violet ou Dynamique.
- Dynamique reprend la couleur de base choisie sur l'appareil (Android 12+). Sur les versions plus anciennes, Tally utilise le violet.
- Le thème Clair est dessiné explicitement par Tally et Android Force Dark est désactivé.
- Le skin secret **Pattounes** apparaît tout en bas de la liste des thèmes après déblocage. Pour le débloquer, toucher dix fois la truffe du malinois sur la page À propos (les autres zones de l'image ne comptent pas).
- Pattounes transforme l'ensemble de l'interface : palette de jeu rétro, arrière-plan à motifs pixel art, typographie monospace, panneaux et contrôles carrés à bordures épaisses, boutons `+` en empreintes pixelisées et bande de décor herbeux avec balle de tennis, boudin bleu et mascotte.
- Le portrait de la mascotte est un sprite pixel art sans texte. « Boop » est un libellé normal affiché sous le cadre dans l'application.

## À propos et code source

La page À propos affiche le crédit **BadCheeseMaker**, le logo GitHub et un lien cliquable vers le dépôt public. Le portrait pixel art du malinois est inclus dans les ressources de l’application et dans le dépôt (la photo originale n’est pas incluse) :

https://github.com/BadCheeseMaker/tally-counter

Le projet est distribué sous licence MIT. Le portrait pixel art de la mascotte est inclus dans les ressources de l'application et dans le dépôt.

## Compilation APK

Le dépôt est organisé ainsi :

```text
.github/workflows/build-apk.yml
tally-counter/
  app/
  build.gradle
  settings.gradle
```

GitHub Actions compile un APK debug après un push sur `main` ou `master`, ou manuellement depuis Actions → **Tally - Build APK** → **Run workflow**.

L'artefact s'appelle `tally-debug-apk`. Le fichier à installer est `app-debug.apk`.

Pour compiler localement, il faut Java 17, Android SDK (API 35) et Gradle 8.9 :

```bash
cd tally-counter
gradle --no-daemon assembleDebug
```

## Licence

MIT. Voir [LICENSE](LICENSE).
