# Tally — compteur simple pour Android

Une application Android minimaliste pour compter des appuis.

## Fonctionnalités

Version actuelle : **1.3.0**.


- Grand bouton `+` pour ajouter un appui.
- Bouton `− Retirer 1` pour décrémenter le compteur.
- Remise à zéro avec confirmation.
- 6 modes d’apparence : Système (auto), Nuit, AMOLED noir pur, Clair, Océan et Forêt.
- Couleur des accents indépendante du thème : Violet (couleur signature de Tally) ou Auto (palette dynamique Material You issue du fond d’écran Android 12+).
- Le mode Système (auto) suit automatiquement le réglage clair/sombre d’Android et se met à jour lorsque le téléphone change de mode.
- Le thème et la couleur d’accent sont mémorisés séparément automatiquement. Le mode AMOLED utilise un fond noir absolu (`#000000`) pour éteindre les pixels noirs des écrans OLED.
- Sauvegarde automatique locale : le nombre reste enregistré après fermeture de l'application ou redémarrage du téléphone.
- Fonctionne hors ligne, sans compte, sans publicité et sans permission réseau.

## Construire l'APK avec Android Studio

1. Installer Android Studio, le SDK Android 35 et un JDK 17.
2. Installer Gradle 8.9 ou une version compatible avec Android Gradle Plugin 8.7.3.
3. Ouvrir un terminal dans le dossier du projet et lancer `./scripts/build-apk.sh` (macOS/Linux) ou `scripts\build-apk.bat` (Windows).
4. L'APK de débogage sera créé dans `app/build/outputs/apk/debug/app-debug.apk`.

Il est également possible d'ouvrir le projet dans Android Studio après avoir configuré Gradle 8.9 comme distribution locale, puis de lancer **Build > Build APK(s)**.

Le projet utilise Java et les composants Android natifs ; aucune bibliothèque tierce n'est nécessaire. Les accents « Couleurs du système » utilisent les ressources dynamiques publiques d’Android 12+ (`system_accent1_600` et `system_accent1_700`) pour reprendre la palette Material You définie par le fond d’écran ; elle est relue lorsque tu reviens dans l’application après avoir changé le fond d’écran. Sur Android 11 et versions antérieures, l’option revient automatiquement au violet. Le mode Système (auto) suit le mode clair/sombre configuré sur Android ; Android recrée l’écran lors d’un changement de mode, et Tally réapplique alors automatiquement le bon jeu de couleurs. Le mode AMOLED affiche un noir véritable (`#000000`) sur le fond, la carte du compteur, les commandes et les barres système ; seules les bordures et les accents restent visibles. Les couleurs du thème se mettent à jour immédiatement et le choix reste enregistré au prochain lancement.

## Construire automatiquement l'APK avec GitHub Actions

Le dépôt contient le workflow `.github/workflows/build-apk.yml`.

1. Créer un dépôt GitHub et y envoyer le contenu de ce dossier.
2. Ouvrir l'onglet **Actions** du dépôt.
3. Lancer **Build Android APK** (ou attendre la compilation après un push sur `main` / `master`).
4. Télécharger l'artefact `tally-debug-apk` depuis l'exécution terminée. Il contient `app-debug.apk`.

## Licence

MIT — voir `LICENSE`.
