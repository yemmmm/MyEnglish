package com.example.myenglish.core.algorithm.fsrs

import kotlin.math.max
import kotlin.math.pow

/**
 * FSRS调度器 - 简化实现版本
 *
 * 基于FSRS算法的核心思想，实现间隔重复调度。
 * 完整算法版本可参考：https://github.com/open-spaced-repetition/free-spaced-repetition-scheduler
 *
 * @param desiredRetention 期望记忆保持率（0.0-1.0），默认0.9
 * @param maximumInterval 最大复习间隔天数，默认36500天（100年）
 */
class FSRSScheduler(
    private val desiredRetention: Float = 0.9f,
    private val maximumInterval: Int = 36500
) {
    companion object {
        // 默认学习阶段间隔（分钟）
        private val LEARNING_STEPS = listOf(1, 10)  // 1分钟、10分钟
        private val RELEARNING_STEPS = listOf(10)    // 10分钟

        // 一天的毫秒数
        private const val DAY_MS = 24 * 60 * 60 * 1000L
        // 一分钟的毫秒数
        private const val MINUTE_MS = 60 * 1000L
    }

    /**
     * 复习卡片
     *
     * @param card 当前卡片状态
     * @param rating 用户评分
     * @return 更新后的卡片和复习日志
     */
    fun review(card: FSRSCard, rating: Rating): ReviewResult {
        val now = System.currentTimeMillis()

        // 根据当前状态和评分计算新状态
        val newCard = when (card.state) {
            CardState.NEW -> handleNewCard(card, rating, now)
            CardState.LEARNING -> handleLearningCard(card, rating, now)
            CardState.REVIEW -> handleReviewCard(card, rating, now)
            CardState.RELEARNING -> handleRelearningCard(card, rating, now)
        }

        // 创建复习日志
        val reviewLog = ReviewLog(
            rating = rating,
            state = newCard.state,
            stability = newCard.stability,
            difficulty = newCard.difficulty,
            reviewTime = now
        )

        return ReviewResult(newCard, reviewLog)
    }

    /**
     * 处理新卡片
     */
    private fun handleNewCard(card: FSRSCard, rating: Rating, now: Long): FSRSCard {
        return when (rating) {
            Rating.AGAIN -> {
                // 忘记了 → 进入学习状态
                card.copy(
                    state = CardState.LEARNING,
                    due = now + LEARNING_STEPS[0] * MINUTE_MS,
                    reps = 1
                )
            }
            Rating.HARD -> {
                // 困难 → 进入学习状态
                card.copy(
                    state = CardState.LEARNING,
                    stability = calculateInitialStability(Rating.HARD),
                    difficulty = adjustDifficulty(card.difficulty, Rating.HARD),
                    due = now + LEARNING_STEPS[0] * MINUTE_MS,
                    reps = 1
                )
            }
            Rating.GOOD -> {
                // 一般 → 进入复习状态
                val stability = calculateInitialStability(Rating.GOOD)
                card.copy(
                    state = CardState.REVIEW,
                    stability = stability,
                    difficulty = adjustDifficulty(card.difficulty, Rating.GOOD),
                    due = now + (stability * DAY_MS).toLong(),
                    scheduledDays = 1,
                    reps = 1
                )
            }
            Rating.EASY -> {
                // 简单 → 进入复习状态，间隔更长
                val stability = calculateInitialStability(Rating.EASY)
                card.copy(
                    state = CardState.REVIEW,
                    stability = stability,
                    difficulty = adjustDifficulty(card.difficulty, Rating.EASY),
                    due = now + (stability * 2 * DAY_MS).toLong(),
                    scheduledDays = 2,
                    reps = 1
                )
            }
        }
    }

    /**
     * 处理学习中的卡片
     */
    private fun handleLearningCard(card: FSRSCard, rating: Rating, now: Long): FSRSCard {
        return when (rating) {
            Rating.AGAIN -> {
                // 忘记了 → 重新开始学习
                card.copy(
                    due = now + LEARNING_STEPS[0] * MINUTE_MS,
                    lapses = card.lapses + 1
                )
            }
            Rating.HARD -> {
                // 困难 → 延长学习间隔
                card.copy(
                    due = now + LEARNING_STEPS[1] * MINUTE_MS
                )
            }
            Rating.GOOD -> {
                // 一般 → 毕业进入复习状态
                val stability = max(card.stability, 1f)
                card.copy(
                    state = CardState.REVIEW,
                    stability = stability,
                    due = now + (stability * DAY_MS).toLong(),
                    scheduledDays = 1
                )
            }
            Rating.EASY -> {
                // 简单 → 直接毕业，间隔更长
                val stability = max(card.stability, 2f)
                card.copy(
                    state = CardState.REVIEW,
                    stability = stability,
                    due = now + (stability * 2 * DAY_MS).toLong(),
                    scheduledDays = 2
                )
            }
        }
    }

    /**
     * 处理复习中的卡片
     */
    private fun handleReviewCard(card: FSRSCard, rating: Rating, now: Long): FSRSCard {
        return when (rating) {
            Rating.AGAIN -> {
                // 忘记了 → 重新学习
                card.copy(
                    state = CardState.RELEARNING,
                    due = now + RELEARNING_STEPS[0] * MINUTE_MS,
                    lapses = card.lapses + 1,
                    elapsedDays = card.scheduledDays,
                    reps = card.reps + 1
                )
            }
            Rating.HARD -> {
                // 困难 → 缩短间隔
                val newInterval = calculateInterval(card.stability, rating)
                val newStability = updateStability(card.stability, rating)
                card.copy(
                    stability = newStability,
                    difficulty = adjustDifficulty(card.difficulty, rating),
                    due = now + (newInterval * DAY_MS).toLong(),
                    scheduledDays = newInterval,
                    elapsedDays = card.scheduledDays,
                    reps = card.reps + 1
                )
            }
            Rating.GOOD -> {
                // 一般 → 正常增长
                val newInterval = calculateInterval(card.stability, rating)
                val newStability = updateStability(card.stability, rating)
                card.copy(
                    stability = newStability,
                    difficulty = adjustDifficulty(card.difficulty, rating),
                    due = now + (newInterval * DAY_MS).toLong(),
                    scheduledDays = newInterval,
                    elapsedDays = card.scheduledDays,
                    reps = card.reps + 1
                )
            }
            Rating.EASY -> {
                // 简单 → 延长间隔
                val newInterval = (calculateInterval(card.stability, rating) * 1.3f).toInt()
                val newStability = updateStability(card.stability, rating)
                card.copy(
                    stability = newStability,
                    difficulty = adjustDifficulty(card.difficulty, rating),
                    due = now + (newInterval * DAY_MS).toLong(),
                    scheduledDays = newInterval.coerceAtMost(maximumInterval),
                    elapsedDays = card.scheduledDays,
                    reps = card.reps + 1
                )
            }
        }
    }

    /**
     * 处理重新学习中的卡片
     */
    private fun handleRelearningCard(card: FSRSCard, rating: Rating, now: Long): FSRSCard {
        return when (rating) {
            Rating.AGAIN -> {
                // 忘记了 → 继续重新学习
                card.copy(
                    due = now + RELEARNING_STEPS[0] * MINUTE_MS,
                    reps = card.reps + 1
                )
            }
            Rating.HARD, Rating.GOOD, Rating.EASY -> {
                // 记起了 → 回到复习状态
                val stability = max(card.stability * 0.8f, 1f)
                val interval = calculateInterval(stability, rating)
                card.copy(
                    state = CardState.REVIEW,
                    stability = stability,
                    due = now + (interval * DAY_MS).toLong(),
                    scheduledDays = interval,
                    reps = card.reps + 1
                )
            }
        }
    }

    /**
     * 计算初始记忆稳定性
     */
    private fun calculateInitialStability(rating: Rating): Float {
        return when (rating) {
            Rating.AGAIN -> 0.5f
            Rating.HARD -> 1.0f
            Rating.GOOD -> 1.5f
            Rating.EASY -> 2.5f
        }
    }

    /**
     * 更新记忆稳定性
     */
    private fun updateStability(current: Float, rating: Rating): Float {
        val factor = when (rating) {
            Rating.AGAIN -> 0.5f
            Rating.HARD -> 0.9f
            Rating.GOOD -> 1.2f
            Rating.EASY -> 1.5f
        }
        return (current * factor).coerceAtLeast(0.5f)
    }

    /**
     * 调整难度
     */
    private fun adjustDifficulty(current: Float, rating: Rating): Float {
        val change = when (rating) {
            Rating.AGAIN -> +1.5f
            Rating.HARD -> +0.5f
            Rating.GOOD -> -0.3f
            Rating.EASY -> -0.5f
        }
        return (current + change).coerceIn(1f, 10f)
    }

    /**
     * 计算下次复习间隔（天数）
     */
    private fun calculateInterval(stability: Float, rating: Rating): Int {
        val factor = when (rating) {
            Rating.AGAIN -> 0.5f
            Rating.HARD -> 0.8f
            Rating.GOOD -> 1.0f
            Rating.EASY -> 1.3f
        }

        val interval = (stability * factor).toInt()
        return interval.coerceIn(1, maximumInterval)
    }

    /**
     * 获取卡片当前的记忆概率（retrievability）
     * 这是一个简化估算，基于稳定性和经过时间
     */
    fun getRetrievability(card: FSRSCard): Float {
        if (card.stability <= 0f) return 0f

        val now = System.currentTimeMillis()
        val elapsedDays = ((now - card.due) / DAY_MS).toFloat().coerceAtLeast(0f)

        // 使用指数衰减估算记忆概率
        return desiredRetention.pow(elapsedDays / card.stability)
    }

    /**
     * 复习结果
     */
    data class ReviewResult(
        val card: FSRSCard,
        val log: ReviewLog
    )

    /**
     * 复习日志
     */
    data class ReviewLog(
        val rating: Rating,
        val state: CardState,
        val stability: Float,
        val difficulty: Float,
        val reviewTime: Long
    )
}
