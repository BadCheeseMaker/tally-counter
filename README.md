# Mise à jour Tally 1.7.0 depuis 1.6.2

Remplacer dans le dépôt GitHub les fichiers suivants en conservant exactement leur chemin :

1. `tally-counter/app/src/main/java/app/tally/compteur/MainActivity.java`
2. `tally-counter/app/build.gradle`
3. `tally-counter/app/src/main/AndroidManifest.xml`
4. `tally-counter/app/src/main/res/drawable/ic_launcher.xml`
5. `tally-counter/README.md`
6. `.github/workflows/build-apk.yml` (nouvelle version avec trois tentatives si un dépôt de dépendances renvoie une erreur temporaire 429).

Ajouter `tally-counter/CHANGELOG-1.7.0.md`.

Conserver les ressources déjà présentes : `dog_malinois_pixel.png`, `pattoune_ground.png`, `pattoune_background.png`, `pattoune_paw.png` et `ic_github.xml`. Aucun PNG supplémentaire n'est requis pour cette version : les petits cœurs sont dessinés en pixel art directement par l'application.

Puis faire **Commit directly to main**, ouvrir Actions → **Tally - Build APK** → **Run workflow**, puis télécharger l'artefact `tally-debug-apk` lorsque la compilation est verte.

## À propos du bouton Appel d'urgence

Le bouton suit deux étapes : premier appui = compte à rebours réglable ; après le compte à rebours, un second appui ouvre le composeur Android avec 117 prérempli. Tally ne lance pas l'appel sans action finale dans le composeur du téléphone. La préparation se réinitialise quand l'application passe en arrière-plan.
