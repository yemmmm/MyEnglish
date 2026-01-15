package com.example.myenglish.core.network.api

import com.example.myenglish.core.network.dto.*
import retrofit2.http.*

/**
 * 认证API接口
 */
interface AuthApi {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): AuthResponse

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): AuthResponse

    @POST("api/auth/verify")
    suspend fun verifyToken(
        @Body request: VerifyTokenRequest
    ): AuthResponse

    @GET("api/auth/me")
    suspend fun getCurrentUser(
        @Header("Authorization") authorization: String
    ): AuthResponse
}
