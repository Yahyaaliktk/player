package com.yahya.frameplayer.ui.library

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yahya.frameplayer.core.media.MediaLibraryUiState
import com.yahya.frameplayer.core.media.MediaStorePageCursor
import com.yahya.frameplayer.core.media.MediaStoreVideoRepository
import com.yahya.frameplayer.core.media.MediaStoreVideoResult
import com.yahya.frameplayer.core.model.VideoItem
import com.yahya.frameplayer.core.thumbnail.LocalThumbnailRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun LibraryScreen(onVideoSelected: (Uri, String) -> Unit = { _, _ -> }) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { MediaStoreVideoRepository(context) }
    val thumbnailRepository = remember(context) { LocalThumbnailRepository(context) }
    var state by remember { mutableStateOf<MediaLibraryUiState>(MediaLibraryUiState.Loading) }
    var cursor by remember { mutableStateOf<MediaStorePageCursor?>(null) }
    var loadingMore by remember { mutableStateOf(false) }
    var manualSelection by remember { mutableStateOf<Pair<Uri, String>?>(null) }

    fun loadPage(after: MediaStorePageCursor?, append: Boolean) {
        if (loadingMore) return
        loadingMore = true
        if (!append) state = MediaLibraryUiState.Loading
        scope.launch {
            val result = withContext(Dispatchers.IO) { repository.loadPage(after) }
            when (result) {
                is MediaStoreVideoResult.Success -> {
                    val page = result.page
                    val current = state as? MediaLibraryUiState.Content
                    val combined = if (append && current != null) current.items + page.items else page.items
                    cursor = page.nextCursor
                    state = if (combined.isEmpty()) MediaLibraryUiState.Empty else MediaLibraryUiState.Content(
                        items = combined,
                        nextCursor = page.nextCursor,
                        hasMore = page.hasMore
                    )
                }
                else -> state = MediaLibraryUiState.from(result)
            }
            loadingMore = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val hasAnyAccess = grants.values.any { it }
        if (hasAnyAccess || hasReadPermission(context)) loadPage(null, false)
        else state = MediaLibraryUiState.PermissionRequired
    }

    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            scope.launch {
                val name = withContext(Dispatchers.IO) {
                    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }
                } ?: "Selected video"
                manualSelection = uri to name
            }
        }
    }

    fun requestAccess() {
        permissionLauncher.launch(requiredRuntimePermissions())
    }

    LaunchedEffect(Unit) {
        if (hasReadPermission(context)) loadPage(null, false)
        else state = MediaLibraryUiState.PermissionRequired
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090B10)).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("YOUR LIBRARY", color = Color(0xFF8D9AFF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Videos on this device", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
        manualSelection?.let { (uri, name) ->
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF202638)).clickable { onVideoSelected(uri, name) }.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("MANUALLY SELECTED", color = Color(0xFF9BA8FF), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("TAP TO PLAY", color = Color(0xFFB8C1FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        when (val current = state) {
            MediaLibraryUiState.Loading -> StatusMessage("Scanning your video library…")
            MediaLibraryUiState.PermissionRequired -> AccessPrompt(
                title = "Allow video access",
                body = "Frame needs permission to list videos already stored on your device. It does not upload or copy them.",
                action = "ALLOW ACCESS",
                onAction = ::requestAccess,
                secondaryAction = { documentLauncher.launch(arrayOf("video/*")) }
            )
            MediaLibraryUiState.AccessRevoked -> AccessPrompt(
                title = "Video access changed",
                body = "Permission was revoked while reading your library. Grant access again to refresh it.",
                action = "RESTORE ACCESS",
                onAction = ::requestAccess,
                secondaryAction = { documentLauncher.launch(arrayOf("video/*")) }
            )
            MediaLibraryUiState.Empty -> AccessPrompt(
                title = "No videos found",
                body = "There are no videos visible to Frame in shared storage. You can still choose a video manually.",
                action = "REFRESH",
                onAction = { loadPage(null, false) },
                secondaryAction = { documentLauncher.launch(arrayOf("video/*")) }
            )
            is MediaLibraryUiState.Failed -> StatusMessage(current.message)
            is MediaLibraryUiState.Content -> {
                Text("${current.items.size} VIDEOS", color = Color(0xFF8D94A5), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(current.items, key = { it.id }) { video -> VideoRow(video, thumbnailRepository, onClick = { onVideoSelected(video.contentUri, video.displayName) }) }
                    if (current.hasMore) item {
                        Text(
                            if (loadingMore) "Loading more…" else "LOAD MORE",
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF202638)).clickable {
                                current.nextCursor?.let { loadPage(it, true) }
                            }.padding(17.dp),
                            color = Color(0xFFB8C1FF), fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessPrompt(
    title: String,
    body: String,
    action: String,
    onAction: () -> Unit,
    secondaryAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF151A25)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(body, color = Color(0xFFADB4C4), fontSize = 13.sp, lineHeight = 19.sp)
        Text(action, modifier = Modifier.clickable(onClick = onAction).padding(vertical = 5.dp), color = Color(0xFF9BA8FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        secondaryAction?.let {
            Text("CHOOSE A VIDEO MANUALLY", modifier = Modifier.clickable(onClick = it).padding(vertical = 5.dp), color = Color(0xFFADB4C4), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun StatusMessage(message: String) {
    Text(message, color = Color(0xFFADB4C4), fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
}

@Composable
private fun VideoRow(video: VideoItem, thumbnailRepository: LocalThumbnailRepository, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF151A25)).clickable(onClick = onClick).padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VideoThumbnail(video, thumbnailRepository)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(video.displayName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2)
            Text("${formatDuration(video.durationMs)}  •  ${formatBytes(video.sizeBytes)}", color = Color(0xFF9299A9), fontSize = 11.sp)
        }
        Text("PLAY", color = Color(0xFF9BA8FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

private fun hasReadPermission(context: android.content.Context): Boolean {
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE
    val videoGranted = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    if (Build.VERSION.SDK_INT >= 34) {
        val selectedGranted = context.checkSelfPermission(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
        return videoGranted || selectedGranted
    }
    return videoGranted
}

private fun requiredRuntimePermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1_000
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    else String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> String.format(Locale.ROOT, "%.1f GB", bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> String.format(Locale.ROOT, "%.0f MB", bytes / 1_048_576.0)
    else -> String.format(Locale.ROOT, "%.0f KB", bytes / 1_024.0)
}
