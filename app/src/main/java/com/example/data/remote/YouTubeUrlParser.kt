package com.example.data.remote

import android.net.Uri

object YouTubeUrlParser {
    private val RAW_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")
    private val PATH_ID_REGEX = Regex("/(?:live|embed|shorts|v)/([a-zA-Z0-9_-]{11})")

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (RAW_ID_REGEX.matches(trimmed)) return trimmed

        return try {
            val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            val uri = Uri.parse(normalized)
            val host = uri.host.orEmpty().lowercase()

            when {
                host == "youtu.be" || host.endsWith(".youtu.be") -> {
                    uri.pathSegments.firstOrNull()?.takeIf { RAW_ID_REGEX.matches(it) }
                }
                host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                    uri.getQueryParameter("v")?.takeIf { RAW_ID_REGEX.matches(it) }
                        ?: PATH_ID_REGEX.find(uri.path.orEmpty())?.groupValues?.getOrNull(1)
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
