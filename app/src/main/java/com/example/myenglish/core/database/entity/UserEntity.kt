package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a user in the local database
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,                      // 本地用户ID
    val username: String,
    val email: String,
    val avatarUrl: String? = null,
    val totalWordsLearned: Int = 0,
    val totalReviewCount: Int = 0,
    val currentStreak: Int = 0,             // 连续学习天数
    val lastActiveAt: Long = System.currentTimeMillis(),
    val isLoggedIn: Boolean = false,        // 登录状态
    val authToken: String? = null,          // JWT token
    val refreshToken: String? = null,
    val tokenExpiresAt: Long? = null
)
