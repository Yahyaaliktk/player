package com.yahya.frameplayer.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yahya.frameplayer.core.model.VideoItem
import com.yahya.frameplayer.core.thumbnail.LocalThumbnailRepository

@Composable
internal fun VideoThumbnail(
    video: VideoItem,
    repository: LocalThumbnailRepository,
    modifier: Modifier = Modifier.size(width = 92.dp, height = 68.dp)
) {
    var bitmap by remember(video.contentUri, video.dateAddedEpochSeconds, video.sizeBytes) {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }
    LaunchedEffect(video.contentUri, video.dateAddedEpochSeconds, video.sizeBytes, repository) {
        bitmap = repository.load(video)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF252C3B)),
        contentAlignment = Alignment.Center
    ) {
        val frame = bitmap
        if (frame != null) {
            Image(
                bitmap = frame.asImageBitmap(),
                contentDescription = "Video thumbnail: ${video.displayName}",
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text("VIDEO", color = Color(0xFF8D97AD), fontSize = 9.sp)
        }
    }
}
