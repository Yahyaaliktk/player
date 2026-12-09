package com.yahya.frameplayer.ui.player

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.yahya.frameplayer.core.media.MediaStorePageCursor
import com.yahya.frameplayer.core.media.MediaStoreVideoRepository
import com.yahya.frameplayer.core.media.MediaStoreVideoResult
import com.yahya.frameplayer.core.model.VideoItem
import com.yahya.frameplayer.core.player.ShortsPlaybackPolicy
import com.yahya.frameplayer.core.player.ShortsPlaybackLabel
import com.yahya.frameplayer.core.thumbnail.LocalThumbnailRepository
import com.yahya.frameplayer.ui.library.VideoThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OfflineShortsScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { MediaStoreVideoRepository(context) }
    val thumbnailRepository = remember(context) { LocalThumbnailRepository(context) }
    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var cursor by remember { mutableStateOf<MediaStorePageCursor?>(null) }
    var hasMore by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var permissionMissing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var lifecycleStarted by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    var userPaused by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var buffering by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }

    val player = remember(context) { ExoPlayer.Builder(context).build() }

    fun loadPage(after: MediaStorePageCursor? = null) {
        if (loading || (after != null && !hasMore)) return
        loading = true
        error = null
        scope.launch {
            when (val result = withContext(Dispatchers.IO) { repository.loadPage(after) }) {
                is MediaStoreVideoResult.Success -> {
                    val page = result.page
                    val combined = if (after == null) page.items else videos + page.items
                    videos = combined.distinctBy { it.id }
                    cursor = page.nextCursor
                    hasMore = page.hasMore
                    permissionMissing = false
                }
                MediaStoreVideoResult.PermissionRequired -> permissionMissing = true
                MediaStoreVideoResult.AccessRevoked -> {
                    permissionMissing = true
                    error = "Video access changed. Allow access again to continue."
                }
                MediaStoreVideoResult.Failed -> {
                    error = "Couldn't load videos. Tap to retry."
                }
            }
            loading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it } || hasVideoPermission(context)) loadPage()
        else permissionMissing = true
    }

    fun requestPermission() {
        val permissions = when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(permissions)
    }

    LaunchedEffect(Unit) {
        if (hasVideoPermission(context)) loadPage() else permissionMissing = true
    }

    DisposableEffect(lifecycleOwner, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> lifecycleStarted = true
                Lifecycle.Event.ON_STOP -> {
                    lifecycleStarted = false
                    player.pause()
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

    val pagerState = rememberPagerState(pageCount = { videos.size })
    val settledVideo = videos.getOrNull(pagerState.settledPage)

    LaunchedEffect(settledVideo?.id) {
        val video = settledVideo ?: return@LaunchedEffect
        userPaused = false
        playerError = null
        player.setMediaItem(MediaItem.fromUri(video.contentUri))
        player.prepare()
    }

    LaunchedEffect(userPaused, lifecycleStarted, pagerState.isScrollInProgress) {
        if (ShortsPlaybackPolicy.shouldAutoplay(
                userPaused = userPaused,
                lifecycleStarted = lifecycleStarted,
                isScrolling = pagerState.isScrollInProgress
            )
        ) player.play() else player.pause()
    }

    LaunchedEffect(pagerState.settledPage, videos.size, hasMore, loading) {
        if (videos.isNotEmpty() && hasMore && !loading && pagerState.settledPage >= videos.lastIndex - 3) {
            cursor?.let(::loadPage)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when {
            permissionMissing -> Column(
                modifier = Modifier.align(Alignment.Center).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("LOCAL SHORTS", color = Color(0xFF9BA8FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Allow access to videos stored on your phone. Nothing is uploaded.", color = Color.White, fontSize = 16.sp)
                Text("GRANT VIDEO ACCESS", color = Color(0xFF9BA8FF), modifier = Modifier.clickable(onClick = ::requestPermission).padding(12.dp), fontWeight = FontWeight.Bold)
            }
            videos.isEmpty() && loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color(0xFF9BA8FF))
            videos.isEmpty() -> Column(
                modifier = Modifier.align(Alignment.Center).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("NO LOCAL VIDEOS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(error ?: "Add videos to your device, then refresh.", color = Color(0xFFADB4C4), fontSize = 13.sp)
                Text("REFRESH", color = Color(0xFF9BA8FF), modifier = Modifier.clickable { loadPage() }.padding(10.dp), fontWeight = FontWeight.Bold)
            }
            else -> {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    key = { index -> videos[index].id }
                ) { page ->
                    val video = videos[page]
                    val active = ShortsPlaybackPolicy.isActivePage(
                        pageIndex = page,
                        settledPage = pagerState.settledPage,
                        isScrolling = pagerState.isScrollInProgress
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        if (active) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { viewContext ->
                                    PlayerView(viewContext).apply {
                                        this.player = player
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                                    }
                                },
                                update = { view -> if (view.player !== player) view.player = player },
                                onRelease = { view -> view.player = null }
                            )
                        } else {
                            VideoThumbnail(video, thumbnailRepository, Modifier.fillMaxSize())
                        }
                        Box(
                            Modifier.fillMaxSize().clickable(enabled = active) {
                                if (player.isPlaying) {
                                    userPaused = true
                                    player.pause()
                                } else {
                                    userPaused = false
                                    if (player.playbackState == Player.STATE_IDLE) player.prepare()
                                    player.play()
                                }
                            }
                        )
                        Column(
                            modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().background(Color(0x66000000)).padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("FRAME  /  OFFLINE SHORTS", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                            Text("${page + 1} OF ${videos.size}${if (hasMore) "+" else ""}", color = Color(0xFFCED3E0), fontSize = 10.sp)
                        }
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0x99000000)).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(video.displayName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(ShortsPlaybackLabel.forPage(active = active, isPlaying = isPlaying), color = Color(0xFFD4D8E4), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                if (active && buffering) CircularProgressIndicator(color = Color(0xFF9BA8FF), strokeWidth = 2.dp)
                            }
                            if (active && playerError != null) Text(playerError ?: "Playback error", color = Color(0xFFFFB4AB), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (loading && videos.isNotEmpty()) {
            Text("LOADING MORE", color = Color.White, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp))
        }
        if (error != null && videos.isNotEmpty()) {
            Text(
                error ?: "Couldn't load videos. Tap to retry.",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 52.dp, start = 20.dp, end = 20.dp)
                    .background(Color(0xCC29232D), CircleShape)
                    .clickable { loadPage(cursor) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                buffering = playbackState == Player.STATE_BUFFERING
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "This video could not be played."
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
}

private fun hasVideoPermission(context: android.content.Context): Boolean {
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE
    val full = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    if (Build.VERSION.SDK_INT >= 34) {
        val selected = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
        return full || selected
    }
    return full
}
