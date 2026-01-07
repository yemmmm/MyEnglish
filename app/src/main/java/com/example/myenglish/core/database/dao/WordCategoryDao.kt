package com.example.myenglish.core.database.dao

import androidx.room.*
import com.example.myenglish.core.database.entity.WordCategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 词汇分类DAO
 * 提供词汇分类的数据库操作接口
 */
@Dao
interface WordCategoryDao {

    /**
     * 获取所有分类
     */
    @Query("SELECT * FROM word_categories ORDER BY createdAt DESC")
    fun getAllCategories(): Flow<List<WordCategoryEntity>>

    /**
     * 根据ID获取分类
     */
    @Query("SELECT * FROM word_categories WHERE id = :categoryId")
    suspend fun getCategoryById(categoryId: Long): WordCategoryEntity?

    /**
     * 根据名称搜索分类
     */
    @Query("SELECT * FROM word_categories WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchCategoriesByName(query: String): Flow<List<WordCategoryEntity>>

    /**
     * 获取未同步的分类
     */
    @Query("SELECT * FROM word_categories WHERE synced = 0")
    suspend fun getUnsyncedCategories(): List<WordCategoryEntity>

    /**
     * 根据服务器ID获取分类
     */
    @Query("SELECT * FROM word_categories WHERE serverCategoryId = :serverCategoryId")
    suspend fun getCategoryByServerId(serverCategoryId: Long): WordCategoryEntity?

    /**
     * 插入分类
     * @return 新插入记录的ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: WordCategoryEntity): Long

    /**
     * 批量插入分类
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<WordCategoryEntity>): List<Long>

    /**
     * 更新分类
     */
    @Update
    suspend fun update(category: WordCategoryEntity)

    /**
     * 删除分类
     */
    @Delete
    suspend fun delete(category: WordCategoryEntity)

    /**
     * 根据ID删除分类
     */
    @Query("DELETE FROM word_categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: Long)

    /**
     * 删除所有分类
     */
    @Query("DELETE FROM word_categories")
    suspend fun deleteAll()

    /**
     * 获取分类数量
     */
    @Query("SELECT COUNT(*) FROM word_categories")
    suspend fun getCategoryCount(): Int

    /**
     * 更新同步状态
     */
    @Query("UPDATE word_categories SET synced = 1, serverCategoryId = :serverId WHERE id = :categoryId")
    suspend fun markAsSynced(categoryId: Long, serverId: Long)
}
