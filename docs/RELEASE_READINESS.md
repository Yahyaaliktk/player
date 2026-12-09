# Release-readiness audit

Audit date: 8 December 2026
Project: Frame Player 0.1.0
Status: **source snapshot only — not release-ready**

## Confirmed source-level properties

- The app has separate Home, Offline Shorts, local Library/player, and Online Destinations routes.
- Local playback uses Android MediaStore/SAF content URIs and Media3. The Shorts screen owns one player; it does not create a player per pager item.
- The Online destination validates supported public HTTPS URLs and launches them through Android `ACTION_VIEW`. The app manifest does not request `INTERNET`; online audiovisual data is not fetched or routed through Media3.
- Manifest declarations include legacy shared-storage access for API 32 and below, `READ_MEDIA_VIDEO`, and `READ_MEDIA_VISUAL_USER_SELECTED` for newer Android versions.
- A SAF document picker provides a manual video-selection path.
- The source includes pure policy tests for permissions, pagination, playback ownership/resume, URL validation and player controls.

These are source inspections, not runtime guarantees.

## Build and release blockers

1. **No reproducible Android build:** the project archive has no `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, or `gradle-wrapper.properties`. No system Gradle executable is available in the audit environment.
2. **No Android SDK:** `ANDROID_HOME` is unset. Android Gradle Plugin configuration, compile SDK availability, dependency resolution, resource processing, Kotlin/Compose compilation, lint and APK packaging have not been validated.
3. **No device evidence:** no emulator or attached Infinix X663 / Android 12 device was available. MediaStore permissions, SAF grants, codecs, orientation restoration, lifecycle recovery, gestures, TalkBack and external-app link routing remain unverified.
4. **Dependency due diligence incomplete:** the version catalog pins AGP 9.5.0, Kotlin 2.4.10, Compose BOM 2026.12.00, Activity Compose 1.13.0, Lifecycle 2.11.1 and Media3 1.11.1. These versions have not been resolved by Gradle or checked for compatibility, licences, vulnerabilities or transitive dependency changes.
5. **Distribution metadata incomplete:** no app icon/adaptive icon, release signing configuration, privacy policy, dependency licence inventory/SBOM, or store listing assets are included in this source snapshot.
6. **Online experience is intentionally limited:** the three online destinations open known public links in official apps/browser players. They are not in-app recommendation feeds or embedded player implementations.

## Required validation sequence

### A. Restore a reproducible build

- Install Android Studio and the Android SDK platform/build tools required by the project's `compileSdk`.
- Confirm that AGP 9.5.0 and Kotlin 2.4.10 are published, compatible and supported by the installed Gradle/JDK combination before generating a wrapper. Do not silently downgrade or substitute versions.
- Generate and check in the Gradle wrapper, including its distribution checksum; use the verified Gradle version consistently in local and CI builds.
- Run `./gradlew clean testDebugUnitTest assembleDebug lintDebug` and resolve every failure. Save the exact toolchain versions and build output.
- Generate a dependency report and SBOM; inspect direct/transitive licences and security advisories before distribution.

### B. Device regression matrix

Run on the target Infinix X663 / Android 12 and at least one Android 13 and Android 14+ device:

- Fresh install, upgrade install, launch, process death and rotation/orientation restoration.
- Denied, granted, revoked and partial photo/video access; empty library; large library pagination; removed or unreadable media rows.
- SAF selection, process recreation, persisted read grant, and revoked grant recovery.
- Landscape playback: play/pause, timeline seek, ±10 seconds, every speed, FIT/FILL, buffering, unsupported/corrupt media, background/foreground, repeated open/close and Back navigation.
- Offline Shorts: rapid swipes, cancelled swipes, explicit pause, app backgrounding, end-of-list pagination and repeated entry/exit.
- Online URLs: each supported provider format, app installed/not installed, no handler, deleted/private content and malformed/lookalike URLs.
- Accessibility: TalkBack focus/order/labels, touch target sizing, large fonts, contrast and system-bar/edge-to-edge layout.

### C. Performance and release gate

- Follow `docs/PERFORMANCE_BASELINE.md`; capture first-frame latency, frame timing, memory, CPU, battery and thermal observations on the physical target device.
- Keep preload disabled until a measured comparison proves a worthwhile improvement without unacceptable memory, thermal, battery or error regressions.
- Verify release signing, backup/data handling, privacy disclosures, app icon, versioning, crash recovery and offline behaviour.
- Do not label the app production-ready until A, B and C have evidence attached to the release candidate.

## Audit commands and results

- Kotlin CLI smoke harness for pure policy/parser/pagination/cache code: **37/37 checks passed**.
- Android manifest XML parse: passed.
- Static source boundary checks: **14/14 passed** (no INTERNET permission, no WebView, no online Media3 imports, explicit launcher export, expected media permissions, and documented build blockers).
- ZIP archive integrity: passed.
- Gradle/JUnit, Android build, lint, dependency resolution, emulator, Macrobenchmark and physical-device checks: **not run** because Gradle/wrapper and Android SDK/device are unavailable.

## Explicit release decision

Do not publish this snapshot as a production APK. It is a useful source foundation, but a reproducible Gradle build, dependency/licence review, Android runtime testing, accessibility review, and target-device performance evidence are still required.

## CI attempt 1 — 9 December 2026

- GitHub Actions successfully checked out the source and installed JDK 17.
- The run failed before Gradle because CI requested the incorrect SDK package `platforms;android-37`.
- The workflow now requests `platforms;android-37.0` with preview channels enabled.
- No successful Gradle build, JUnit, lint, APK or device test is claimed yet.
