# Online platform destinations and embed feasibility

Status: Session 6 implementation, 8 December 2026.

## Implemented now

The Online destination accepts a public HTTPS URL and validates its provider and path before launching `Intent.ACTION_VIEW`:

- YouTube: `youtube.com/shorts/{11-char-id}`, `youtube.com/watch?v={11-char-id}`, `youtube.com/embed/{11-char-id}`, and `youtu.be/{11-char-id}`.
- TikTok: public creator video URLs (`/@creator/video/{numeric-id}`) and official player URLs (`/player/v1/{numeric-id}`).
- Instagram: public `/reel/{shortcode}`, `/p/{shortcode}`, and `/tv/{shortcode}` links.

Only exact provider hostnames are accepted. The parser rejects HTTP, lookalike domains, user-info credentials, non-standard ports, fragments, malformed IDs and unsupported paths. The destination opens in the platform's verified app when Android resolves the link, otherwise in a browser. It does not fetch the URL itself, scrape metadata, download media, create a WebView, or route online media through Media3. No INTERNET permission or API key is needed for this implementation.

## Official embed feasibility

| Provider | Official capability | Current decision |
|---|---|---|
| YouTube | IFrame Player API supports official iframe playback and JavaScript player controls/events. The documented player viewport minimum is 200×200 px; autoplay may be blocked by browser policy. | Future in-app embed is technically feasible, but not implemented in this slice. For now open the official app/browser player. |
| TikTok | Embed Player is an iframe player for a post or playlist. It supports host/player messaging for play, pause, seek, mute and state/error events. TikTok recommends Embed Player for new integrations; older Embed Videos is being deprecated. | Future in-app embed is technically feasible. Do not assume a global For You feed or identical controls across providers. |
| Instagram | Meta Instagram oEmbed returns official embed HTML for a supplied public post URL. Meta's current documentation says token requirement was lifted on 15 June 2026, with up to 1,000 tokenless requests per endpoint per hour. | Public embed is feasible, but requires retrieving and safely hosting returned official embed HTML. This app has no backend/API client or WebView host yet, so current behaviour remains external launch. |

## Security and product boundaries for a future WebView implementation

- Use a dedicated provider adapter and a bounded WebView host; never mix remote platform bytes with Media3.
- Load only HTTPS provider-controlled embed content and allowlist top-level navigation.
- Do not expose a JavaScript interface to arbitrary remote page scripts. Use documented provider `postMessage` protocols where available and validate message origin, provider identity, event type and payload.
- Treat provider capabilities separately. YouTube and TikTok document player messaging; do not assume Instagram exposes equivalent pause/seek control.
- Handle autoplay rejection, network loss, deleted/private/unavailable posts, WebView renderer termination, lifecycle pause and external-app fallback.
- Do not claim recommendation-feed parity. YouTube IFrame API is a video player API, not a Shorts recommendation API; TikTok Embed Player accepts known post/playlist IDs; Instagram oEmbed resolves a supplied public URL.
- No provider audiovisual bytes may be downloaded, extracted, proxied, app-cached or sent to Media3.

## Verification

- Kotlin CLI URL parser smoke tests: 13/13 cases passed (five accepted provider shapes and eight rejection cases).
- AndroidManifest XML parse passed.
- Gradle/JUnit, Android build, emulator, app-link resolution and physical-device tests were not run because this environment has no Gradle installation, Gradle wrapper, Android SDK or attached device.

## Official references

- YouTube IFrame Player API: https://developers.google.com/youtube/iframe_api_reference
- TikTok Embed Player: https://developers.tiktok.com/docs/en/embed-player
- TikTok migration notice: https://developers.tiktok.com/docs/en/embed-videos
- Meta oEmbed Post reference: https://developers.facebook.com/docs/graph-api/reference/oembed-post
- Instagram oEmbed reference: https://developers.facebook.com/docs/graph-api/reference/instagram-oembed/
