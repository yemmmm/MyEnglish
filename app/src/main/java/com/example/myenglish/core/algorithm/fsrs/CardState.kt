package com.example.myenglish.core.algorithm.fsrs

/**
 * FSRS卡片状态
 */
enum class CardState {
    /** 新卡片 - 尚未学习 */
    NEW,

    /** 学习中 - 正在初步学习阶段 */
    LEARNING,

    /** 复习中 - 已掌握，定期复习 */
    REVIEW,

    /** 重学中 - 遗忘后重新学习 */
    RELEARNING
}
