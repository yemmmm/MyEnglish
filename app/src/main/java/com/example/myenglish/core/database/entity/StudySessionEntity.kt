package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 学习会话实体类
 * 记录每次学习会话的统计数据，用于学习分析和成就系统
 */
@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "startTime"]),
        Index(value = ["synced"])
    ]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 用户ID
    val userId: String,

    // 会话开始时间（毫秒时间戳）
    val startTime: Long,

    // 会话结束时间（毫秒时间戳，null表示进行中）
    val endTime: Long? = null,

    // 持续时长（秒）
    val durationSeconds: Int = 0,

    // 本次会话复习的词汇数量
    val wordsReviewed: Int = 0,

    // 正确回答数量
    val correctCount: Int = 0,

    // 错误回答数量
    val incorrectCount: Int = 0,

    // 会话类型：learn（学习新词）, review（复习）, test（测试）
    val sessionType: String,

    // 是否已同步到服务器
    val synced: Boolean = false,

    // 服务器会话ID（用于同步）
    val serverSessionId: Long? = null
)
