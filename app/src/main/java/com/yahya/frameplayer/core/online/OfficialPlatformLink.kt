package com.yahya.frameplayer.core.online

import java.net.URI
import java.util.Locale

enum class OnlineProvider { YOUTUBE, TIKTOK, INSTAGRAM }

data class OfficialPlatformLink(
    val provider: OnlineProvider,
    val uri: URI
)

/** Accepts only known public-content URL shapes on the providers' exact HTTPS domains. */
object OfficialPlatformLinkParser {
    private val youtubeId = Regex("[A-Za-z0-9_-]{11}")
    private val tiktokId = Regex("[0-9]{15,25}")
    private val instagramCode = Regex("[A-Za-z0-9_-]{5,20}")

    fun parse(input: String): OfficialPlatformLink? {
        val raw = input.trim()
        if (raw.isEmpty()) return null
        val parsed = try { URI(raw) } catch (_: Exception) { return null }
        if (!parsed.scheme.equals("https", ignoreCase = true)) return null
        if (parsed.rawUserInfo != null || parsed.port != -1 && parsed.port != 443) return null
        if (parsed.fragment != null) return null

        val host = parsed.host?.lowercase(Locale.ROOT) ?: return null
        val segments = parsed.path.split('/').filter(String::isNotEmpty)
        val provider = when (host) {
            "youtube.com", "www.youtube.com", "m.youtube.com", "youtu.be", "www.youtu.be" -> {
                val id = when {
                    host.endsWith("youtu.be") -> segments.firstOrNull()
                    segments.size == 2 && segments[0] == "shorts" -> segments[1]
                    segments.size == 2 && segments[0] == "embed" -> segments[1]
                    segments.isEmpty() && parsed.path == "/" -> null
                    segments.firstOrNull() == "watch" -> queryValue(parsed.rawQuery, "v")
                    else -> null
                }
                if (id != null && youtubeId.matches(id)) OnlineProvider.YOUTUBE else null
            }
            "tiktok.com", "www.tiktok.com", "m.tiktok.com" -> {
                val id = when {
                    segments.size == 3 && segments[0].startsWith("@") && segments[1] == "video" -> segments[2]
                    segments.size == 3 && segments[0] == "player" && segments[1] == "v1" -> segments[2]
                    else -> null
                }
                if (id != null && tiktokId.matches(id)) OnlineProvider.TIKTOK else null
            }
            "instagram.com", "www.instagram.com" -> {
                val code = if (segments.size == 2 && segments[0] in setOf("reel", "p", "tv")) segments[1] else null
                if (code != null && instagramCode.matches(code)) OnlineProvider.INSTAGRAM else null
            }
            else -> null
        } ?: return null

        return OfficialPlatformLink(provider, parsed.normalize())
    }

    private fun queryValue(query: String?, key: String): String? = query
        ?.split('&')
        ?.mapNotNull { part ->
            val split = part.split('=', limit = 2)
            if (split.size == 2 && split[0] == key) split[1] else null
        }
        ?.singleOrNull()
}
