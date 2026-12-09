# Build environment and first verified APK

## Verified version compatibility

The project currently pins Android Gradle Plugin (AGP) 9.5.0, Kotlin 2.4.10, `compileSdk = 37`, and Java bytecode target 17. The official AGP 9.5.0 release notes list Gradle 9.6.0 as the minimum, API 37 as the maximum supported API, and JDK 17 as the required/default JDK. Gradle 9.9.3 is selected for CI because it is newer than that minimum and is listed by the official Gradle release/checksum pages.

Sources (checked 9 December 2026):

- https://developer.android.com/build/releases/agp-9-5-0-release-notes
- https://developer.android.com/build/releases/about-agp
- https://gradle.org/releases/
- https://gradle.org/release-checksums/

## Cloud build path (recommended while local SDK is unavailable)

The repository includes `.github/workflows/android-ci.yml`. After the complete project is pushed to `Yahyaaliktk/player`, GitHub Actions will provision JDK 17, Android SDK platform 37/build-tools 36.0.0, and Gradle 9.9.3, then run:

```bash
gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The workflow uploads the debug APK and test/lint reports as an Actions artifact, even when a step fails (if those files exist). This workflow has been added to source but has **not** run; it does not establish that the build passes. The repository must be pushed and Actions enabled before a run can happen.

Official action documentation:

- https://github.com/android-actions/setup-android
- https://docs.gradle.org/current/userguide/github-actions.html

## Local build path

Install Android Studio with Android SDK Platform 37 and Build Tools 36.0.0, plus JDK 17 or newer. Install Gradle 9.9.3 (or any compatible Gradle version >= 9.6.0 for AGP 9.5.0), then run from the repository root:

```bash
gradle --version
gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

A standard Gradle Wrapper is still not committed because this execution environment cannot download the official wrapper JAR or distribution (DNS/network unavailable). Do not fabricate a wrapper JAR. Once Gradle 9.9.3 is installed, generate the standard wrapper with:

```bash
gradle wrapper --gradle-version 9.9.3 --distribution-type bin --gradle-distribution-sha256-sum 4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b
```

Then run the same test/lint/assemble tasks with `./gradlew` (Linux/macOS) or `gradlew.bat` (Windows). Commit the generated `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, and `gradle/wrapper/gradle-wrapper.properties` together.

## Release gate

A green CI build is necessary but not sufficient. Before production release, complete the licence/SBOM and vulnerability review, inspect lint findings, test permission flows and playback on Android 12 and newer, run the documented Infinix X663 regression/performance plan, and configure app icon, signing, privacy policy and store metadata. CI only builds a debug APK; it does not create a signed release APK.

## CI SDK package correction — 9 December 2026

Android 17 API 37 uses the versioned SDK platform package path
`platforms;android-37.0`, not `platforms;android-37`.
The CI workflow includes preview channels when installing this platform.
AGP 9.5.0 uses Build Tools 36.0.0 by default.

The first push-triggered CI run failed at SDK package installation.
Gradle, JUnit, lint and APK assembly had not run at that point.
