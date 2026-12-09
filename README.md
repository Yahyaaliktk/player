# Frame Player — Android foundation

A native Kotlin + Jetpack Compose foundation for a premium local video player. The working name “Frame Player” is temporary and can be changed later.

## Product boundaries

- **Offline Shorts:** vertical feed of videos already stored on the device.
- **Landscape Player:** local video playback through AndroidX Media3.
- **Online destinations:** separate YouTube, TikTok and Instagram official hosted players. Platform audiovisual bytes must never be downloaded, proxied, cached or sent through Media3.

## Current scaffold

- Compose app shell with four primary destinations.
- Dark visual foundation and reusable feature-card component.
- A local video reference model based on `content://` URIs.
- MediaStore metadata repository with stable keyset pagination and `content://` references.
- Runtime permission request flow and library listing UI.
- SAF `OpenDocument` fallback for manually choosing a video when broad library access is unavailable.
- Unit tests for navigation, permission policy, MediaStore pagination and library-state mapping.
- Media3 local landscape player with native seek/playback controls, buffering/error display and retry.
- Offline Shorts vertical feed backed by MediaStore, with one shared ExoPlayer attached only to the settled page, automatic paging, tap-to-pause/play and lifecycle-aware playback.

## Build environment

- Android Gradle Plugin 9.5.0; Gradle wrapper target 9.6.0.
- Kotlin 2.4.10; JDK 17.
- Compile SDK 37; target SDK 36 for the first foundation build.
- Compose BOM 2026.12.00; Activity Compose 1.13.0; Lifecycle 2.11.1; Media3 1.11.1.

Open this folder in a compatible Android Studio installation and allow Gradle sync. A standard Gradle wrapper JAR/scripts are not included because the build environment could not download them. Generate the wrapper after installing Gradle 9.9.3 using the checksummed command in [docs/BUILD_ENVIRONMENT.md](docs/BUILD_ENVIRONMENT.md). A GitHub Actions workflow is included to provision the SDK and run unit tests, lint and a debug build after the project is pushed.

## Verification status

Not built or instrumented yet: this execution environment has Java and Kotlin CLI, but no Android SDK or Gradle installation. The unit tests are included but have not been run. Do not treat this scaffold as a verified APK.

## Implemented local-library slice

- Runtime permission requests follow Android 12, Android 13 and Android 14+ permission models.
- Library screen queries MediaStore off the main thread and displays filename, duration and file size.
- Pagination uses stable `DATE_ADDED DESC, _ID DESC` keyset cursors.
- Permission-required, revoked-access and empty-library states are distinct.
- SAF `OpenDocument` allows the user to select a single video manually; the read grant is persisted where supported. The selected URI is retained in the current screen state for the upcoming player integration.
- The repository reads metadata only. It does not copy, upload, download or cache video bytes.

## Local landscape player slice

- Tapping a MediaStore video opens the local Media3 player; manually selected SAF videos can be tapped from the library banner to play as well.
- One ExoPlayer instance is owned by the player screen and released when that screen leaves composition.
- Playback pauses when the app enters the background and resumes only if playback had been requested before backgrounding. A user-paused video stays paused; an ended video does not restart.
- The screen requests sensor-landscape orientation while open and restores the previous activity orientation on exit. Activity handles orientation configuration changes without recreating the player screen.
- Native Media3 controls provide play/pause and seeking. Buffering, playback errors and a retry action are surfaced.
- Unit tests cover lifecycle resume decisions. Android build, full JUnit suite and real-device playback remain unverified because this environment has no Android SDK or Gradle installation.

## Offline Shorts slice

- The Shorts destination now requests the required local-video permission and loads MediaStore pages on `Dispatchers.IO`.
- A `VerticalPager` displays one local video per page and requests the next page near the end of the loaded list.
- One ExoPlayer instance is owned by the Shorts screen. Only the settled page attaches a `PlayerView`; adjacent pages do not create players.
- Swiping to a new settled page changes the local media item and starts playback. Tapping the active video toggles pause/play.
- Playback pauses when the app backgrounds and resumes on foreground only when the user did not explicitly pause. The player is released when the Shorts screen leaves composition.
- Added pure policy tests for settled-page ownership and autoplay decisions.

Not yet implemented at that stage: swipe preloading, per-video progress memory, or tuning based on device benchmarks. Local thumbnails were added in a later slice. Do not add aggressive preloading before profiling on the Infinix X663 / Android 12.

