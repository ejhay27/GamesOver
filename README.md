# Meowtail v1.7.0

Java cat RPG for desktop and Android. Classic, Survival, Boss Rush, Local Versus and Battlefield.

## Build status

Pushes to `main` that change the desktop source, Android source, or build workflow automatically run [Build Meowtail](https://github.com/ejhay27/GamesOver/actions/workflows/build.yml). You can also start a build with **Run workflow** on that page.

Successful jobs publish these downloadable Actions artifacts:

- **Meowtail-Desktop**: `Meowtail-Desktop.jar`, an executable JAR requiring Java 17 or newer.
- **Meowtail-Android**: `Meowtail-Android.apk`, a debug-signed APK for Android 8.0 or newer.

## Source layout

- `desktop/src/meowtail`: Swing/Java2D desktop source.
- `android/app/src/main`: Android source, resources, and manifest.
- `.github/workflows/build.yml`: automated desktop and Android builds.

## Local builds

Desktop: run `desktop/Build.cmd`, then `desktop/Start-Meowtail.cmd`.

Android: run `android/Setup-Android.cmd` for the first setup, then `android/Build-Android.cmd` for subsequent builds.

The debug signing key generated on a hosted runner may differ from a previous installation. A signature mismatch prevents an in-place update; back up progress before uninstalling. A stable release signing key is needed for distribution and future updates.
