# HUNTER AI repair report

## Changes made

- Removed the Google Services and Secrets Gradle plugins and all Firebase SDK dependencies.
- Removed Firebase App Check initialization, Google credential sign-in, Firestore imports/models, and Firebase-only helper sources/configuration.
- Replaced the remote repository with a local, per-user repository backed by private app SharedPreferences JSON snapshots. Profiles, workouts, plans, meals, daily logs, quests, and assistant history survive app restarts and work offline.
- Kept the existing Room database for the local exercise and food catalogs.
- Replaced Firebase AI SDK calls with an explicitly offline assistant and deterministic starter workout generation. Food-photo recognition reports that no provider is configured and does not claim to analyze the image.
- Replaced missing font resource references with platform sans-serif/monospace font families.
- Added four vector placeholder assets for the four missing drawable names; existing screens remain in place.
- Removed the custom debug keystore requirement so the Android Gradle Plugin can use its normal debug signing.
- Set compile/target SDK to 36 and retained minSdk 24 (Android 7+; includes Android 10).
- Added a Gradle bootstrap launcher because the source archive did not contain `gradlew` or `gradle-wrapper.jar`.
- Reworked the GitHub Actions workflow to install Android SDK 36, clean, build, inspect APK structure, verify the APK signature, and upload the artifact.

## Project versions found in source archive

- Android Gradle Plugin: 9.1.1
- Gradle distribution configured by project: 9.3.1
- Kotlin: 2.4.21
- Compose BOM: 2026.06.01
- KSP: 2.3.14
- Room: 2.7.0

## Verification status

- Source archive opened and inspected: PASS
- Firebase reference scan in application source: PASS (no SDK references remain)
- XML resource/manifest parsing: checked during packaging
- Shell syntax for Gradle bootstrap: checked during packaging
- Gradle compilation: NOT RUN TO COMPLETION. This execution environment has no installed Gradle/Android SDK and outbound DNS/network access is unavailable; downloading Gradle from services.gradle.org failed.
- APK existence, package metadata, APK signature, installation, and Android 10 runtime: NOT VERIFIED. No APK is included because generating an unbuilt or fabricated APK would be misleading.

## Build on GitHub

Push the project to the repository's `main` branch or run **Build HUNTER AI APK** from the Actions tab. The workflow uses `./gradlew clean` and `./gradlew :app:assembleDebug --no-daemon --stacktrace`. On success, download the `HUNTER-AI-debug-APK` artifact.

## Build locally

1. Install JDK 17 and Android SDK Platform 36 / Build Tools 36.0.0.
2. On Linux/macOS, run `chmod +x gradlew` once.
3. Run `./gradlew clean`.
4. Run `./gradlew :app:assembleDebug --no-daemon`.
5. The APK should be at `app/build/outputs/apk/debug/app-debug.apk`.

## Installation

Transfer the generated APK to the Android device, allow installation from the app used to open it, then install. The APK is a debug build and is signed with the standard debug key. A release signing configuration should be added separately before publishing.

## Remaining limitations

- No live AI provider is configured. Chat and workout generation use offline fallback logic; food image recognition is intentionally unavailable until a provider is configured.
- The local data repository uses app-private SharedPreferences JSON storage rather than migrating every domain record into Room tables. The existing Room database remains for catalogs.
- The generated vector assets are lightweight placeholders, not finished bespoke anime illustrations.
- A successful APK build and device test still need to be completed by GitHub Actions or a machine with the required Android toolchain and network access.
