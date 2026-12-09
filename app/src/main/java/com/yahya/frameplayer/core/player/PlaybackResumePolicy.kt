package com.yahya.frameplayer.core.player

/** Remembers whether playback should continue after the app returns from the background. */
object PlaybackResumePolicy {
    fun shouldResumeAfterStop(playWhenReady: Boolean, playbackEnded: Boolean): Boolean =
        playWhenReady && !playbackEnded
}
