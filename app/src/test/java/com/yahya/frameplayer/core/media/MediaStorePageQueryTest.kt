package com.yahya.frameplayer.core.media

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaStorePageQueryTest {
    @Test
    fun `first page selects videos newest first with deterministic tie breaker`() {
        val query = MediaStorePageQuery.build(pageSize = 40, after = null)
        assertEquals("mime_type LIKE ?", query.selection)
        assertEquals(listOf("video/%"), query.selectionArgs.toList())
        assertEquals("date_added DESC, _id DESC", query.sortOrder)
        assertEquals(40, query.limit)
    }

    @Test
    fun `next page uses keyset cursor and preserves deterministic ordering`() {
        val query = MediaStorePageQuery.build(
            pageSize = 25,
            after = MediaStorePageCursor(dateAddedEpochSeconds = 1_700_000_000L, id = 900L)
        )
        assertEquals(
            "mime_type LIKE ? AND (date_added < ? OR (date_added = ? AND _id < ?))",
            query.selection
        )
        assertEquals(listOf("video/%", "1700000000", "1700000000", "900"), query.selectionArgs.toList())
        assertEquals(25, query.limit)
    }

    @Test
    fun `invalid page sizes are rejected`() {
        listOf(0, -1, 502).forEach { size ->
            try {
                MediaStorePageQuery.build(size, null)
                throw AssertionError("Expected page size $size to be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
        }
    }
}
