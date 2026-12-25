package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments ORDER BY receivedAtMillis DESC LIMIT 300")
    fun observeAll(): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(comment: CommentEntity)

    @Query("UPDATE comments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM comments")
    suspend fun clearAll()
}

@Dao
interface BlockedRuleDao {
    @Query("SELECT * FROM blocked_rules ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<BlockedRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(rule: BlockedRuleEntity)

    @Query("DELETE FROM blocked_rules WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavedStreamDao {
    @Query("SELECT * FROM saved_streams ORDER BY lastConnectedAtMillis DESC LIMIT 10")
    fun observeRecent(): Flow<List<SavedStreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stream: SavedStreamEntity)

    @Query("DELETE FROM saved_streams WHERE videoId = :videoId")
    suspend fun deleteById(videoId: String)
}
