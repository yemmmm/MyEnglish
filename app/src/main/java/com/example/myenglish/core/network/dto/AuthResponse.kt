package com.example.myenglish.core.network.dto

import com.google.gson.annotations.SerializedName

/**
 * 认证响应数据类
 */
data class AuthResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: AuthData?,

    @SerializedName("error")
    val error: String? = null
)

data class AuthData(
    @SerializedName("user")
    val user: UserDto,

    @SerializedName("token")
    val token: String
)

data class UserDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("nickname")
    val nickname: String?,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("total_words_learned")
    val totalWordsLearned: Int,

    @SerializedName("total_reviews")
    val totalReviews: Int,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("last_login_at")
    val lastLoginAt: String?
)
