package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 词汇-分类关联实体类
 * 实现多对多关系，一个词汇可以属于多个分类
 */
@Entity(
    tableName = "word_category_relations",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WordCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["wordId"]),
        Index(value = ["categoryId"]),
        Index(value = ["wordId", "categoryId"], unique = true)
    ]
)
data class WordCategoryRelationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 词汇ID
    val wordId: Long,

    // 分类ID
    val categoryId: Long,

    // 创建时间（毫秒时间戳）
    val createdAt: Long = System.currentTimeMillis()
)
