package com.example.myenglish.core.database.dao

import androidx.room.*
import com.example.myenglish.core.database.entity.WordEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for WordEntity
 */
@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY createdAt DESC")
    fun getAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE id = :wordId")
    suspend fun getWordById(wordId: Long): WordEntity?

    @Query("SELECT * FROM words WHERE synced = 0 ORDER BY createdAt DESC")
    suspend fun getUnsyncedWords(): List<WordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Update
    suspend fun updateWord(word: WordEntity)

    @Delete
    suspend fun deleteWord(word: WordEntity)

    @Query("DELETE FROM words WHERE id = :wordId")
    suspend fun deleteWordById(wordId: Long)

    @Query("SELECT * FROM words WHERE english LIKE :searchQuery OR chinese LIKE :searchQuery ORDER BY createdAt DESC")
    fun searchWords(searchQuery: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE nextReviewAt <= :currentTime ORDER BY nextReviewAt ASC")
    suspend fun getDueReviewWords(currentTime: Long): List<WordEntity>
}
