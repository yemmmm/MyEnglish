package com.example.myenglish.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 词汇分类实体类
 * 支持词汇标签和分类管理，如"四级词汇"、"托福高频"、"日常用语"等
 */
@Entity(
    tableName = "word_categories",
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["synced"])
    ]
)
data class WordCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 分类名称，必须唯一
    val name: String,

    // 分类描述
    val description: String? = null,

    // 分类颜色（Hex格式，如 #FF5733）
    val color: String? = null,

    // 分类图标名称（可选，用于UI显示）
    val icon: String? = null,

    // 创建时间（毫秒时间戳）
    val createdAt: Long = System.currentTimeMillis(),

    // 是否已同步到服务器
    val synced: Boolean = false,

    // 服务器分类ID（用于同步）
    val serverCategoryId: Long? = null
)
