package com.example.myenglish.core.algorithm.fsrs

/**
 * FSRS卡片数据类
 * 存储单词的学习状态和记忆参数
 *
 * @param due 下次复习时间（时间戳毫秒）
 * @param stability 记忆稳定性（越高越难忘记）
 * @param difficulty 卡片难度（0-10，越低越简单）
 * @param elapsedDays 距离上次复习的天数
 * @param scheduledDays 距离下次复习的天数
 * @param reps 复习次数
 * @param lapses 遗忘次数（答错次数）
 * @param state 当前卡片状态
 */
data class FSRSCard(
    val due: Long = System.currentTimeMillis(),
    val stability: Float = 0f,
    val difficulty: Float = 5f,
    val elapsedDays: Int = 0,
    val scheduledDays: Int = 0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val state: CardState = CardState.NEW
) {
    /**
     * 创建新卡片的静态方法
     */
    companion object {
        fun create(): FSRSCard {
            return FSRSCard(
                due = System.currentTimeMillis(),
                stability = 0f,
                difficulty = 5f,
                elapsedDays = 0,
                scheduledDays = 0,
                reps = 0,
                lapses = 0,
                state = CardState.NEW
            )
        }
    }

    /**
     * 判断是否到期复习
     */
    fun isDue(): Boolean {
        return due <= System.currentTimeMillis()
    }
}
