package com.yahya.frameplayer.core.model

import android.net.Uri

/** A local MediaStore/SAF video reference. The app stores a URI, never a copied video file. */
data class VideoItem(
    val id: Long,
    val contentUri: Uri,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedEpochSeconds: Long
)
