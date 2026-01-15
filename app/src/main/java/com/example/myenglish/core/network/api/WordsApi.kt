package com.example.myenglish.core.network.api

import com.example.myenglish.core.network.dto.*
import retrofit2.http.*

/**
 * 单词API接口
 */
interface WordsApi {

    @GET("api/words")
    suspend fun getWords(
        @Query("user_id") userId: String? = null,
        @Query("due_only") dueOnly: Boolean? = null
    ): WordListResponse

    @GET("api/words/{word_id}")
    suspend fun getWord(
        @Path("word_id") wordId: Long
    ): WordResponse

    @POST("api/words")
    suspend fun createWord(
        @Body request: CreateWordRequest
    ): WordResponse

    @POST("api/words/batch")
    suspend fun createWordsBatch(
        @Body request: BatchCreateWordsRequest
    ): BatchCreateWordsResponse

    @PUT("api/words/{word_id}")
    suspend fun updateWord(
        @Path("word_id") wordId: Long,
        @Body request: CreateWordRequest
    ): WordResponse

    @DELETE("api/words/{word_id}")
    suspend fun deleteWord(
        @Path("word_id") wordId: Long
    ): WordResponse
}
