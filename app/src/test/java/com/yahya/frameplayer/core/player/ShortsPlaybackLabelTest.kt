package com.yahya.frameplayer.core.player

import org.junit.Assert.assertEquals
import org.junit.Test

class ShortsPlaybackLabelTest {
    @Test fun activePlayingPageShowsPauseHint() {
        assertEquals("PLAYING · TAP TO PAUSE", ShortsPlaybackLabel.forPage(active = true, isPlaying = true))
    }

    @Test fun activePausedPageShowsPlayHint() {
        assertEquals("PAUSED · TAP TO PLAY", ShortsPlaybackLabel.forPage(active = true, isPlaying = false))
    }

    @Test fun inactivePageShowsSwipeHintRegardlessOfPlayerState() {
        assertEquals("SWIPE UP FOR NEXT", ShortsPlaybackLabel.forPage(active = false, isPlaying = true))
        assertEquals("SWIPE UP FOR NEXT", ShortsPlaybackLabel.forPage(active = false, isPlaying = false))
    }
}
