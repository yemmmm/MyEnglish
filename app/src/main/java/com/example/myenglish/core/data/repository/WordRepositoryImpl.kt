package com.example.myenglish.core.data.repository

import com.example.myenglish.core.algorithm.fsrs.FSRSScheduler
import com.example.myenglish.core.algorithm.fsrs.FSRSHelper
import com.example.myenglish.core.algorithm.fsrs.Rating
import com.example.myenglish.core.data.mock.MockWordData
import com.example.myenglish.core.data.model.WordWithProgress
import com.example.myenglish.core.database.dao.LearningProgressDao
import com.example.myenglish.core.database.dao.WordDao
import com.example.myenglish.core.database.entity.LearningProgressEntity
import com.example.myenglish.core.database.entity.WordEntity
import com.example.myenglish.core.network.api.ProgressApi
import com.example.myenglish.core.network.api.WordsApi
import com.example.myenglish.core.network.dto.CreateWordRequest as NetworkCreateWordRequest
import com.example.myenglish.core.network.dto.LearningProgressDto
import com.example.myenglish.core.network.dto.WordDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 单词数据仓库实现
 */
@Singleton
class WordRepositoryImpl @Inject constructor(
    private val wordDao: WordDao,
    private val learningProgressDao: LearningProgressDao,
    private val fsrsScheduler: FSRSScheduler,
    private val wordsApi: WordsApi,
    private val progressApi: ProgressApi
) : WordRepository {

    override fun getDueWords(userId: String, currentTime: Long): Flow<List<WordWithProgress>> {
        // 合并单词和进度两个 Flow
        return combine(
            wordDao.getAllWords(),
            learningProgressDao.getProgressByUserId(userId)
        ) { words, progressList ->
            // 创建进度映射表，提高查找效率
            val progressMap = progressList.associateBy { it.wordId }

            words.mapNotNull { word ->
                val progress = progressMap[word.id]
                val isDue = progress?.nextReviewAt?.let { it <= currentTime } ?: true

                if (isDue) {
                    WordWithProgress(word, progress)
                } else {
                    null
                }
            }
        }
    }

    override suspend fun initializeMockData(userId: String) {
        // 检查是否已有数据
        // TODO: 添加count方法到WordDao以提高性能
        val existingWords = emptyList<WordEntity>() // 暂时跳过检查
        if (existingWords.isNotEmpty()) return

        // 插入Mock数据
        val mockWords = MockWordData.getWords()
        wordDao.insertWords(mockWords)

        // 为每个单词创建学习进度
        mockWords.forEach { word ->
            val fsrsCardJson = FSRSHelper.createDefaultCardJson()

            val progress = LearningProgressEntity(
                userId = userId,
                wordId = word.id,
                nextReviewAt = System.currentTimeMillis(),
                fsrsData = fsrsCardJson,
                memoryState = 0  // New state
            )
            learningProgressDao.insertProgress(progress)
        }
    }

    override suspend fun updateProgressWithRating(
        userId: String,
        wordId: Long,
        rating: Int
    ) {
        // 获取当前进度
        val progress = learningProgressDao.getProgress(userId, wordId)
            ?: throw IllegalArgumentException("No progress found for word $wordId")

        // 解析FSRS卡片
        val currentCard = progress.fsrsData?.let { FSRSHelper.deserializeCard(it) }
            ?: com.example.myenglish.core.algorithm.fsrs.FSRSCard.create()

        // 应用FSRS算法
        val ratingEnum = Rating.fromValue(rating)
        val (newCard, _) = fsrsScheduler.review(currentCard, ratingEnum)

        // 更新进度
        val updatedProgress = progress.copy(
            correctCount = if (rating >= 3) progress.correctCount + 1 else progress.correctCount,
            incorrectCount = if (rating < 3) progress.incorrectCount + 1 else progress.incorrectCount,
            lastReviewAt = System.currentTimeMillis(),
            nextReviewAt = newCard.due,
            fsrsData = FSRSHelper.serializeCard(newCard),
            lastRating = rating,
            memoryState = newCard.state.ordinal
        )

        learningProgressDao.updateProgress(updatedProgress)
    }

    override fun getAllWords(): Flow<List<WordEntity>> {
        return wordDao.getAllWords()
    }

    override suspend fun fetchDueWordsFromRemote(userId: String): Result<List<WordWithProgress>> {
        return try {
            val response = progressApi.getDueWords(userId)
            if (response.success && response.data != null) {
                val dueWords = response.data.dueWords.map { dto ->
                    // 转换为本地实体
                    val wordEntity = WordEntity(
                        id = dto.word!!.id,
                        english = dto.word.english,
                        chinese = dto.word.chinese,
                        phonetic = dto.word.phonetic,
                        exampleSentence = dto.word.exampleSentence,
                        difficulty = dto.word.difficulty
                    )

                    val progressEntity = LearningProgressEntity(
                        userId = dto.userId.toString(),
                        wordId = dto.wordId,
                        nextReviewAt = dto.nextReviewAt?.let { parseDateTime(it) },
                        fsrsData = dto.fsrsData,
                        correctCount = dto.correctCount,
                        incorrectCount = dto.incorrectCount,
                        lastRating = dto.lastRating,
                        memoryState = dto.memoryState,
                        lastReviewAt = dto.lastReviewAt?.let { parseDateTime(it) }
                    )

                    WordWithProgress(wordEntity, progressEntity)
                }

                // 保存到本地数据库
                dueWords.forEach { wordWithProgress ->
                    wordDao.insertWord(wordWithProgress.word)
                    learningProgressDao.insertProgress(wordWithProgress.progress)
                }

                Result.success(dueWords)
            } else {
                Result.failure(Exception(response.error ?: "Failed to fetch due words"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitRatingToRemote(
        userId: String,
        wordId: Long,
        rating: Int
    ): Result<Unit> {
        return try {
            val request = com.example.myenglish.core.network.dto.ReviewRequest(rating = rating)
            val response = progressApi.reviewWord(userId, wordId, request)

            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.error ?: "Failed to submit rating"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchAllWordsFromRemote(): Result<List<WordEntity>> {
        return try {
            val response = wordsApi.getWords()
            if (response.success && response.data != null) {
                val words = response.data.words.map { dto ->
                    WordEntity(
                        id = dto.id,
                        english = dto.english,
                        chinese = dto.chinese,
                        phonetic = dto.phonetic,
                        exampleSentence = dto.exampleSentence,
                        difficulty = dto.difficulty
                    )
                }

                // 保存到本地数据库
                wordDao.insertWords(words)

                Result.success(words)
            } else {
                Result.failure(Exception(response.error ?: "Failed to fetch words"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createWord(
        english: String,
        chinese: String,
        phonetic: String?,
        exampleSentence: String?,
        difficulty: Int?
    ): Result<WordEntity> {
        return try {
            val request = NetworkCreateWordRequest(
                english = english,
                chinese = chinese,
                phonetic = phonetic,
                exampleSentence = exampleSentence,
                difficulty = difficulty
            )
            val response = wordsApi.createWord(request)

            if (response.success && response.data != null) {
                val wordDto = response.data.word
                val wordEntity = WordEntity(
                    id = wordDto.id,
                    english = wordDto.english,
                    chinese = wordDto.chinese,
                    phonetic = wordDto.phonetic,
                    exampleSentence = wordDto.exampleSentence,
                    difficulty = wordDto.difficulty
                )

                // 保存到本地数据库
                wordDao.insertWord(wordEntity)

                Result.success(wordEntity)
            } else {
                Result.failure(Exception(response.error ?: "Failed to create word"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createWordsBatch(words: List<CreateWordRequest>): Result<List<WordEntity>> {
        return try {
            val networkRequests = words.map { CreateWordRequest(
                english = it.english,
                chinese = it.chinese,
                phonetic = it.phonetic,
                exampleSentence = it.exampleSentence,
                difficulty = it.difficulty
            )}

            val request = com.example.myenglish.core.network.dto.BatchCreateWordsRequest(
                words = networkRequests.map { NetworkCreateWordRequest(
                    english = it.english,
                    chinese = it.chinese,
                    phonetic = it.phonetic,
                    exampleSentence = it.exampleSentence,
                    difficulty = it.difficulty
                )}
            )

            val response = wordsApi.createWordsBatch(request)

            if (response.success && response.data != null) {
                val wordEntities = response.data.words.map { dto ->
                    WordEntity(
                        id = dto.id,
                        english = dto.english,
                        chinese = dto.chinese,
                        phonetic = dto.phonetic,
                        exampleSentence = dto.exampleSentence,
                        difficulty = dto.difficulty
                    )
                }

                // 保存到本地数据库
                wordDao.insertWords(wordEntities)

                Result.success(wordEntities)
            } else {
                Result.failure(Exception(response.error ?: "Failed to create words"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 解析ISO格式的日期时间字符串
     */
    private fun parseDateTime(dateTimeStr: String): Long {
        return try {
            java.time.Instant.parse(dateTimeStr).toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
