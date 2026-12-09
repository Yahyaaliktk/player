package com.yahya.frameplayer.core.navigation

/** Top-level areas. Provider-specific online screens remain separate from local playback. */
enum class AppDestination(val label: String, val symbol: String) {
    Home("Home", "⌂"),
    Shorts("Shorts", "▣"),
    Library("Library", "▤"),
    Online("Online", "◎");

    companion object {
        val primaryDestinations: List<AppDestination> = entries.toList()
        fun initial(): AppDestination = Home
    }
}
