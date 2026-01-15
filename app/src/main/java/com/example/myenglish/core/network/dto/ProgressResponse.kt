package com.example.myenglish.core.network.dto

import com.google.gson.annotations.SerializedName

/**
 * 学习进度响应数据类
 */
data class ProgressListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: ProgressListData?,

    @SerializedName("error")
    val error: String? = null
)

data class ProgressListData(
    @SerializedName("progress")
    val progress: List<LearningProgressDto>,

    @SerializedName("count")
    val count: Int
)

data class DueWordsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: DueWordsData?,

    @SerializedName("error")
    val error: String? = null
)

data class DueWordsData(
    @SerializedName("due_words")
    val dueWords: List<LearningProgressDto>,

    @SerializedName("count")
    val count: Int
)

data class LearningProgressDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("word_id")
    val wordId: Long,

    @SerializedName("fsrs_data")
    val fsrsData: String?,

    @SerializedName("correct_count")
    val correctCount: Int,

    @SerializedName("incorrect_count")
    val incorrectCount: Int,

    @SerializedName("last_rating")
    val lastRating: Int?,

    @SerializedName("memory_state")
    val memoryState: Int,

    @SerializedName("last_review_at")
    val lastReviewAt: String?,

    @SerializedName("next_review_at")
    val nextReviewAt: String?,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?,

    @SerializedName("word")
    val word: WordDto? = null
)

data class ReviewRequest(
    @SerializedName("rating")
    val rating: Int
)

data class ReviewResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: ReviewData?,

    @SerializedName("error")
    val error: String? = null
)

data class ReviewData(
    @SerializedName("progress")
    val progress: LearningProgressDto,

    @SerializedName("message")
    val message: String
)

data class StatisticsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: StatisticsData?,

    @SerializedName("error")
    val error: String? = null
)

data class StatisticsData(
    @SerializedName("total_words")
    val totalWords: Int,

    @SerializedName("total_reviews")
    val totalReviews: Int,

    @SerializedName("total_correct")
    val totalCorrect: Int,

    @SerializedName("accuracy")
    val accuracy: Double,

    @SerializedName("state_distribution")
    val stateDistribution: StateDistribution
)

data class StateDistribution(
    @SerializedName("new")
    val new: Int,

    @SerializedName("learning")
    val learning: Int,

    @SerializedName("review")
    val review: Int,

    @SerializedName("relearning")
    val relearning: Int
)
