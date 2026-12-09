package com.yahya.frameplayer.core.player

/** User-facing hint derived from the settled page and actual player state. */
object ShortsPlaybackLabel {
    fun forPage(active: Boolean, isPlaying: Boolean): String = when {
        !active -> "SWIPE UP FOR NEXT"
        isPlaying -> "PLAYING · TAP TO PAUSE"
        else -> "PAUSED · TAP TO PLAY"
    }
}
