package com.yahya.frameplayer.core.media

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaLibraryUiStateTest {
    @Test fun `permission required result maps to permission state`() {
        assertEquals(MediaLibraryUiState.PermissionRequired, MediaLibraryUiState.from(MediaStoreVideoResult.PermissionRequired))
    }

    @Test fun `revoked access maps to recoverable access state`() {
        assertEquals(MediaLibraryUiState.AccessRevoked, MediaLibraryUiState.from(MediaStoreVideoResult.AccessRevoked))
    }

    @Test fun `media provider failure maps to a recoverable failed state`() {
        assertEquals(
            MediaLibraryUiState.Failed("Couldn't read videos. Try refreshing the library."),
            MediaLibraryUiState.from(MediaStoreVideoResult.Failed)
        )
    }

    @Test fun `successful empty page maps to empty state`() {
        val result = MediaStoreVideoResult.Success(MediaStoreVideoPage(emptyList(), null, false))
        assertEquals(MediaLibraryUiState.Empty, MediaLibraryUiState.from(result))
    }
}
