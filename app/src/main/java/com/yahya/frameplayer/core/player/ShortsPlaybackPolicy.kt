package com.yahya.frameplayer.core.player

/** Pure playback ownership rules for the local vertical feed. */
object ShortsPlaybackPolicy {
    fun isActivePage(
        pageIndex: Int,
        settledPage: Int,
        isScrolling: Boolean = false
    ): Boolean = !isScrolling && settledPage >= 0 && pageIndex == settledPage

    fun shouldAutoplay(
        userPaused: Boolean,
        lifecycleStarted: Boolean,
        isScrolling: Boolean = false
    ): Boolean = !userPaused && lifecycleStarted && !isScrolling
}
