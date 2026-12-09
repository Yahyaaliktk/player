package com.yahya.frameplayer.core.player

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackControlPolicyTest {
    @Test fun cyclesThroughSupportedPlaybackSpeedsAndWraps() {
        assertEquals(1.25f, PlaybackControlPolicy.nextSpeed(1.0f))
        assertEquals(2.0f, PlaybackControlPolicy.nextSpeed(1.5f))
        assertEquals(0.5f, PlaybackControlPolicy.nextSpeed(2.0f))
    }

    @Test fun unknownSpeedReturnsToNormalSpeed() {
        assertEquals(1.0f, PlaybackControlPolicy.nextSpeed(1.1f))
    }

    @Test fun seekTargetNeverMovesBeforeBeginning() {
        assertEquals(0L, PlaybackControlPolicy.seekTargetMs(3_000L, 20_000L, -10_000L))
    }

    @Test fun seekTargetNeverMovesPastDuration() {
        assertEquals(20_000L, PlaybackControlPolicy.seekTargetMs(17_000L, 20_000L, 10_000L))
    }

    @Test fun seekTargetAllowsForwardMovementWhenDurationIsUnknown() {
        assertEquals(18_000L, PlaybackControlPolicy.seekTargetMs(8_000L, -1L, 10_000L))
    }
}
