package com.yahya.frameplayer.core.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackResumePolicyTest {
    @Test fun resumesWhenPlaybackWasRequestedAndNotEnded() {
        assertTrue(PlaybackResumePolicy.shouldResumeAfterStop(playWhenReady = true, playbackEnded = false))
    }

    @Test fun doesNotResumeWhenUserHadPaused() {
        assertFalse(PlaybackResumePolicy.shouldResumeAfterStop(playWhenReady = false, playbackEnded = false))
    }

    @Test fun doesNotResumeAnEndedVideo() {
        assertFalse(PlaybackResumePolicy.shouldResumeAfterStop(playWhenReady = true, playbackEnded = true))
    }
}
