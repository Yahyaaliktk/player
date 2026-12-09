# Offline playback performance baseline

Status: **not measured**. This document is a runbook, not a benchmark result. No Android SDK, Gradle executable/wrapper, emulator, or attached Infinix X663 was available when this was written (8 December 2026).

## Current resource bounds

| Resource | Current implementation | Interpretation |
|---|---|---|
| Offline Shorts players | One screen-scoped ExoPlayer | No per-page player allocation |
| Thumbnail decode concurrency | Semaphore limit: 2 | Bounds simultaneous thumbnail requests |
| Thumbnail memory cache | 8 MiB LRU | Cache only; does not include active decoder/player memory |
| Thumbnail target | 320 × 180 on Android 10+ | Small local preview; older APIs use MediaStore MINI_KIND |
| Feed preloading | Disabled | Do not change until the baseline below is captured |

These are source-level configuration facts, not runtime measurements.

## Test device and media fixture

Primary device: Infinix X663, Android 12. Record exact RAM/storage variant, Android build, security patch, available storage, battery level, battery temperature if exposed, and whether battery saver is enabled. Also record the app version, commit SHA, build type, compile/target SDK, Media3 version, and Android System WebView version if testing online destinations.

Use a fixed local fixture set stored on-device before testing:

- 10 short videos and 10 longer videos.
- Include H.264/AAC MP4 at 720p and 1080p; record exact codec, bitrate, duration, dimensions and file size for every fixture.
- Include one unsupported/corrupt fixture to verify recoverable failure behaviour.
- Keep the same fixture set and ordering across runs. Do not use online platform content as a benchmark fixture.

## Repeatable journeys

Run each journey five times after one warm-up run. Separate cold-start and warm-start results. Keep screen brightness, network state, battery saver and device thermal state consistent; record deviations rather than silently discarding them.

1. **Cold launch:** force-stop the app, launch to Home, record time to fully drawn and time until the first interactive frame.
2. **Library scan:** open Library, request access if needed, record time until the first 20 metadata rows appear and time until the first page is complete.
3. **Shorts first frame:** open Offline Shorts, record time from destination tap to first decoded frame.
4. **Swipe sequence:** play 20 consecutive local videos, swipe at a consistent cadence, record gesture-to-new-first-frame latency and any old-page audio/video continuing during a swipe.
5. **Long session:** play for 10 minutes, swipe through at least 30 items, record memory/CPU/thermal/battery deltas and playback errors.
6. **Recovery:** background/foreground the app, revoke media permission, remove a currently selected file, and retry an unsupported file. Confirm no crash and record recovery time/state.

## Metrics to capture

| Metric | Capture method | Report |
|---|---|---|
| Startup | Macrobenchmark `StartupTimingMetric` | Median and p90 across runs |
| Compose/frame jank | Macrobenchmark `FrameTimingMetric`; Perfetto trace | Frame duration distribution, missed deadlines, jank count |
| First decoded frame | Timestamp app destination action and Media3 `AnalyticsListener` first-frame event | Median and p90 milliseconds |
| Swipe response | Timestamp gesture start and next video's first-frame event | Median and p90 milliseconds |
| Memory | `dumpsys meminfo <package>` at defined journey checkpoints | PSS and native/Java/graphics breakdown |
| CPU | Perfetto or Android Studio profiler | Average and peak during scan and playback |
| Battery/thermal | `dumpsys batterystats`, battery stats reset between controlled runs, thermal status | Delta and thermal throttling observations |
| Recovery | Instrumented action + UI/player state | Success rate and recovery latency |

Keep raw traces/logs and the exact command output with the report. Do not combine emulator and physical-device data. Report median and p90; include run count and failed runs.

## Preload decision gate

Do **not** add next-item media preloading, a second ExoPlayer, or a player pool until all of these are true:

- The five-run physical-device baseline above is captured.
- The main bottleneck is shown to be media preparation/decoder startup rather than thumbnail decoding, MediaStore scanning, Compose layout, or storage I/O.
- A one-item-only bounded preload prototype is compared against the baseline on the same device and fixtures.
- The comparison reports first-frame and swipe latency alongside peak memory, CPU, battery/thermal impact, decoder/resource errors, and cancellation/release correctness.
- The prototype is retained only if it improves user-visible latency without unacceptable memory, thermal or stability regression.

If the Infinix device is unavailable, keep preload disabled and report that the physical-device gate is pending. Emulator-only results are useful for functional checks, not a substitute for this target-device decision.

## Current result

No startup, first-frame, swipe, jank, memory, CPU, battery, thermal, or recovery measurements have been collected. No preload implementation or player pool was added. The next session should establish a buildable benchmark environment and run this plan on the target device before changing playback resource ownership.
