package com.yahya.frameplayer.core.thumbnail

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import com.yahya.frameplayer.core.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

/** Loads only small local-video preview frames; never reads or stores the video stream itself. */
class LocalThumbnailRepository(context: Context) {
    private val resolver: ContentResolver = context.applicationContext.contentResolver
    private val decodeSlots = Semaphore(2)
    private val cache = object : LruCache<String, Bitmap>(8 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount / 1024
    }

    suspend fun load(video: VideoItem): Bitmap? {
        val key = ThumbnailCacheKey.create(
            contentUri = video.contentUri.toString(),
            dateAddedEpochSeconds = video.dateAddedEpochSeconds,
            sizeBytes = video.sizeBytes
        )
        synchronized(cache) { cache.get(key) }?.let { return it }

        return decodeSlots.withPermit {
            synchronized(cache) { cache.get(key) }?.let { return@withPermit it }
            val bitmap = withContext(Dispatchers.IO) { decode(video) }
            coroutineContext.ensureActive()
            if (bitmap != null) synchronized(cache) { cache.put(key, bitmap) }
            bitmap
        }
    }

    private fun decode(video: VideoItem): Bitmap? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            resolver.loadThumbnail(video.contentUri, Size(320, 180), null)
        } else {
            MediaStore.Video.Thumbnails.getThumbnail(
                resolver,
                video.id,
                MediaStore.Video.Thumbnails.MINI_KIND,
                null
            )
        }
    }.getOrNull()
}
