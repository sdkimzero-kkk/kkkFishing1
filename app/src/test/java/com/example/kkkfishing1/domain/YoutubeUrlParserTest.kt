package com.example.kkkfishing1.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class YoutubeUrlParserTest {

    @Test
    fun parsesStandardWatchUrl() {
        val parsed = YoutubeUrlParser.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=10s")
        assertNotNull(parsed)
        assertEquals("dQw4w9WgXcQ", parsed?.videoId)
        assertEquals("https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg", parsed?.thumbnailUrl)
    }

    @Test
    fun parsesShortAndShortsUrls() {
        val shortParsed = YoutubeUrlParser.parse("https://youtu.be/abc123XYZ_0")
        assertEquals("abc123XYZ_0", shortParsed?.videoId)

        val shortsParsed = YoutubeUrlParser.parse("https://m.youtube.com/shorts/Zxy987-AbCd")
        assertEquals("Zxy987-AbCd", shortsParsed?.videoId)
    }

    @Test
    fun acceptsChannelUrlWithEmptyVideoIdAndThumbnail() {
        val parsed = YoutubeUrlParser.parse("https://www.youtube.com/@naksiin_official")
        assertNotNull(parsed)
        assertEquals("", parsed?.videoId)
        assertEquals("", parsed?.thumbnailUrl)
    }

    @Test
    fun rejectsNonYoutubeHosts() {
        assertNull(YoutubeUrlParser.parse("https://example.com/watch?v=dQw4w9WgXcQ"))
        assertNull(YoutubeUrlParser.parse("javascript:alert(1)"))
        assertNull(YoutubeUrlParser.parse(""))
    }
}
