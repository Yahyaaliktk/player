package com.yahya.frameplayer.core.online

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OfficialPlatformLinkParserTest {
    @Test fun parsesYouTubeShortsLink() {
        val result = OfficialPlatformLinkParser.parse("https://youtube.com/shorts/abcdefghijk")
        assertEquals(OnlineProvider.YOUTUBE, result?.provider)
        assertEquals("https://youtube.com/shorts/abcdefghijk", result?.uri.toString())
    }

    @Test fun parsesYouTubeWatchLink() {
        assertEquals(OnlineProvider.YOUTUBE, OfficialPlatformLinkParser.parse("https://www.youtube.com/watch?v=abcdefghijk")?.provider)
    }

    @Test fun parsesShortenedYouTubeLink() {
        assertEquals(OnlineProvider.YOUTUBE, OfficialPlatformLinkParser.parse("https://youtu.be/abcdefghijk")?.provider)
    }

    @Test fun parsesTikTokVideoLink() {
        assertEquals(OnlineProvider.TIKTOK, OfficialPlatformLinkParser.parse("https://www.tiktok.com/@creator/video/7123456789012345678")?.provider)
    }

    @Test fun parsesInstagramReelLink() {
        assertEquals(OnlineProvider.INSTAGRAM, OfficialPlatformLinkParser.parse("https://www.instagram.com/reel/AbCde_12345/")?.provider)
    }

    @Test fun rejectsNonHttpsLinks() {
        assertNull(OfficialPlatformLinkParser.parse("http://youtube.com/shorts/abcdefghijk"))
    }

    @Test fun rejectsLookalikeHosts() {
        assertNull(OfficialPlatformLinkParser.parse("https://youtube.com.evil.example/shorts/abcdefghijk"))
    }

    @Test fun rejectsCredentialAndNonstandardPortLinks() {
        assertNull(OfficialPlatformLinkParser.parse("https://user@youtube.com/shorts/abcdefghijk"))
        assertNull(OfficialPlatformLinkParser.parse("https://youtube.com:8443/shorts/abcdefghijk"))
    }

    @Test fun rejectsMalformedOrUnsupportedPlatformPaths() {
        assertNull(OfficialPlatformLinkParser.parse("https://www.youtube.com/shorts/not-a-video-id"))
        assertNull(OfficialPlatformLinkParser.parse("https://www.tiktok.com/@creator/photo/7123456789012345678"))
        assertNull(OfficialPlatformLinkParser.parse("https://www.instagram.com/accounts/login/"))
    }
}
