package com.example.data.local

import com.example.data.model.BlockedRuleType
import com.example.data.model.ChatComment
import com.example.data.model.CommentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalReaderRepository(
    private val commentDao: CommentDao,
    private val blockedRuleDao: BlockedRuleDao,
    private val savedStreamDao: SavedStreamDao
) {
    val comments: Flow<List<ChatComment>> = commentDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val blockedRules: Flow<List<BlockedRuleEntity>> = blockedRuleDao.observeAll()

    val recentStreams: Flow<List<SavedStreamEntity>> = savedStreamDao.observeRecent()

    suspend fun saveComment(comment: ChatComment) {
        commentDao.upsert(CommentEntity.fromDomain(comment))
    }

    suspend fun updateCommentStatus(id: String, status: CommentStatus) {
        commentDao.updateStatus(id, status.name)
    }

    suspend fun clearHistory() {
        commentDao.clearAll()
    }

    suspend fun addBlockedRule(type: BlockedRuleType, rawValue: String) {
        val cleaned = rawValue.trim()
        if (cleaned.isEmpty()) return
        blockedRuleDao.insert(
            BlockedRuleEntity(type = type.name, value = cleaned)
        )
    }

    suspend fun deleteBlockedRule(id: Long) {
        blockedRuleDao.deleteById(id)
    }

    suspend fun saveStream(
        videoId: String,
        title: String,
        channelTitle: String,
        thumbnailUrl: String
    ) {
        savedStreamDao.upsert(
            SavedStreamEntity(
                videoId = videoId,
                title = title,
                channelTitle = channelTitle,
                thumbnailUrl = thumbnailUrl,
                lastConnectedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeStream(videoId: String) {
        savedStreamDao.deleteById(videoId)
    }
}
