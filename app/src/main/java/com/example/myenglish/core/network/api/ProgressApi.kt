package com.example.myenglish.core.network.api

import com.example.myenglish.core.network.dto.*
import retrofit2.http.*

/**
 * 学习进度API接口
 */
interface ProgressApi {

    @GET("api/progress/user/{user_id}")
    suspend fun getUserProgress(
        @Path("user_id") userId: String
    ): ProgressListResponse

    @GET("api/progress/user/{user_id}/due")
    suspend fun getDueWords(
        @Path("user_id") userId: String
    ): DueWordsResponse

    @POST("api/progress/user/{user_id}/word/{word_id}/review")
    suspend fun reviewWord(
        @Path("user_id") userId: String,
        @Path("word_id") wordId: Long,
        @Body request: ReviewRequest
    ): ReviewResponse

    @GET("api/progress/user/{user_id}/statistics")
    suspend fun getUserStatistics(
        @Path("user_id") userId: String
    ): StatisticsResponse
}
