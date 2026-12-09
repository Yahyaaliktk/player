package com.yahya.frameplayer.core.thumbnail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ThumbnailCacheKeyTest {
    @Test
    fun `same media identity and metadata produce same key`() {
        val first = ThumbnailCacheKey.create("content://media/external/video/media/42", 100L, 2_000L)
        val second = ThumbnailCacheKey.create("content://media/external/video/media/42", 100L, 2_000L)

        assertEquals(first, second)
    }

    @Test
    fun `changed media metadata invalidates cached thumbnail`() {
        val original = ThumbnailCacheKey.create("content://media/external/video/media/42", 100L, 2_000L)
        val updated = ThumbnailCacheKey.create("content://media/external/video/media/42", 101L, 2_000L)

        assertNotEquals(original, updated)
    }

    @Test
    fun `different media uris never share a cache key`() {
        val first = ThumbnailCacheKey.create("content://media/external/video/media/42", 100L, 2_000L)
        val second = ThumbnailCacheKey.create("content://media/external/video/media/43", 100L, 2_000L)

        assertNotEquals(first, second)
    }
}
