package com.yahya.frameplayer.core.media

import com.yahya.frameplayer.core.model.VideoItem

sealed interface MediaLibraryUiState {
    data object PermissionRequired : MediaLibraryUiState
    data object AccessRevoked : MediaLibraryUiState
    data object Empty : MediaLibraryUiState
    data class Content(
        val items: List<VideoItem>,
        val nextCursor: MediaStorePageCursor?,
        val hasMore: Boolean
    ) : MediaLibraryUiState
    data object Loading : MediaLibraryUiState
    data class Failed(val message: String) : MediaLibraryUiState

    companion object {
        fun from(result: MediaStoreVideoResult): MediaLibraryUiState = when (result) {
            MediaStoreVideoResult.PermissionRequired -> PermissionRequired
            MediaStoreVideoResult.AccessRevoked -> AccessRevoked
            MediaStoreVideoResult.Failed -> Failed("Couldn't read videos. Try refreshing the library.")
            is MediaStoreVideoResult.Success -> if (result.page.items.isEmpty()) Empty else Content(
                items = result.page.items,
                nextCursor = result.page.nextCursor,
                hasMore = result.page.hasMore
            )
        }
    }
}
