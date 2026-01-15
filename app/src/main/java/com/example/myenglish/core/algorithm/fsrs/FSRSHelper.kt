package com.example.myenglish.core.algorithm.fsrs

import org.json.JSONObject

/**
 * FSRS数据JSON格式
 */
data class FSRSCardJson(
    val due: Long,
    val stability: Float,
    val difficulty: Float,
    val elapsedDays: Int,
    val scheduledDays: Int,
    val reps: Int,
    val lapses: Int,
    val state: String
)

/**
 * FSRS辅助工具类
 * 提供JSON序列化和数据转换功能
 */
object FSRSHelper {

    /**
     * 将FSRSCard序列化为JSON字符串
     */
    fun serializeCard(card: FSRSCard): String {
        val json = JSONObject()
        json.put("due", card.due)
        json.put("stability", card.stability)
        json.put("difficulty", card.difficulty)
        json.put("elapsedDays", card.elapsedDays)
        json.put("scheduledDays", card.scheduledDays)
        json.put("reps", card.reps)
        json.put("lapses", card.lapses)
        json.put("state", card.state.name)
        return json.toString()
    }

    /**
     * 从JSON字符串反序列化为FSRSCard
     */
    fun deserializeCard(jsonString: String): FSRSCard? {
        return try {
            val json = JSONObject(jsonString)
            FSRSCard(
                due = json.getLong("due"),
                stability = json.getDouble("stability").toFloat(),
                difficulty = json.getDouble("difficulty").toFloat(),
                elapsedDays = json.getInt("elapsedDays"),
                scheduledDays = json.getInt("scheduledDays"),
                reps = json.getInt("reps"),
                lapses = json.getInt("lapses"),
                state = CardState.valueOf(json.getString("state"))
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 将CardState枚举转换为字符串
     */
    fun stateToString(state: CardState): String = state.name

    /**
     * 从字符串解析CardState枚举
     */
    fun stringToState(stateStr: String): CardState? {
        return try {
            CardState.valueOf(stateStr)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 将Rating枚举转换为整数值
     */
    fun ratingToInt(rating: Rating): Int = rating.value

    /**
     * 从整数值解析Rating枚举
     */
    fun intToRating(value: Int): Rating = Rating.fromValue(value)

    /**
     * 创建默认的新卡片JSON
     */
    fun createDefaultCardJson(): String {
        return serializeCard(FSRSCard.create())
    }

    /**
     * 验证卡片JSON是否有效
     */
    fun isValidCardJson(jsonString: String): Boolean {
        return deserializeCard(jsonString) != null
    }
}
