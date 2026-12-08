package com.brewledger.app.domain

object YouTubeUrlParser {

    private val videoIdRegex = Regex(
        """(?:youtu\.be/|youtube\.com/(?:watch\?.*v=|embed/|shorts/)|music\.youtube\.com/watch\?.*v=)([A-Za-z0-9_-]{11})"""
    )
    private val playlistIdRegex = Regex("""[?&]list=([A-Za-z0-9_-]+)""")

    fun extractVideoId(url: String): String? =
        videoIdRegex.find(url.trim())?.groupValues?.getOrNull(1)

    fun extractPlaylistId(url: String): String? =
        playlistIdRegex.find(url.trim())?.groupValues?.getOrNull(1)

    /**
     * Converts any standard YouTube, youtu.be, or YouTube Music URL into an embeddable URL.
     */
    fun toEmbedUrl(url: String): String? {
        val videoId = extractVideoId(url)
        val playlistId = extractPlaylistId(url)
        return when {
            videoId != null && playlistId != null ->
                "https://m.youtube.com/watch?v=$videoId&list=$playlistId"
            videoId != null ->
                "https://m.youtube.com/watch?v=$videoId"
            playlistId != null ->
                "https://m.youtube.com/playlist?list=$playlistId"
            else -> null
        }
    }
}
