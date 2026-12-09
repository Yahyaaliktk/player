package com.yahya.frameplayer.core.player

/** Pure policies used by the landscape player's custom control strip. */
object PlaybackControlPolicy {
    private val supportedSpeeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    fun nextSpeed(currentSpeed: Float): Float {
        val currentIndex = supportedSpeeds.indexOf(currentSpeed)
        return supportedSpeeds[(currentIndex + 1).mod(supportedSpeeds.size)]
            .let { if (currentIndex < 0) 1.0f else it }
    }

    fun seekTargetMs(currentPositionMs: Long, durationMs: Long, offsetMs: Long): Long {
        val target = (currentPositionMs + offsetMs).coerceAtLeast(0L)
        return if (durationMs > 0L) target.coerceAtMost(durationMs) else target
    }
}