## Permission policy added

A pure SDK policy now maps Android 12 and older to `READ_EXTERNAL_STORAGE`, Android 13 to `READ_MEDIA_VIDEO`, and Android 14+ to both `READ_MEDIA_VIDEO` and `READ_MEDIA_VISUAL_USER_SELECTED` so partial visual-media access can be handled. This policy does not itself request permissions or imply that access was granted. SAF remains the fallback path.


## Local video-library foundation

The project now includes a MediaStore metadata repository for local videos. It checks the Android-version-specific read permission before querying, maps rows to `content://` URIs, and uses stable keyset pagination (`DATE_ADDED DESC, _ID DESC`). It reads metadata only; it does not copy, download, or cache video files.

Permission declarations cover Android 12 and earlier (`READ_EXTERNAL_STORAGE`), Android 13 (`READ_MEDIA_VIDEO`), and Android 14+ partial visual-media selection (`READ_MEDIA_VISUAL_USER_SELECTED`). The repository reports permission-required and access-revoked states separately.

The repository, permission request flow, library UI and SAF picker are implemented in source. Device-level MediaStore validation is still pending. This environment does not currently have an Android SDK or Gradle installation, so Android Gradle/JUnit builds have not been run.

## Local video thumbnails

- The library renders small local-video preview frames beside each visible row.
- Android 10+ uses `ContentResolver.loadThumbnail` with a 320×180 target; Android 6–9 uses the MediaStore video thumbnail API.
- Thumbnail decoding is limited to two concurrent requests per repository instance and cached in an 8 MiB LRU bitmap cache.
- Compose cancels an item's pending thumbnail coroutine when that item leaves composition. The Shorts pager uses these frames only as non-active page placeholders; the settled page remains the sole page with a Media3 player attached.
- Thumbnails are local-only previews. No online platform media is downloaded, proxied, or passed to Media3.

## Shorts playback-state feedback fix — 8 December 2026

The Shorts overlay now derives its play/pause hint from Compose state updated by Media3's `Player.Listener.onIsPlayingChanged` callback. It no longer reads `player.isPlaying` directly during composition, which could leave the label stale because a getter read alone does not trigger recomposition.

- Added pure `ShortsPlaybackLabel` mapping and unit tests for active-playing, active-paused, and inactive-page states.
- Media3 remains the sole playback authority; the callback updates UI state only.
- This change does not add player instances, preload, or change online platform behaviour.

Verification: Kotlin CLI smoke checks passed for four label cases; AndroidManifest XML parsing passed. Gradle/JUnit, Android build, UI inspection, Macrobenchmark and physical-device checks remain unrun because Gradle, Android SDK and an attached device are unavailable in this environment.

## Performance validation plan

Before enabling any Shorts preload, add an AndroidX Macrobenchmark module and measure cold/warm startup plus a repeatable swipe journey using `StartupTimingMetric` and `FrameTimingMetric`. Record P50/P90/P95/P99 frame timings and frame overruns on the Infinix X663 (Android 12); also capture memory and CPU during a fixed-length feed session. Keep emulator results separate from physical-device results. No baseline has been measured yet.

## Session 2 — local-media failure handling

- MediaStore query returning a null cursor is now treated as a provider failure, not an empty library.
- SQL/provider query failures and invalid query arguments map to a recoverable library error state.
- Added a regression test for mapping the repository failure result to the visible error state.
- Permission denial, access revocation, true empty-library results, and successful content remain distinct states.

Verification in this environment: Kotlin CLI smoke harness passed four UI-state mapping cases; AndroidManifest XML parsing passed. The Android/JUnit test suite and Gradle build were not run. This archive does not contain `gradlew`, `gradlew.bat`, or `gradle/wrapper/gradle-wrapper.properties`; Java 21 is present, but Gradle and Android SDK are not installed.

## Session 4 — swipe ownership correction (8 December 2026)

A swipe previously left the old settled page playing until the pager finished settling. Playback ownership now becomes empty while `VerticalPager` is scrolling:

- `ShortsPlaybackPolicy.isActivePage` rejects every page while scrolling.
- `shouldAutoplay` also rejects playback while scrolling.
- The screen pauses through a dedicated effect keyed by user pause, lifecycle state and scroll progress.
- Media selection remains keyed only to the settled video's stable ID, so cancelling a swipe does not clear a user's explicit pause.
- The old page's PlayerView detaches during the gesture; after settling, the new page becomes the sole active host.
- No additional player or preload path was introduced.

