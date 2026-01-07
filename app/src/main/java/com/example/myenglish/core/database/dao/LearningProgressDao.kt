package com.example.myenglish.core.database.dao

import androidx.room.*
import com.example.myenglish.core.database.entity.LearningProgressEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for LearningProgressEntity
 */
@Dao
interface LearningProgressDao {
    @Query("SELECT * FROM learning_progress WHERE userId = :userId ORDER BY lastReviewAt DESC")
    fun getProgressByUserId(userId: String): Flow<List<LearningProgressEntity>>

    @Query("SELECT * FROM learning_progress WHERE userId = :userId AND wordId = :wordId")
    suspend fun getProgress(userId: String, wordId: Long): LearningProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LearningProgressEntity)

    @Update
    suspend fun updateProgress(progress: LearningProgressEntity)

    @Query("UPDATE learning_progress SET correctCount = correctCount + 1 WHERE id = :id")
    suspend fun incrementCorrectCount(id: Long)

    @Query("UPDATE learning_progress SET incorrectCount = incorrectCount + 1 WHERE id = :id")
    suspend fun incrementIncorrectCount(id: Long)

    @Query("SELECT * FROM learning_progress WHERE userId = :userId AND nextReviewAt <= :currentTime ORDER BY nextReviewAt ASC")
    suspend fun getDueReviewProgress(userId: String, currentTime: Long): List<LearningProgressEntity>

    @Delete
    suspend fun deleteProgress(progress: LearningProgressEntity)

    @Query("DELETE FROM learning_progress WHERE userId = :userId")
    suspend fun deleteAllProgressForUser(userId: String)
}
