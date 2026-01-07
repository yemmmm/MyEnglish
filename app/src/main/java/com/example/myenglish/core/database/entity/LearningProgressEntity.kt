package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity representing learning progress for a word
 * Uses SM-2 spaced repetition algorithm parameters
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
        Index(value = ["userId", "wordId"], unique = true)
    ]
)
data class LearningProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val wordId: Long,
    val correctCount: Int = 0,              // 正确次数
    val incorrectCount: Int = 0,            // 错误次数
    val lastReviewAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long,                 // 基于遗忘曲线计算
    val easinessFactor: Float = 2.5f,       // SM-2算法因子
    val interval: Int = 1                   // 复习间隔(天)
)
