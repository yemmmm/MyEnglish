package com.example.myenglish.core.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.myenglish.core.database.entity.LearningProgressEntity
import com.example.myenglish.core.database.entity.WordEntity

/**
 * 单词及其学习进度的联合数据类
 * 用于Room数据库的关联查询
 */
data class WordWithProgress(
    @Embedded
    val word: WordEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "wordId"
    )
    val progress: LearningProgressEntity?
)
