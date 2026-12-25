package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.BlockedRuleType
import com.example.data.model.ChatComment
import com.example.data.model.CommentStatus

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val streamTitle: String,
    val authorName: String,
    val authorAvatarUrl: String,
    val originalMessage: String,
    val translatedMessage: String,
    val detectedLang: String,
    val isSuperChat: Boolean,
    val isMembership: Boolean,
    val superChatAmount: String?,
    val isSampleTranslation: Boolean,
    val isDemoComment: Boolean,
    val status: String,
    val receivedAtMillis: Long
) {
    fun toDomain(): ChatComment = ChatComment(
        id = id,
        streamTitle = streamTitle,
        authorName = authorName,
        authorAvatarUrl = authorAvatarUrl,
        originalMessage = originalMessage,
        translatedMessage = translatedMessage,
        detectedLang = detectedLang,
        isSuperChat = isSuperChat,
        isMembership = isMembership,
        superChatAmount = superChatAmount,
        isSampleTranslation = isSampleTranslation,
        isDemoComment = isDemoComment,
        status = CommentStatus.entries.firstOrNull { it.name == status } ?: CommentStatus.PENDING,
        receivedAtMillis = receivedAtMillis
    )

    companion object {
        fun fromDomain(comment: ChatComment): CommentEntity = CommentEntity(
            id = comment.id,
            streamTitle = comment.streamTitle,
            authorName = comment.authorName,
            authorAvatarUrl = comment.authorAvatarUrl,
            originalMessage = comment.originalMessage,
            translatedMessage = comment.translatedMessage,
            detectedLang = comment.detectedLang,
            isSuperChat = comment.isSuperChat,
            isMembership = comment.isMembership,
            superChatAmount = comment.superChatAmount,
            isSampleTranslation = comment.isSampleTranslation,
            isDemoComment = comment.isDemoComment,
            status = comment.status.name,
            receivedAtMillis = comment.receivedAtMillis
        )
    }
}

@Entity(tableName = "blocked_rules")
data class BlockedRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // WORD or USER
    val value: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val ruleType: BlockedRuleType
        get() = if (type == BlockedRuleType.USER.name) BlockedRuleType.USER else BlockedRuleType.WORD
}

@Entity(tableName = "saved_streams")
data class SavedStreamEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val lastConnectedAtMillis: Long = System.currentTimeMillis()
)
