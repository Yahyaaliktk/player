package com.yahya.frameplayer.core.media

/** Android runtime permission names required to read videos from shared storage. */
enum class MediaPermission(val manifestName: String) {
    ReadExternalStorage("android.permission.READ_EXTERNAL_STORAGE"),
    ReadMediaVideo("android.permission.READ_MEDIA_VIDEO"),
    ReadMediaVisualUserSelected("android.permission.READ_MEDIA_VISUAL_USER_SELECTED")
}

/** Pure SDK policy; runtime grant state must still be checked before querying MediaStore. */
object MediaPermissionPolicy {
    fun readPermissionsFor(sdkInt: Int): List<MediaPermission> {
        require(sdkInt >= 1) { "SDK version must be positive" }
        return when {
            sdkInt <= 32 -> listOf(MediaPermission.ReadExternalStorage)
            sdkInt == 33 -> listOf(MediaPermission.ReadMediaVideo)
            else -> listOf(
                MediaPermission.ReadMediaVideo,
                MediaPermission.ReadMediaVisualUserSelected
            )
        }
    }
}
