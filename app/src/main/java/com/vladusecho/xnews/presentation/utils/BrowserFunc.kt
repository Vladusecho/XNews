package com.vladusecho.xnews.presentation.utils

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.vladusecho.xnews.domain.models.Article

fun showArticleInBrowser(
    article: Article,
    context: Context
) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = article.url.toUri()
    }
    context.startActivity(intent)
}