Verification: Kotlin CLI policy harness 10/10 passed; static source acceptance checks 10/10 passed; AndroidManifest XML parse passed; ZIP integrity passed. Gradle/JUnit, Android build, emulator and Infinix X663 checks remain unrun because this environment has no Android SDK or Gradle installation.

## GitHub publication status

The public repository `Yahyaaliktk/player` exists and its metadata reports the authenticated account as repository admin/push-capable. However, GitHub connector write requests (`create_file` and `create_blob`) returned HTTP 403 `Resource not accessible by integration`. No remote commit or push is claimed. The local source tree is maintained here until the connector installation grants write access.

## Performance baseline (Session 5)

The Offline Shorts resource bounds are one screen-scoped ExoPlayer, at most two concurrent thumbnail decodes, and an 8 MiB thumbnail LRU. Feed preloading remains disabled. No runtime performance measurements have been collected; see [docs/PERFORMANCE_BASELINE.md](docs/PERFORMANCE_BASELINE.md) for the Infinix X663 benchmark fixture, repeatable journeys, metrics, and the explicit preload decision gate. Do not interpret source-level bounds as measured memory or performance results.

## Official online destinations (Session 6)

The Online tab now accepts public HTTPS links for YouTube Shorts/watch, TikTok posts and Instagram Reels/posts. It validates exact platform hostnames and supported URL shapes, then opens the official platform app or browser using Android's `ACTION_VIEW`. It does not fetch or download media, use a WebView, require an API key, or pass online content to Media3. This is an external official-player destination, not an in-app embed or recommendation feed. See [docs/ONLINE_PLATFORM_INTEGRATION.md](docs/ONLINE_PLATFORM_INTEGRATION.md) for provider feasibility and future WebView security requirements.

Verification: Kotlin CLI URL parser smoke tests passed 13/13 cases; AndroidManifest XML parse passed. Gradle/JUnit, Android build, actual app-link resolution, emulator and Infinix device checks remain unrun.

## Landscape player controls

The local landscape player includes Media3's native playback/timeline controller plus accessible 10-second seek controls, playback speed cycling (0.5×–2×), fit/fill framing, and keep-screen-on behaviour. See `docs/PLAYER_CONTROLS.md` for the control contract and verification limits.

## Release readiness

This repository snapshot is not yet a release-ready APK. The reproducible Gradle wrapper, Android SDK build, dependency/licence/SBOM review, device regression matrix and Infinix X663 performance evidence are outstanding. See [docs/RELEASE_READINESS.md](docs/RELEASE_READINESS.md) for the exact blockers and release gate.

Session 8 audit: pure Kotlin CLI smoke harness 37/37; static source boundary checks 14/14; Android manifest parse and archive integrity passed. No Android/Gradle build or device test is claimed. See [release-readiness audit](docs/RELEASE_READINESS.md).


## Build environment recovery

The project now includes a GitHub Actions build workflow and a reproducible setup guide: [docs/BUILD_ENVIRONMENT.md](docs/BUILD_ENVIRONMENT.md). The workflow has not yet run; no Android build is claimed.

## Publish this project from Android Termux

The connected GitHub account can now access `Yahyaaliktk/player`, which is currently empty. To publish this source snapshot from Termux, download and extract the project ZIP, enter its `frame-player` directory, and run:

```bash
bash scripts/publish-to-github-termux.sh
```

The script installs Git and GitHub CLI, performs browser/device login if needed, verifies the `origin` URL, refuses to overwrite a non-empty remote `main`, and pushes the local `main` branch. It does not ask you to paste a personal access token into a command. After the push, inspect the Android CI run at <https://github.com/Yahyaaliktk/player/actions>.

## AI-agent collaboration

The project supports multiple coding agents through shared repository instructions:

- [`AGENTS.md`](AGENTS.md): common engineering, safety and collaboration rules.
- [`CLAUDE.md`](CLAUDE.md): Claude-specific onboarding and Notion/GitHub workflow.

Use GitHub as the code source of truth and the existing Notion handoff/research archive as shared project memory. Each agent should work on its own branch and submit a pull request; review diffs and CI before merging. Never put API keys or access tokens in the repository or Notion.
