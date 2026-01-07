package com.example.myenglish.core.navigation

/**
 * Navigation routes for the application
 * Defines all screens and their routes
 */
sealed class NavRoute(val route: String, val title: String) {
    object Home : NavRoute("home", "单词学习")
    object WordAdd : NavRoute("word_add", "添加单词")
    object AiExtract : NavRoute("ai_extract", "AI提取")
    object Profile : NavRoute("profile", "我的")
}
