package com.vladusecho.xnews.presentation.navigation

import com.vladusecho.xnews.domain.models.Article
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
        val article: Article
    ) : Screen
}