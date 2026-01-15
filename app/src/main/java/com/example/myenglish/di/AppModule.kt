package com.example.myenglish.di

import android.content.Context
import androidx.room.Room
import com.example.myenglish.core.algorithm.fsrs.FSRSScheduler
import com.example.myenglish.core.data.repository.WordRepository
import com.example.myenglish.core.data.repository.WordRepositoryImpl
import com.example.myenglish.core.database.MyEnglishDatabase
import com.example.myenglish.core.database.dao.LearningProgressDao
import com.example.myenglish.core.database.dao.UserDao
import com.example.myenglish.core.database.dao.WordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dependency Injection module for database
 * Provides database instance, DAOs, repositories, and algorithm services
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMyEnglishDatabase(
        @ApplicationContext context: Context
    ): MyEnglishDatabase {
        return Room.databaseBuilder(
            context,
            MyEnglishDatabase::class.java,
            MyEnglishDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // For development - consider migrations for production
            .build()
    }

    @Provides
    fun provideWordDao(database: MyEnglishDatabase): WordDao {
        return database.wordDao()
    }

    @Provides
    fun provideUserDao(database: MyEnglishDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideLearningProgressDao(database: MyEnglishDatabase): LearningProgressDao {
        return database.learningProgressDao()
    }

    /**
     * 提供 FSRS 调度器
     */
    @Provides
    @Singleton
    fun provideFSRSScheduler(): FSRSScheduler {
        return FSRSScheduler(
            desiredRetention = 0.9f,  // 期望记忆保持率 90%
            maximumInterval = 36500    // 最大间隔 100年
        )
    }

    /**
     * 提供单词仓库
     */
    @Provides
    @Singleton
    fun provideWordRepository(
        wordDao: WordDao,
        learningProgressDao: LearningProgressDao,
        fsrsScheduler: FSRSScheduler
    ): WordRepository {
        return WordRepositoryImpl(
            wordDao = wordDao,
            learningProgressDao = learningProgressDao,
            fsrsScheduler = fsrsScheduler
        )
    }
}
