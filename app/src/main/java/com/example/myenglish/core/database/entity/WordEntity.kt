package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a word in the local database
 */
@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val english: String,
    val chinese: String,
    val phonetic: String? = null,           // 音标
    val exampleSentence: String? = null,    // 例句
    val difficulty: Int = 1,                // 难度 1-5
    val masteryLevel: Int = 0,              // 掌握程度 0-100
    val reviewCount: Int = 0,               // 复习次数
    val lastReviewAt: Long? = null,         // 最后复习时间
    val nextReviewAt: Long? = null,         // 下次复习时间
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false,            // 是否已同步到服务器
    val serverWordId: Long? = null          // 服务器ID
)
