package com.example.myenglish.core.network.dto

import com.google.gson.annotations.SerializedName

/**
 * 单词响应数据类
 */
data class WordListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: WordListData?,

    @SerializedName("error")
    val error: String? = null
)

data class WordListData(
    @SerializedName("words")
    val words: List<WordDto>,

    @SerializedName("count")
    val count: Int
)

data class WordResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: WordData?,

    @SerializedName("error")
    val error: String? = null
)

data class WordData(
    @SerializedName("word")
    val word: WordDto,

    @SerializedName("message")
    val message: String? = null
)

data class WordDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("english")
    val english: String,

    @SerializedName("chinese")
    val chinese: String,

    @SerializedName("phonetic")
    val phonetic: String?,

    @SerializedName("example_sentence")
    val exampleSentence: String?,

    @SerializedName("difficulty")
    val difficulty: Int,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?,

    @SerializedName("learning_progress")
    val learningProgress: LearningProgressDto? = null
)

data class CreateWordRequest(
    @SerializedName("english")
    val english: String,

    @SerializedName("chinese")
    val chinese: String,

    @SerializedName("phonetic")
    val phonetic: String? = null,

    @SerializedName("example_sentence")
    val exampleSentence: String? = null,

    @SerializedName("difficulty")
    val difficulty: Int? = null
)

data class BatchCreateWordsRequest(
    @SerializedName("words")
    val words: List<CreateWordRequest>
)

data class BatchCreateWordsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: WordListData?,

    @SerializedName("errors")
    val errors: List<String>? = null
)
