package com.yahya.frameplayer.core.media

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaPermissionPolicyTest {
    @Test
    fun `Android 12 and older use legacy external storage permission`() {
        assertEquals(
            listOf(MediaPermission.ReadExternalStorage),
            MediaPermissionPolicy.readPermissionsFor(sdkInt = 32)
        )
    }

    @Test
    fun `Android 13 uses video media permission`() {
        assertEquals(
            listOf(MediaPermission.ReadMediaVideo),
            MediaPermissionPolicy.readPermissionsFor(sdkInt = 33)
        )
    }

    @Test
    fun `Android 14 and newer include selected visual media permission`() {
        assertEquals(
            listOf(MediaPermission.ReadMediaVideo, MediaPermission.ReadMediaVisualUserSelected),
            MediaPermissionPolicy.readPermissionsFor(sdkInt = 34)
        )
        assertEquals(
            listOf(MediaPermission.ReadMediaVideo, MediaPermission.ReadMediaVisualUserSelected),
            MediaPermissionPolicy.readPermissionsFor(sdkInt = 37)
        )
    }

    @Test
    fun `unsupported SDK values are rejected`() {
        try {
            MediaPermissionPolicy.readPermissionsFor(sdkInt = 0)
            throw AssertionError("Expected invalid SDK to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
