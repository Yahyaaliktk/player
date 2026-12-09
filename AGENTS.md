# Engineering rules

- Keep local video playback and online platform embeds as separate systems.
- Never download, extract, proxy, cache, or route YouTube/TikTok/Instagram audiovisual bytes through Media3.
- Use MediaStore content URIs or SAF URIs; do not copy local video files into app storage without a user-visible reason.
- One active local player at a time until profiling proves a bounded player pool is worthwhile.
- Write a failing test before implementing new domain logic; run focused tests, then the full suite.
- Never claim a build, test, benchmark, or device verification unless its command actually ran and the result was inspected.
- Keep API-specific online adapters separate. Do not invent unsupported cross-provider controls or discovery capabilities.
- Preserve Android 12 compatibility and handle newer permission models explicitly.
- Prefer small, reversible changes with clear acceptance criteria.

## Offline Shorts playback ownership

- One ExoPlayer is scoped to the Offline Shorts screen; do not create players per pager item or recomposition.
- Only the settled page may host the PlayerView, and no page owns it while `VerticalPager` is scrolling.
- User pause, app lifecycle and scroll progress are independent autoplay gates. A cancelled swipe must not erase an explicit user pause.
- Keep media selection keyed to the settled item's stable ID. Do not add preload or a player pool before target-device profiling.
- Add pure policy tests before changing these rules; report CLI smoke checks separately from Gradle/JUnit and device validation.

## Multi-agent collaboration

- `AGENTS.md` is the shared baseline for every coding agent; `CLAUDE.md` contains Claude-specific entry instructions.
- GitHub is the source of truth for code; the existing Notion handoff/research archive/engineering skill are the shared project memory.
- Before editing, inspect `git status`, recent commits, open PRs and CI. Fetch latest `main`, then create a focused branch; do not edit `main` directly.
- Avoid simultaneous edits to the same files. Keep tasks narrow and reviewable.
- Run the relevant tests/build/lint and report only checks actually completed.
- Push a branch and open a PR with a summary and test evidence. Do not merge, force-push, deploy or release without user approval.
- Append dated outcomes and PR links to the existing Notion pages; do not create duplicate handoffs or research logs.
