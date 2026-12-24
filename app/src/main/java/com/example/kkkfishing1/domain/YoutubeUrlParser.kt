package com.example.kkkfishing1.domain

import java.net.URI

data class ParsedYoutubeLink(
    val normalizedUrl: String,
    val videoId: String,
    val thumbnailUrl: String
)

object YoutubeUrlParser {
    private val ALLOWED_HOSTS = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "youtu.be"
    )
    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")

    fun parse(rawInput: String): ParsedYoutubeLink? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.length > 500) return null

        val withScheme = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix(trimmed.take(7))
            else -> "https://$trimmed"
        }

        val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        if (host !in ALLOWED_HOSTS) return null

        val videoId = extractVideoId(host, uri).orEmpty()
        val thumbnailUrl = if (videoId.isNotEmpty()) {
            "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
        } else {
            ""
        }

        return ParsedYoutubeLink(
            normalizedUrl = uri.toASCIIString(),
            videoId = videoId,
            thumbnailUrl = thumbnailUrl
        )
    }

    private fun extractVideoId(host: String, uri: URI): String? {
        val path = uri.path.orEmpty().trim('/')
        val candidate = when {
            host == "youtu.be" -> path.substringBefore('/').takeIf { it.isNotEmpty() }
            path == "watch" -> parseQueryParam(uri.rawQuery, "v")
            path.startsWith("shorts/") -> path.removePrefix("shorts/").substringBefore('/')
            path.startsWith("embed/") -> path.removePrefix("embed/").substringBefore('/')
            path.startsWith("live/") -> path.removePrefix("live/").substringBefore('/')
            else -> null
        }
        return candidate?.takeIf { VIDEO_ID_REGEX.matches(it) }
    }

    private fun parseQueryParam(rawQuery: String?, key: String): String? {
        if (rawQuery.isNullOrBlank()) return null
        return rawQuery.split('&')
            .mapNotNull { pair ->
                val parts = pair.split('=', limit = 2)
                if (parts.size == 2 && parts[0] == key) parts[1] else null
            }
            .firstOrNull()
    }
}
