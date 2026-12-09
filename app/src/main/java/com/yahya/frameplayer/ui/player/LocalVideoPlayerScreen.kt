package com.yahya.frameplayer.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import android.net.Uri
import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController
import com.yahya.frameplayer.core.player.PlaybackResumePolicy
import com.yahya.frameplayer.core.player.PlaybackControlPolicy

@Composable
fun LocalVideoPlayerScreen(
    uri: Uri,
    title: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var playerError by remember(uri) { mutableStateOf<String?>(null) }
    var isBuffering by remember(uri) { mutableStateOf(true) }
    var playbackSpeed by remember(uri) { mutableStateOf(1.0f) }
    var resizeMode by remember(uri) { mutableStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }

    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    playerError = error.localizedMessage ?: "This video could not be played."
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    isBuffering = playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_IDLE
                }
            })
            prepare()
        }
    }

    DisposableEffect(activity) {
        val window = activity?.window
        val previousOrientation = activity?.requestedOrientation
        val decorView = window?.decorView
        val previousSystemUiVisibility = decorView?.systemUiVisibility

        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window?.insetsController?.let { controller ->
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsets.Type.systemBars())
            }
        } else {
            @Suppress("DEPRECATION")
            decorView?.systemUiVisibility = (
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                    android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
        }

        onDispose {
            if (activity != null && previousOrientation != null) {
                activity.requestedOrientation = previousOrientation
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window?.insetsController?.show(WindowInsets.Type.systemBars())
            } else if (decorView != null && previousSystemUiVisibility != null) {
                @Suppress("DEPRECATION")
                decorView.systemUiVisibility = previousSystemUiVisibility
            }
        }
    }

    DisposableEffect(lifecycleOwner, player) {
        var resumeAfterForeground = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    resumeAfterForeground = PlaybackResumePolicy.shouldResumeAfterStop(
                        playWhenReady = player.playWhenReady,
                        playbackEnded = player.playbackState == Player.STATE_ENDED
                    )
                    player.pause()
                }
                Lifecycle.Event.ON_START -> {
                    if (resumeAfterForeground) player.play()
                    resumeAfterForeground = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release()
        }
    }

    BackHandler(onBack = onBack)

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    this.player = player
                    keepScreenOn = true
                    useController = true
                    controllerAutoShow = true
                    controllerShowTimeoutMs = 3_500
                    controllerHideOnTouch = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                    contentDescription = title
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = {
                it.player = player
                it.resizeMode = resizeMode
            },
            onRelease = { it.player = null }
        )
        if (isBuffering && playerError == null) {
            CircularProgressIndicator(color = Color(0xFF9BA8FF))
        }
        playerError?.let { message ->
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(message, color = Color.White)
                Button(onClick = {
                    playerError = null
                    player.prepare()
                    player.play()
                }) {
                    Text("TRY AGAIN")
                }
            }
        }
        Text(
            text = title,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(14.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    player.seekTo(
                        PlaybackControlPolicy.seekTargetMs(player.currentPosition, player.duration, -10_000L)
                    )
                },
                modifier = Modifier.semantics { contentDescription = "Rewind 10 seconds" }
            ) { Text("−10s", color = Color.White) }
            TextButton(
                onClick = {
                    playbackSpeed = PlaybackControlPolicy.nextSpeed(playbackSpeed)
                    player.playbackParameters = PlaybackParameters(playbackSpeed)
                },
                modifier = Modifier.semantics { contentDescription = "Playback speed $playbackSpeed times" }
            ) { Text("${playbackSpeed}×", color = Color(0xFFB8C1FF)) }
            TextButton(
                onClick = {
                    player.seekTo(
                        PlaybackControlPolicy.seekTargetMs(player.currentPosition, player.duration, 10_000L)
                    )
                },
                modifier = Modifier.semantics { contentDescription = "Forward 10 seconds" }
            ) { Text("+10s", color = Color.White) }
            TextButton(
                onClick = {
                    resizeMode = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier.semantics {
                    contentDescription = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                        "Fill screen, crop video"
                    } else {
                        "Fit video, show full frame"
                    }
                }
            ) {
                Text(
                    if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) "FIT" else "FILL",
                    color = Color.White
                )
            }
        }
    }
}

private fun android.content.Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}
