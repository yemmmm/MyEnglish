package com.example.myenglish.core.algorithm.fsrs

/**
 * FSRS评分等级
 * 对应用户对单词的记忆程度
 */
enum class Rating(val value: Int) {
    /** 忘记了 - 需要重新学习 */
    AGAIN(1),

    /** 困难 - 勉强记起 */
    HARD(2),

    /** 一般 - 正常记起 */
    GOOD(3),

    /** 简单 - 轻松记起 */
    EASY(4);

    companion object {
        fun fromValue(value: Int): Rating {
            return entries.find { it.value == value } ?: GOOD
        }
    }
}
