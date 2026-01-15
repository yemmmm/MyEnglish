package com.example.myenglish.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myenglish.core.database.dao.LearningProgressDao
import com.example.myenglish.core.database.dao.StudySessionDao
import com.example.myenglish.core.database.dao.UserDao
import com.example.myenglish.core.database.dao.WordCategoryDao
import com.example.myenglish.core.database.dao.WordCategoryRelationDao
import com.example.myenglish.core.database.dao.WordDao
import com.example.myenglish.core.database.entity.LearningProgressEntity
import com.example.myenglish.core.database.entity.StudySessionEntity
import com.example.myenglish.core.database.entity.UserEntity
import com.example.myenglish.core.database.entity.WordCategoryEntity
import com.example.myenglish.core.database.entity.WordCategoryRelationEntity
import com.example.myenglish.core.database.entity.WordEntity

/**
 * Main database for MyEnglish application
 * Uses Room database with six tables:
 * - words: Vocabulary entries
 * - users: User accounts
 * - learning_progress: FSRS algorithm tracking (with SM-2 backward compatibility)
 * - word_categories: Vocabulary categories/tags
 * - word_category_relations: Many-to-many relationship between words and categories
 * - study_sessions: Study session records for analytics
 */
@Database(
    entities = [
        WordEntity::class,
        UserEntity::class,
        LearningProgressEntity::class,
        WordCategoryEntity::class,
        WordCategoryRelationEntity::class,
        StudySessionEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class MyEnglishDatabase : RoomDatabase() {

    // DAOs
    abstract fun wordDao(): WordDao
    abstract fun userDao(): UserDao
    abstract fun learningProgressDao(): LearningProgressDao
    abstract fun wordCategoryDao(): WordCategoryDao
    abstract fun wordCategoryRelationDao(): WordCategoryRelationDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        const val DATABASE_NAME = "myenglish_database"
    }
}
