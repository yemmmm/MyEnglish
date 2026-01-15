package com.example.myenglish.core.data.repository

import com.example.myenglish.core.data.preferences.TokenManager
import com.example.myenglish.core.network.api.AuthApi
import com.example.myenglish.core.network.dto.LoginRequest
import com.example.myenglish.core.network.dto.RegisterRequest
import com.example.myenglish.core.network.dto.UserDto
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 认证数据仓库
 */
@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) {
    /**
     * 用户注册
     */
    suspend fun register(
        username: String,
        email: String,
        password: String,
        nickname: String? = null
    ): Result<UserDto> {
        return try {
            val request = RegisterRequest(
                username = username,
                email = email,
                password = password,
                nickname = nickname
            )
            val response = authApi.register(request)

            if (response.success && response.data != null) {
                // 保存认证信息
                tokenManager.saveAuthToken(response.data.token)
                tokenManager.saveUserId(response.data.user.id.toString())
                tokenManager.saveUsername(response.data.user.username)

                Result.success(response.data.user)
            } else {
                Result.failure(Exception(response.error ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 用户登录
     */
    suspend fun login(
        username: String,
        password: String
    ): Result<UserDto> {
        return try {
            val request = LoginRequest(
                username = username,
                password = password
            )
            val response = authApi.login(request)

            if (response.success && response.data != null) {
                // 保存认证信息
                tokenManager.saveAuthToken(response.data.token)
                tokenManager.saveUserId(response.data.user.id.toString())
                tokenManager.saveUsername(response.data.user.username)

                Result.success(response.data.user)
            } else {
                Result.failure(Exception(response.error ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 验证Token
     */
    suspend fun verifyToken(): Result<UserDto> {
        return try {
            val token = tokenManager.getAuthToken()
            // TODO: 实现Token验证
            Result.success(UserDto(
                id = 0,
                username = "",
                email = "",
                nickname = null,
                avatarUrl = null,
                totalWordsLearned = 0,
                totalReviews = 0,
                createdAt = null,
                lastLoginAt = null
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 用户登出
     */
    suspend fun logout() {
        tokenManager.clearAll()
    }

    /**
     * 获取当前用户ID
     */
    fun getCurrentUserId() = tokenManager.getUserId()

    /**
     * 获取当前用户名
     */
    fun getCurrentUsername() = tokenManager.getUsername()

    /**
     * 检查是否已登录
     */
    fun isLoggedIn() = tokenManager.getAuthToken()
}
