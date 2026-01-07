package com.example.myenglish.core.database.dao

import androidx.room.*
import com.example.myenglish.core.database.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * 学习会话DAO
 * 提供学习会话记录的数据库操作接口
 */
@Dao
interface StudySessionDao {

    /**
     * 获取用户的所有会话
     */
    @Query("SELECT * FROM study_sessions WHERE userId = :userId ORDER BY startTime DESC")
    fun getAllSessions(userId: String): Flow<List<StudySessionEntity>>

    /**
     * 获取用户的最近N条会话
     */
    @Query("SELECT * FROM study_sessions WHERE userId = :userId ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecentSessions(userId: String, limit: Int = 10): List<StudySessionEntity>

    /**
     * 根据ID获取会话
     */
    @Query("SELECT * FROM study_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): StudySessionEntity?

    /**
     * 根据会话类型获取用户的会话
     */
    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND sessionType = :type ORDER BY startTime DESC")
    fun getSessionsByType(userId: String, type: String): Flow<List<StudySessionEntity>>

    /**
     * 获取用户的进行中会话（endTime为null）
     */
    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(userId: String): StudySessionEntity?

    /**
     * 获取未同步的会话
     */
    @Query("SELECT * FROM study_sessions WHERE synced = 0")
    suspend fun getUnsyncedSessions(): List<StudySessionEntity>

    /**
     * 根据服务器ID获取会话
     */
    @Query("SELECT * FROM study_sessions WHERE serverSessionId = :serverSessionId")
    suspend fun getSessionByServerId(serverSessionId: Long): StudySessionEntity?

    /**
     * 获取用户的学习统计数据
     */
    @Query("""
        SELECT
            COUNT(*) as totalSessions,
            SUM(wordsReviewed) as totalWordsReviewed,
            SUM(correctCount) as totalCorrect,
            SUM(incorrectCount) as totalIncorrect,
            SUM(durationSeconds) as totalDuration
        FROM study_sessions
        WHERE userId = :userId
    """)
    suspend fun getUserStatistics(userId: String): UserStatistics

    /**
     * 获取指定日期范围内的会话
     */
    @Query("""
        SELECT * FROM study_sessions
        WHERE userId = :userId
        AND startTime >= :startTime
        AND startTime <= :endTime
        ORDER BY startTime DESC
    """)
    fun getSessionsByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<StudySessionEntity>>

    /**
     * 获取用户的连续学习天数（streak）
     */
    @Query("""
        SELECT COUNT(DISTINCT CAST(startTime / 86400000 AS INT))
        FROM study_sessions
        WHERE userId = :userId
        AND startTime >= :sinceTimestamp
    """)
    suspend fun getStudyStreak(userId: String, sinceTimestamp: Long): Int

    /**
     * 插入会话
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySessionEntity): Long

    /**
     * 批量插入会话
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<StudySessionEntity>): List<Long>

    /**
     * 更新会话
     */
    @Update
    suspend fun update(session: StudySessionEntity)

    /**
     * 删除会话
     */
    @Delete
    suspend fun delete(session: StudySessionEntity)

    /**
     * 根据ID删除会话
     */
    @Query("DELETE FROM study_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)

    /**
     * 删除用户的所有会话
     */
    @Query("DELETE FROM study_sessions WHERE userId = :userId")
    suspend fun deleteAllByUser(userId: String)

    /**
     * 更新同步状态
     */
    @Query("UPDATE study_sessions SET synced = 1, serverSessionId = :serverId WHERE id = :sessionId")
    suspend fun markAsSynced(sessionId: Long, serverId: Long)

    /**
     * 结束会话（设置结束时间和时长）
     */
    @Query("""
        UPDATE study_sessions
        SET endTime = :endTime,
            durationSeconds = :durationSeconds
        WHERE id = :sessionId
    """)
    suspend fun endSession(sessionId: Long, endTime: Long, durationSeconds: Int)
}

/**
 * 用户统计数据类
 */
data class UserStatistics(
    val totalSessions: Int,
    val totalWordsReviewed: Int,
    val totalCorrect: Int,
    val totalIncorrect: Int,
    val totalDuration: Int
)
