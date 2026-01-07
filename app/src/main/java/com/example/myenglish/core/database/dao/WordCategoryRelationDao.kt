package com.example.myenglish.core.database.dao

import androidx.room.*
import com.example.myenglish.core.database.entity.WordCategoryRelationEntity
import kotlinx.coroutines.flow.Flow

/**
 * 词汇-分类关联DAO
 * 提供词汇和分类多对多关系的操作接口
 */
@Dao
interface WordCategoryRelationDao {

    /**
     * 获取词汇的所有分类关联
     */
    @Query("SELECT * FROM word_category_relations WHERE wordId = :wordId")
    suspend fun getRelationsByWord(wordId: Long): List<WordCategoryRelationEntity>

    /**
     * 获取分类下的所有词汇关联
     */
    @Query("SELECT * FROM word_category_relations WHERE categoryId = :categoryId")
    suspend fun getRelationsByCategory(categoryId: Long): List<WordCategoryRelationEntity>

    /**
     * 获取词汇的分类ID列表
     */
    @Query("SELECT categoryId FROM word_category_relations WHERE wordId = :wordId")
    suspend fun getCategoryIdsByWord(wordId: Long): List<Long>

    /**
     * 获取分类下的词汇ID列表
     */
    @Query("SELECT wordId FROM word_category_relations WHERE categoryId = :categoryId")
    suspend fun getWordIdsByCategory(categoryId: Long): List<Long>

    /**
     * 检查词汇是否属于某个分类
     */
    @Query("SELECT COUNT(*) FROM word_category_relations WHERE wordId = :wordId AND categoryId = :categoryId")
    suspend fun isWordInCategory(wordId: Long, categoryId: Long): Int

    /**
     * 插入关联
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(relation: WordCategoryRelationEntity): Long

    /**
     * 批量插入关联
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(relations: List<WordCategoryRelationEntity>)

    /**
     * 删除关联
     */
    @Delete
    suspend fun delete(relation: WordCategoryRelationEntity)

    /**
     * 删除词汇的所有分类关联
     */
    @Query("DELETE FROM word_category_relations WHERE wordId = :wordId")
    suspend fun deleteByWord(wordId: Long)

    /**
     * 删除分类下的所有词汇关联
     */
    @Query("DELETE FROM word_category_relations WHERE categoryId = :categoryId")
    suspend fun deleteByCategory(categoryId: Long)

    /**
     * 删除特定词汇和分类的关联
     */
    @Query("DELETE FROM word_category_relations WHERE wordId = :wordId AND categoryId = :categoryId")
    suspend fun deleteRelation(wordId: Long, categoryId: Long)

    /**
     * 替换词汇的分类（删除旧的，添加新的）
     */
    @Transaction
    suspend fun replaceWordCategories(wordId: Long, categoryIds: List<Long>) {
        // 删除旧关联
        deleteByWord(wordId)
        // 添加新关联
        categoryIds.forEach { categoryId ->
            insert(WordCategoryRelationEntity(wordId = wordId, categoryId = categoryId))
        }
    }
}
