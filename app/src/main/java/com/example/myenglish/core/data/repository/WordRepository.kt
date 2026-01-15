package com.example.myenglish.core.data.repository

import com.example.myenglish.core.algorithm.fsrs.FSRSCard
import com.example.myenglish.core.algorithm.fsrs.FSRSHelper
import com.example.myenglish.core.algorithm.fsrs.Rating
import com.example.myenglish.core.data.model.WordWithProgress
import com.example.myenglish.core.database.dao.LearningProgressDao
import com.example.myenglish.core.database.dao.WordDao
import com.example.myenglish.core.database.entity.LearningProgressEntity
import com.example.myenglish.core.database.entity.WordEntity
import kotlinx.coroutines.flow.Flow

/**
 * 单词数据仓库接口
 */
interface WordRepository {
    /**
     * 获取用户待学习的单词列表
     */
    fun getDueWords(userId: String, currentTime: Long): Flow<List<WordWithProgress>>

    /**
     * 从远程获取待学习的单词列表
     */
    suspend fun fetchDueWordsFromRemote(userId: String): Result<List<WordWithProgress>>

    /**
     * 初始化Mock数据
     */
    suspend fun initializeMockData(userId: String)

    /**
     * 提交学习评分（本地）
     */
    suspend fun updateProgressWithRating(
        userId: String,
        wordId: Long,
        rating: Int
    )

    /**
     * 提交学习评分到远程服务器
     */
    suspend fun submitRatingToRemote(
        userId: String,
        wordId: Long,
        rating: Int
    ): Result<Unit>

    /**
     * 获取所有单词
     */
    fun getAllWords(): Flow<List<WordEntity>>

    /**
     * 从远程获取所有单词
     */
    suspend fun fetchAllWordsFromRemote(): Result<List<WordEntity>>

    /**
     * 创建新单词
     */
    suspend fun createWord(
        english: String,
        chinese: String,
        phonetic: String?,
        exampleSentence: String?,
        difficulty: Int?
    ): Result<WordEntity>

    /**
     * 批量创建单词
     */
    suspend fun createWordsBatch(words: List<CreateWordRequest>): Result<List<WordEntity>>
}

/**
 * 创建单词请求
 */
data class CreateWordRequest(
    val english: String,
    val chinese: String,
    val phonetic: String? = null,
    val exampleSentence: String? = null,
    val difficulty: Int? = null
)
