package com.example.myenglish.core.network.dto

import com.google.gson.annotations.SerializedName

/**
 * 认证请求数据类
 */
data class LoginRequest(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String
)

data class RegisterRequest(
    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("nickname")
    val nickname: String? = null
)

data class VerifyTokenRequest(
    @SerializedName("token")
    val token: String
)
