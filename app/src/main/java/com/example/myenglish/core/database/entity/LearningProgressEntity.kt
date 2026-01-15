package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity representing learning progress for a word
 * Uses FSRS (Free Spaced Repetition Scheduler) algorithm
 * SM-2 parameters kept for backward compatibility
 */
@Entity(
    tableName = "learning_progress",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["wordId"]),
        Index(value = ["userId", "wordId"], unique = true),
        Index(value = ["userId", "nextReviewAt"])  // 优化查询待复习单词
    ]
)
data class LearningProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val wordId: Long,

    // 基础统计
    val correctCount: Int = 0,              // 正确次数
    val incorrectCount: Int = 0,            // 错误次数
    val lastReviewAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long,                 // 基于FSRS计算的下次复习时间

    // SM-2算法参数（保留用于向后兼容）
    val easinessFactor: Float = 2.5f,       // SM-2算法因子
    val interval: Int = 1,                  // 复习间隔(天)

    // FSRS算法参数
    val fsrsData: String? = null,           // FSRS卡片状态的JSON序列化
    val lastRating: Int? = null,            // 最后一次FSRS评分 (1-4)
    val memoryState: Int = 0                // 记忆状态：0=New, 1=Learning, 2=Review, 3=Relearning
)
