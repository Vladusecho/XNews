package com.vladusecho.xnews.presentation.navigation

import android.net.Uri
import android.os.Bundle
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.vladusecho.xnews.domain.models.Article
import com.vladusecho.xnews.presentation.screen.ArticleDetailsScreen
import com.vladusecho.xnews.presentation.screen.FavouriteScreen
import com.vladusecho.xnews.presentation.screen.HomeScreenContent
import kotlinx.serialization.json.Json
import kotlin.reflect.typeOf

@Composable
fun AppNavGraph(
    navHostController: NavHostController
) {

    NavHost(
        navHostController,
        startDestination = Screen.Home,
        enterTransition = {
            fadeIn(animationSpec = tween(durationMillis = 0))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 0))
        }
    ) {

        composable<Screen.Favorite> {
            FavouriteScreen(
                onArticleClick = {
                    navHostController.navigate(Screen.ArticleDetails(it))
                }
            )
        }
        composable<Screen.Home> {
            HomeScreenContent(
                onArticleClick = {
                    navHostController.navigate(Screen.ArticleDetails(it))
                }
            )
        }
        composable<Screen.ArticleDetails>(
            typeMap = mapOf(typeOf<Article>() to ArticleNavType)
        ) { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.ArticleDetails>()

            ArticleDetailsScreen(
                article = args.article,
                onBackClick = {
                    navHostController.navigateUp()
                }
            )
        }
    }

}

val ArticleNavType = object : NavType<Article>(isNullableAllowed = false) {
    override fun get(bundle: Bundle, key: String): Article? {
        return bundle.getString(key)?.let { Json.decodeFromString(it) }
    }

    override fun parseValue(value: String): Article {
        return Json.decodeFromString(Uri.decode(value))
    }

    override fun put(bundle: Bundle, key: String, value: Article) {
        bundle.putString(key, Json.encodeToString(value))
    }

    override fun serializeAsValue(value: Article): String {
        return Uri.encode(Json.encodeToString(value))
    }
}