package com.example.data.model

enum class CommentStatus(val labelBn: String) {
    PENDING("অপেক্ষমাণ"),
    SPEAKING("পড়া হচ্ছে"),
    READ("পড়া হয়েছে"),
    SKIPPED("স্কিপড")
}

data class ChatComment(
    val id: String,
    val streamTitle: String = "",
    val authorName: String,
    val authorAvatarUrl: String = "",
    val originalMessage: String,
    val translatedMessage: String,
    val detectedLang: String = "bn",
    val isSuperChat: Boolean = false,
    val isMembership: Boolean = false,
    val superChatAmount: String? = null,
    val isSampleTranslation: Boolean = false,
    val isDemoComment: Boolean = false,
    val status: CommentStatus = CommentStatus.PENDING,
    val receivedAtMillis: Long = System.currentTimeMillis()
)

enum class OutputLanguage(val code: String, val labelBn: String, val localeTag: String) {
    BENGALI_BD("bn-BD", "বাংলা (BD)", "bn-BD"),
    ENGLISH_US("en-US", "English", "en-US"),
    HINDI_IN("hi-IN", "हिन्दी", "hi-IN"),
    ORIGINAL("original", "মূল ভাষা", "bn-BD");

    companion object {
        fun fromCode(code: String): OutputLanguage =
            entries.firstOrNull { it.code == code } ?: BENGALI_BD
    }
}

data class ReaderSettings(
    val outputLanguageCode: String = OutputLanguage.BENGALI_BD.code,
    val translateToBengali: Boolean = true,
    val speechRate: Float = 0.92f,
    val pitch: Float = 1.0f,
    val volume: Float = 1.0f,
    val readAuthorPrefix: Boolean = true,
    val skipDuplicates: Boolean = true,
    val readSuperChats: Boolean = true,
    val readSuperChatsOnly: Boolean = false,
    val readMemberships: Boolean = true,
    val autoStartOnLive: Boolean = false,
    val customYouTubeApiKey: String = "",
    val hasSeenWelcome: Boolean = false
) {
    val outputLanguage: OutputLanguage
        get() = OutputLanguage.fromCode(outputLanguageCode)
}

data class StreamInfo(
    val videoId: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String = "",
    val liveChatId: String? = null,
    val isLive: Boolean = false,
    val concurrentViewers: String? = null
)

enum class BlockedRuleType {
    WORD,
    USER
}
