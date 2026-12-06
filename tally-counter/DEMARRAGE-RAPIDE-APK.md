# Obtenir Tally sur ton Pixel 9a (méthode la plus rapide)

La méthode la plus simple si Android Studio n'est pas déjà installé est **GitHub Actions** : GitHub compile le projet dans le cloud et te donne un APK à télécharger. Tu n'as pas besoin d'installer Android Studio, Java, Gradle ou le SDK Android sur ton ordinateur.

## Étapes

1. Télécharge `Tally-Android-OpenSource.zip` et décompresse-le.
2. Connecte-toi à GitHub et crée un nouveau dépôt nommé `tally-counter`. Choisis **Public** si tu souhaites publier le code open source. Tu peux laisser les options d'initialisation décochées.
3. Dans le dépôt, clique sur **Add file > Upload files**.
4. Ouvre le dossier `tally-counter` décompressé et téléverse **son contenu** (pas le dossier parent lui-même) : `app/`, `.github/`, `scripts/`, `README.md`, `LICENSE`, `build.gradle`, `settings.gradle` et `gradle.properties`.
   - Important : le dossier `.github` contient le déclencheur de compilation. Sur macOS, affiche les fichiers cachés dans Finder avec `Cmd + Shift + .` si nécessaire.
5. Clique sur **Commit changes** pour envoyer les fichiers sur la branche `main`.
6. Ouvre l'onglet **Actions** du dépôt. Le workflow **Build Android APK** doit se lancer automatiquement après l'envoi. Ouvre son exécution terminée.
7. En bas de la page de l'exécution, dans **Artifacts**, télécharge `tally-debug-apk` et décompresse ce téléchargement. Tu y trouveras `app-debug.apk`.
8. Envoie `app-debug.apk` sur ton Pixel 9a avec Quick Share, un câble USB ou Drive. Sur le téléphone, ouvre le fichier APK depuis l'application Fichiers et confirme l'installation. Android peut demander d'autoriser temporairement l'installation depuis cette source.

## Si le workflow n'apparaît pas

Vérifie que le fichier `.github/workflows/build-apk.yml` est bien présent dans le dépôt. Dans l'onglet **Actions**, vérifie aussi que les actions sont autorisées pour le dépôt. Tu peux me copier le message d'erreur de l'exécution et je t'aiderai à le corriger.

## À savoir

- L'APK généré est un APK de débogage signé automatiquement par Gradle, installable sur ton Pixel pour usage personnel.
- Ce n'est pas encore une version publiée sur Google Play.
- Le projet est sous licence MIT ; le dépôt GitHub public rend le code source consultable.

## Alternative si Android Studio est déjà installé

Ouvre le dossier du projet dans Android Studio, assure-toi que le SDK Android 35 et un JDK 17 sont disponibles, puis lance **Build > Build APK(s)**. L'APK se trouvera dans `app/build/outputs/apk/debug/app-debug.apk`. Le projet ne contient pas de Gradle Wrapper ; cette option peut nécessiter une installation/configuration locale de Gradle. Pour une première compilation rapide, privilégie GitHub Actions.
