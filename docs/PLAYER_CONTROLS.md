# Landscape player controls

Status: Session 7 implementation, 8 December 2026.

The local landscape player keeps Media3's native controller for play/pause, timeline scrubbing and its supported track/settings UI. A compact accessible control strip adds:

- Rewind 10 seconds and forward 10 seconds, clamped to the known media duration and never below zero.
- Playback speed cycling through 0.5×, 0.75×, 1×, 1.25×, 1.5× and 2×. An unknown current speed resets to 1×.
- Fit/fill toggle. Fit preserves the full frame; fill zooms and may crop edges.
- Keep-screen-on while the player view is active.
- Spoken content descriptions for the custom actions; title remains visible over a translucent backing.

The custom control policy is pure Kotlin and has a focused JUnit test suite. The native controller remains responsible for playback state and timeline scrubbing; the custom strip does not duplicate those controls.

## Verification boundary

Kotlin CLI smoke checks cover speed cycling and seek clamping. Android UI rendering, accessibility services, native controller integration, Gradle/JUnit, emulator and Infinix X663 tests have not been run in the current environment. Do not treat the CLI checks as Android UI verification.
