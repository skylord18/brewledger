package com.brewledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeUrlParserTest {

    @Test
    fun parsesStandardAndShortAndMusicUrls() {
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://youtu.be/dQw4w9WgXcQ?t=12"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://music.youtube.com/watch?v=dQw4w9WgXcQ&list=PL12345"))
        assertEquals("PL12345", YouTubeUrlParser.extractPlaylistId("https://music.youtube.com/watch?v=dQw4w9WgXcQ&list=PL12345"))
        val embed = YouTubeUrlParser.toEmbedUrl("https://youtube.com/playlist?list=PL99999")
        assertTrue(embed!!.contains("list=PL99999"))
    }
}
