package com.yahya.frameplayer.core.thumbnail

/** Stable cache identity that changes when a media row's basic metadata changes. */
object ThumbnailCacheKey {
    fun create(contentUri: String, dateAddedEpochSeconds: Long, sizeBytes: Long): String =
        "$contentUri|$dateAddedEpochSeconds|$sizeBytes"
}
