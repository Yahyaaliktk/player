package com.yahya.frameplayer.core.media

/** Stable keyset pagination for MediaStore's DATE_ADDED + _ID ordering. */
data class MediaStorePageCursor(
    val dateAddedEpochSeconds: Long,
    val id: Long
)

data class MediaStoreQuerySpec(
    val selection: String,
    val selectionArgs: Array<String>,
    val sortOrder: String,
    val limit: Int
)

object MediaStorePageQuery {
    const val ID = "_id"
    const val MIME_TYPE = "mime_type"
    const val DATE_ADDED = "date_added"
    private const val MAX_PAGE_SIZE = 501

    fun build(pageSize: Int, after: MediaStorePageCursor?): MediaStoreQuerySpec {
        require(pageSize in 1..MAX_PAGE_SIZE) { "Page size must be between 1 and $MAX_PAGE_SIZE" }
        val baseSelection = "$MIME_TYPE LIKE ?"
        val baseArgs = listOf("video/%")
        val selection = if (after == null) {
            baseSelection
        } else {
            "$baseSelection AND ($DATE_ADDED < ? OR ($DATE_ADDED = ? AND $ID < ?))"
        }
        val args = if (after == null) baseArgs else baseArgs + listOf(
            after.dateAddedEpochSeconds.toString(),
            after.dateAddedEpochSeconds.toString(),
            after.id.toString()
        )
        return MediaStoreQuerySpec(
            selection = selection,
            selectionArgs = args.toTypedArray(),
            sortOrder = "$DATE_ADDED DESC, $ID DESC",
            limit = pageSize
        )
    }
}
