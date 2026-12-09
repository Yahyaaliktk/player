package com.yahya.frameplayer.core.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortsPlaybackPolicyTest {
    @Test
    fun `only the settled page owns playback`() {
        assertTrue(ShortsPlaybackPolicy.isActivePage(pageIndex = 2, settledPage = 2))
        assertFalse(ShortsPlaybackPolicy.isActivePage(pageIndex = 1, settledPage = 2))
    }

    @Test
    fun `invalid settled page does not activate any item`() {
        assertFalse(ShortsPlaybackPolicy.isActivePage(pageIndex = 0, settledPage = -1))
    }

    @Test
    fun `no page owns the player while a swipe is in progress`() {
        assertFalse(ShortsPlaybackPolicy.isActivePage(pageIndex = 2, settledPage = 2, isScrolling = true))
        assertTrue(ShortsPlaybackPolicy.isActivePage(pageIndex = 2, settledPage = 2, isScrolling = false))
    }

    @Test
    fun `autoplay is blocked during a swipe`() {
        assertFalse(ShortsPlaybackPolicy.shouldAutoplay(userPaused = false, lifecycleStarted = true, isScrolling = true))
        assertTrue(ShortsPlaybackPolicy.shouldAutoplay(userPaused = false, lifecycleStarted = true, isScrolling = false))
    }

    @Test
    fun `page change autoplays unless the user explicitly paused`() {
        assertTrue(ShortsPlaybackPolicy.shouldAutoplay(userPaused = false, lifecycleStarted = true))
        assertFalse(ShortsPlaybackPolicy.shouldAutoplay(userPaused = true, lifecycleStarted = true))
        assertFalse(ShortsPlaybackPolicy.shouldAutoplay(userPaused = false, lifecycleStarted = false))
    }
}
