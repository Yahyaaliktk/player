# Claude Instructions — Frame Player

Read `AGENTS.md` first. This file adds Claude-specific workflow guidance; it does not override the product, security, testing, or release rules in `AGENTS.md`.

## Project memory

Before changing code, read the current project handoff and the relevant research/decision notes:

- Current handoff: https://app.notion.com/p/42fd184596d5819a90f9ccfc5a21915a
- Research archive: https://app.notion.com/p/42fd184596d58131bed6e3c4ff36bc5f
- Engineering skill: https://app.notion.com/p/42fd184596d581d0a62bf2507f7d115d

Use the connected Notion MCP server if available. Fetch the handoff first, then only the relevant archive sections. Append concise, dated outcomes to the existing pages; do not create duplicate project handoffs or duplicate research logs. If Notion is unavailable, continue from repository files and clearly report that the shared notes were not updated.

## Product boundaries

The app has five separate destinations/experiences:

1. Offline Shorts: local device videos only.
2. YouTube Shorts destination: official hosted player/embed or official app/browser fallback.
3. TikTok destination: official hosted player/embed or official app/browser fallback.
4. Instagram Reels destination: official hosted player/embed or official app/browser fallback.
5. Offline landscape player: local files through AndroidX Media3.

Never download, extract, proxy, cache, or route YouTube, TikTok, or Instagram audiovisual bytes through Media3. Do not invent a provider's discovery feed or unsupported controls. Keep provider adapters separate and verify current official platform policies before implementation.

## Engineering and verification

- Stack: Kotlin, Jetpack Compose, Material 3, AndroidX Media3 for local media.
- Maintain Android 12 compatibility (Infinix X663 target) while handling newer Android permission models.
- Use TDD for domain logic: add/adjust a failing test, implement, run focused tests, then the broader suite.
- Inspect the existing architecture and working tree before editing. Do not overwrite another agent's changes.
- Run the available Gradle tests, lint, and debug build; report exact commands and results. If Gradle/SDK/device is missing, state that clearly and run independent checks that are actually possible.
- Never claim tests, builds, benchmarks, UI inspection, device checks, commits, pushes, or PRs that did not happen.
- Do not add a player pool or aggressive preload without target-device profiling.
- No backend/cloud spend, analytics, ads, social graph, recommendations backend, or monetisation without user approval.

## Multi-agent Git workflow

GitHub is the source of truth for code; Notion is the shared project memory.

1. Start by running `git status --short --branch`, inspecting recent commits, and fetching the latest `main`.
2. Do not work directly on `main`. Create a focused branch such as `claude/<short-task>`.
3. Before editing, check whether another agent has already changed the target files or completed the task.
4. Keep each task narrow. Do not mix unrelated refactors with feature work.
5. Run tests and checks; record failures honestly.
6. Commit only your own reviewed changes and push your branch.
7. Open a pull request against `main` with scope, design decisions, tests actually run, known limitations, and screenshots when UI changes warrant them.
8. Do not merge your own PR or release an APK unless the user explicitly authorizes it. Wait for review/CI and resolve conflicts without force-pushing over another agent's work.
9. After the PR is opened, append a dated note to the existing Notion handoff/archive with the PR URL, branch, commit, files changed, test evidence, and next action. Do not paste secrets or credentials into GitHub or Notion.

## First instruction for a new Claude session

Read `AGENTS.md`, this file, and the Notion current handoff. Inspect GitHub `main`, open PRs, and CI before choosing work. Pick one high-value task that does not overlap active work. If another agent is currently changing the same area, choose an independent task or ask the user before overlapping.
