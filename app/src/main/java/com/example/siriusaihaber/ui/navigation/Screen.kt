package com.example.siriusaihaber.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Categories : Screen("categories")
    object Search : Screen("search")
    object Bookmarks : Screen("bookmarks")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object NewsDetail : Screen("news/{newsId}") {
        fun createRoute(newsId: String) = "news/$newsId"
    }
    object CategoryDetail : Screen("category/{categoryName}") {
        fun createRoute(categoryName: String) = "category/${Uri.encode(categoryName)}"
    }
}
