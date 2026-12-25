package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {

    @GET("videos")
    suspend fun getVideoDetails(
        @Query("part") part: String = "snippet,liveStreamingDetails",
        @Query("id") videoId: String,
        @Query("key") apiKey: String
    ): YouTubeVideosResponse

    @GET("liveChat/messages")
    suspend fun getLiveChatMessages(
        @Query("liveChatId") liveChatId: String,
        @Query("part") part: String = "id,snippet,authorDetails",
        @Query("pageToken") pageToken: String? = null,
        @Query("maxResults") maxResults: Int = 50,
        @Query("key") apiKey: String
    ): YouTubeLiveChatResponse
}

@JsonClass(generateAdapter = true)
data class YouTubeVideosResponse(
    @Json(name = "items") val items: List<YouTubeVideoItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YouTubeVideoItem(
    @Json(name = "id") val id: String = "",
    @Json(name = "snippet") val snippet: VideoSnippet? = null,
    @Json(name = "liveStreamingDetails") val liveStreamingDetails: LiveStreamingDetails? = null
)

@JsonClass(generateAdapter = true)
data class VideoSnippet(
    @Json(name = "title") val title: String = "",
    @Json(name = "channelTitle") val channelTitle: String = "",
    @Json(name = "liveBroadcastContent") val liveBroadcastContent: String = "none",
    @Json(name = "thumbnails") val thumbnails: Thumbnails? = null
)

@JsonClass(generateAdapter = true)
data class Thumbnails(
    @Json(name = "medium") val medium: ThumbnailItem? = null,
    @Json(name = "default") val defaultThumb: ThumbnailItem? = null
)

@JsonClass(generateAdapter = true)
data class ThumbnailItem(
    @Json(name = "url") val url: String = ""
)

@JsonClass(generateAdapter = true)
data class LiveStreamingDetails(
    @Json(name = "activeLiveChatId") val activeLiveChatId: String? = null,
    @Json(name = "concurrentViewers") val concurrentViewers: String? = null
)

@JsonClass(generateAdapter = true)
data class YouTubeLiveChatResponse(
    @Json(name = "nextPageToken") val nextPageToken: String? = null,
    @Json(name = "pollingIntervalMillis") val pollingIntervalMillis: Long = 5000L,
    @Json(name = "items") val items: List<LiveChatMessageItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LiveChatMessageItem(
    @Json(name = "id") val id: String = "",
    @Json(name = "snippet") val snippet: LiveChatSnippet? = null,
    @Json(name = "authorDetails") val authorDetails: LiveChatAuthorDetails? = null
)

@JsonClass(generateAdapter = true)
data class LiveChatSnippet(
    @Json(name = "type") val type: String = "",
    @Json(name = "publishedAt") val publishedAt: String? = null,
    @Json(name = "displayMessage") val displayMessage: String? = null,
    @Json(name = "textMessageDetails") val textMessageDetails: TextMessageDetails? = null,
    @Json(name = "superChatDetails") val superChatDetails: SuperChatDetails? = null
)

@JsonClass(generateAdapter = true)
data class TextMessageDetails(
    @Json(name = "messageText") val messageText: String = ""
)

@JsonClass(generateAdapter = true)
data class SuperChatDetails(
    @Json(name = "amountDisplayString") val amountDisplayString: String? = null,
    @Json(name = "userComment") val userComment: String? = null
)

@JsonClass(generateAdapter = true)
data class LiveChatAuthorDetails(
    @Json(name = "displayName") val displayName: String = "দর্শক",
    @Json(name = "profileImageUrl") val profileImageUrl: String = ""
)
