package com.yahya.frameplayer.core.media

import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import com.yahya.frameplayer.core.model.VideoItem

sealed interface MediaStoreVideoResult {
    data class Success(val page: MediaStoreVideoPage) : MediaStoreVideoResult
    data object PermissionRequired : MediaStoreVideoResult
    data object AccessRevoked : MediaStoreVideoResult
    data object Failed : MediaStoreVideoResult
}

data class MediaStoreVideoPage(
    val items: List<VideoItem>,
    val nextCursor: MediaStorePageCursor?,
    val hasMore: Boolean
)

/** Reads local video metadata only. It never opens, copies, downloads, or caches video bytes. */
class MediaStoreVideoRepository(
    private val context: Context,
    private val pageSize: Int = DEFAULT_PAGE_SIZE
) {
    init {
        require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }
    }

    fun loadPage(after: MediaStorePageCursor? = null): MediaStoreVideoResult {
        if (!hasVideoReadPermission()) return MediaStoreVideoResult.PermissionRequired
        val spec = MediaStorePageQuery.build(pageSize + 1, after)
        return try {
            val cursor = query(spec.selection, spec.selectionArgs, spec.sortOrder, spec.limit)
                ?: return MediaStoreVideoResult.Failed
            cursor.use { mapPage(it) }
        } catch (_: SecurityException) {
            MediaStoreVideoResult.AccessRevoked
        } catch (_: android.database.SQLException) {
            MediaStoreVideoResult.Failed
        } catch (_: IllegalArgumentException) {
            MediaStoreVideoResult.Failed
        }
    }

    private fun hasVideoReadPermission(): Boolean {
        val permissions = MediaPermissionPolicy.readPermissionsFor(Build.VERSION.SDK_INT)
        return when {
            Build.VERSION.SDK_INT >= 34 -> permissions.any { permission ->
                context.checkSelfPermission(permission.manifestName) == PackageManager.PERMISSION_GRANTED
            }
            else -> permissions.all { permission ->
                context.checkSelfPermission(permission.manifestName) == PackageManager.PERMISSION_GRANTED
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun query(
        selection: String,
        selectionArgs: Array<String>,
        sortOrder: String,
        limit: Int
    ): Cursor? {
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        return if (Build.VERSION.SDK_INT >= 26) {
            val queryArgs = Bundle().apply {
                putString(ContentResolverKeys.SQL_SELECTION, selection)
                putStringArray(ContentResolverKeys.SQL_SELECTION_ARGS, selectionArgs)
                putString(ContentResolverKeys.SQL_SORT_ORDER, sortOrder)
                putInt(ContentResolverKeys.LIMIT, limit)
            }
            context.contentResolver.query(collection, VIDEO_PROJECTION, queryArgs, null)
        } else {
            context.contentResolver.query(collection, VIDEO_PROJECTION, selection, selectionArgs, "$sortOrder LIMIT $limit")
        }
    }

    private fun mapPage(cursor: Cursor): MediaStoreVideoResult.Success {
        val items = ArrayList<VideoItem>(pageSize + 1)
        val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
        val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
        val durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
        val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
        val dateAddedIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

        while (cursor.moveToNext() && items.size < pageSize + 1) {
            val id = cursor.getLong(idIndex)
            if (id <= 0L) continue
            val name = cursor.getString(nameIndex)?.takeIf(String::isNotBlank) ?: "Untitled video"
            val duration = cursor.getLong(durationIndex).coerceAtLeast(0L)
            val size = cursor.getLong(sizeIndex).coerceAtLeast(0L)
            val dateAdded = cursor.getLong(dateAddedIndex).coerceAtLeast(0L)
            items += VideoItem(
                id = id,
                contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id),
                displayName = name,
                durationMs = duration,
                sizeBytes = size,
                dateAddedEpochSeconds = dateAdded
            )
        }

        val hasMore = items.size > pageSize
        val visibleItems = if (hasMore) items.take(pageSize) else items
        val last = visibleItems.lastOrNull()
        val next = if (hasMore && last != null) {
            MediaStorePageCursor(last.dateAddedEpochSeconds, last.id)
        } else null
        return MediaStoreVideoResult.Success(MediaStoreVideoPage(visibleItems, next, hasMore))
    }

    private object ContentResolverKeys {
        const val SQL_SELECTION = "android:query-arg-sql-selection"
        const val SQL_SELECTION_ARGS = "android:query-arg-sql-selection-args"
        const val SQL_SORT_ORDER = "android:query-arg-sql-sort-order"
        const val LIMIT = "android:query-arg-limit"
    }

    private companion object {
        const val DEFAULT_PAGE_SIZE = 40
        const val MAX_PAGE_SIZE = 500
        val VIDEO_PROJECTION = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED
        )
    }
}
