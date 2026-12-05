package com.vladusecho.xnews.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable
    object Home : Screen

    @Serializable

    object Favorite : Screen

    @Serializable

    object Settings : Screen

    @Serializable

    object Profile : Screen

    @Serializable
    data class ArticleDetails(
        val id: String,
        val author: String?,
        val title: String,
        val description: String?,
        val url: String,
        val urlToImage: String?,
        val publishedAt: Long,
        val source: String?
    ) : Screen
}